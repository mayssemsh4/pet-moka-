package tn.petconnect.veterinary;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;
import tn.petconnect.veterinary.service.VeterinaryService;
import tn.petconnect.veterinary.repository.*;
import tn.petconnect.veterinary.dto.Api.VetInput;
import jakarta.persistence.EntityManager;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class VeterinaryServiceUnitTest {
 @Test void ownerCannotCreateVeterinarian(){var vets=mock(VeterinaireRepository.class);var s=new VeterinaryService(vets,mock(DisponibiliteRepository.class),mock(RendezVousRepository.class),mock(ConsultationRepository.class),mock(EntityManager.class),30);var a=new UsernamePasswordAuthenticationToken("owner1","",List.of(new SimpleGrantedAuthority("ROLE_OWNER")));var ex=assertThrows(ResponseStatusException.class,()->s.saveVet(a,null,new VetInput("Test","Test","Test","Test","vet-test")));assertEquals(403,ex.getStatusCode().value());verifyNoInteractions(vets);}
}
