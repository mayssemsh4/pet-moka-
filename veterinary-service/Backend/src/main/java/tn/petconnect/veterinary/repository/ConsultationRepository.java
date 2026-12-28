package tn.petconnect.veterinary.repository;
import tn.petconnect.veterinary.entity.*;
import tn.petconnect.veterinary.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;
public interface ConsultationRepository extends JpaRepository<Consultation,Long> {
List<Consultation> findByRendezVousVeterinaireIdAndNoteAvisIsNotNullOrderByDateAvisDesc(Long id);
@Query("select c from Consultation c join c.rendezVous r where r.utilisateurId=:owner and (:animal is null or r.animalId=:animal) order by c.date desc")
List<Consultation> history(@Param("owner") String owner,@Param("animal") String animal);
List<Consultation> findByRendezVousVeterinaireCompteIdOrderByDateDesc(String compteId);
boolean existsByRendezVousId(Long id);
}