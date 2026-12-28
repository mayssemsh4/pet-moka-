package tn.petconnect.veterinary.config;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.*;
@Configuration public class OpenApiConfig {
@Bean OpenAPI api(@Value("${spring.profiles.active:}") String profile){boolean demo=profile.contains("demo");String scheme=demo?"demoBasic":"bearerAuth";return new OpenAPI().info(new Info().title("PetConnect — Veterinary Service").version("1.0.0").description("MS3 : vétérinaires, disponibilités, rendez-vous et consultations")).components(new Components().addSecuritySchemes(scheme,new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme(demo?"basic":"bearer"))).addSecurityItem(new SecurityRequirement().addList(scheme));}
}
