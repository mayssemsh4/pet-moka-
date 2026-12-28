package tn.petconnect.veterinary.repository;
import tn.petconnect.veterinary.entity.*;
import tn.petconnect.veterinary.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;
public interface DisponibiliteRepository extends JpaRepository<Disponibilite,Long> {
@Query("select d from Disponibilite d where d.veterinaire.id=:id and (:date is null or d.date=:date) and (:libre=false or (d.disponible=true and (d.date>:today or (d.date=:today and d.heureDebut>:now)))) order by d.date,d.heureDebut")
List<Disponibilite> search(@Param("id") Long id,@Param("date") LocalDate date,@Param("libre") boolean libre,@Param("today") LocalDate today,@Param("now") LocalTime now);
List<Disponibilite> findByVeterinaireId(Long id);
List<Disponibilite> findByVeterinaireIdAndDate(Long id,LocalDate date);
}