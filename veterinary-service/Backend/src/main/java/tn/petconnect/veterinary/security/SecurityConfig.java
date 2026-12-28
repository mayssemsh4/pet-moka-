package tn.petconnect.veterinary.security;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.beans.factory.annotation.Value;
import java.util.*;
@Configuration public class SecurityConfig {
private HttpSecurity base(HttpSecurity h)throws Exception{return h.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/","/index.html","/*.js","/*.css","/veterinary","/appointments","/dashboard","/history","/planning","/consultations","/admin","/secretariat").permitAll().requestMatchers("/actuator/health","/actuator/health/**").permitAll().requestMatchers("/actuator/info","/actuator/metrics","/actuator/metrics/**").hasRole("ADMIN").anyRequest().authenticated());}
@Bean @Profile("demo") SecurityFilterChain demo(HttpSecurity h)throws Exception{return base(h).httpBasic(b->{}).build();}
@Bean @Profile("demo") UserDetailsService users(@Value("${demo.password:PetConnect-demo-2026}") String password,tn.petconnect.veterinary.repository.VeterinaireRepository vets){var encoded="{bcrypt}"+new BCryptPasswordEncoder().encode(password);
 return name->{String role=switch(name){case "owner1","owner2"->"OWNER";case "secretary"->"SECRETARY";case "admin"->"ADMIN";default->vets.findByCompteIdAndActifTrue(name).map(v->"VET").orElseThrow(()->new UsernameNotFoundException("Compte de démonstration introuvable"));};return User.withUsername(name).password(encoded).roles(role).build();};
}
@Bean @Profile("!demo") SecurityFilterChain jwt(HttpSecurity h)throws Exception{
 var converter=new JwtAuthenticationConverter();
 converter.setPrincipalClaimName("userId");
 converter.setJwtGrantedAuthoritiesConverter(j->{
  var roles=new ArrayList<String>();
  String single=j.getClaimAsString("role"); if(single!=null)roles.add(single);
  var list=j.getClaimAsStringList("roles");if(list!=null)roles.addAll(list);
  return roles.stream().map(SecurityConfig::normalizeRole).distinct().<GrantedAuthority>map(r->new SimpleGrantedAuthority("ROLE_"+r)).toList();
 });
 return base(h).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
}
@Bean @Profile("!demo") public org.springframework.security.oauth2.jwt.JwtDecoder userServiceDecoder(
 @Value("${PETCONNECT_JWT_SECRET:}") String secret){
 if(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<32)throw new IllegalStateException("PETCONNECT_JWT_SECRET (32 octets minimum) doit correspondre au secret du User Service");
 var key=new javax.crypto.spec.SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8),"HmacSHA256");
 var decoder=org.springframework.security.oauth2.jwt.NimbusJwtDecoder.withSecretKey(key).macAlgorithm(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build();
 decoder.setJwtValidator(new org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator<>(
   org.springframework.security.oauth2.jwt.JwtValidators.createDefault(),
   jwt->{try{var id=Long.parseLong(String.valueOf(jwt.getClaims().get("userId")));if(id>0&&jwt.getExpiresAt()!=null&&jwt.getClaimAsString("role")!=null)return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.success();}catch(RuntimeException ignored){}
      return org.springframework.security.oauth2.core.OAuth2TokenValidatorResult.failure(new org.springframework.security.oauth2.core.OAuth2Error("invalid_token","userId, role et expiration requis",null));}
 ));
 return decoder;
}
 private static String normalizeRole(String role){String r=role.toUpperCase(Locale.ROOT).replaceFirst("^ROLE_","");return switch(r){case "USER","PROPRIETAIRE"->"OWNER";case "VETERINAIRE","VETERINARIAN","DOCTOR"->"VET";case "SECRETAIRE"->"SECRETARY";case "ADMINISTRATEUR"->"ADMIN";case "REFUGE"->"SHELTER";default->r;};}
}
