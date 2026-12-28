package tn.petconnect.veterinary.repository;
import tn.petconnect.veterinary.entity.*;
import tn.petconnect.veterinary.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;
public interface VeterinaireRepository extends JpaRepository<Veterinaire,Long> {
@Query("select v from Veterinaire v where (:all=true or v.actif=true) and lower(v.nom) like lower(concat('%',:nom,'%')) and lower(v.specialite) like lower(concat('%',:specialite,'%')) and (lower(coalesce(v.ville,'')) like lower(concat('%',:ville,'%')) or lower(coalesce(v.adresse,'')) like lower(concat('%',:ville,'%')))")
Page<Veterinaire> search(@Param("nom") String nom,@Param("specialite") String specialite,@Param("ville") String ville,@Param("all") boolean all,Pageable page);
@Query("select distinct trim(v.ville) from Veterinaire v where v.actif=true and v.ville is not null and trim(v.ville)<>'' order by trim(v.ville)") List<String> activeCities();
@Query("select distinct trim(v.specialite) from Veterinaire v where v.actif=true and v.specialite is not null and trim(v.specialite)<>'' order by trim(v.specialite)") List<String> activeSpecialties();
Optional<Veterinaire> findByCompteIdAndActifTrue(String compteId);
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select v from Veterinaire v where v.id=:id") Optional<Veterinaire> lock(@Param("id") Long id);
}