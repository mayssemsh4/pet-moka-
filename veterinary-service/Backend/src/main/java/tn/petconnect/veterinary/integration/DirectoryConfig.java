package tn.petconnect.veterinary.integration;

import org.springframework.context.annotation.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import feign.FeignException;

@Configuration
public class DirectoryConfig {
    @Bean @Profile("demo")
    AccountDirectory demoDirectory() {
        return new AccountDirectory() {
            public void verifyOwner(String id) {}
            public void verifyVeterinarian(String id) {}
        };
    }

    @Configuration @Profile("!demo")
    @EnableFeignClients(clients=UserClient.class)
    static class RemoteConfig {
        @Bean AccountDirectory remoteDirectory(UserClient users) {
            return new AccountDirectory() {
                public void verifyOwner(String id) { verify(users,id,"USER","OWNER","SHELTER"); }
                public void verifyVeterinarian(String id) { verify(users,id,"VETERINARIAN","VET"); }
            };
        }
    }

    private static void verify(UserClient users,String id,String... roles) {
        long number;
        try { number=Long.parseLong(id); if(number<=0)throw new NumberFormatException(); }
        catch(NumberFormatException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Identifiant numérique du User Service requis"); }
        try {
            var account=users.byId(number);
            if(account==null || !Long.valueOf(number).equals(account.id()) || !Boolean.TRUE.equals(account.enabled())
                || !java.util.Arrays.asList(roles).contains(account.role()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compte inactif ou rôle incompatible");
        } catch(FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compte utilisateur inexistant");
        } catch(FeignException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"User Service indisponible ou accès inter-service refusé");
        }
    }
}
