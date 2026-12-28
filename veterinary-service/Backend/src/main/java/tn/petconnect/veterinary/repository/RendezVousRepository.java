package tn.petconnect.veterinary.repository;
import tn.petconnect.veterinary.entity.*;
import tn.petconnect.veterinary.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;
public interface RendezVousRepository extends JpaRepository<RendezVous,Long> {
List<RendezVous> findByUtilisateurIdOrderByDateHeureDesc(String id);
List<RendezVous> findByVeterinaireIdOrderByDateHeureDesc(Long id);
List<RendezVous> findByVeterinaireCompteIdOrderByDateHeureDesc(String id);
boolean existsByDisponibiliteId(Long id);
boolean existsByVeterinaireId(Long id);
}