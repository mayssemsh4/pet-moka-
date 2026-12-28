package tn.petconnect.veterinary.dto;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
import tn.petconnect.veterinary.enums.StatutRDV;
public final class Api {
public record VetInput(@NotBlank String nom,@NotBlank String specialite,@NotBlank String telephone,@NotBlank String adresse,@NotBlank String compteId,@Email @Size(max=255) String email,@Size(max=255) String ville,@Size(max=1000) String description,Boolean planningInitial){public VetInput(String n,String s,String t,String a,String c){this(n,s,t,a,c,null,null,null,null);}}
public record Vet(Long id,String nom,String specialite,String telephone,String adresse,String compteId,boolean actif,String email,String ville,String description){}
public record SlotInput(@NotNull LocalDate date,@NotNull LocalTime heureDebut,LocalTime heureFin){}
public record Slot(Long id,Long veterinaireId,LocalDate date,LocalTime heureDebut,LocalTime heureFin,boolean disponible){}
public record BookingInput(@NotNull Long disponibiliteId,@NotBlank @Size(max=100) String animalId,@NotBlank @Size(max=100) String nomAnimal,@NotBlank @Size(max=255) String motif,@Size(max=100) String utilisateurId){public BookingInput(Long id,String animal,String nom,String motif){this(id,animal,nom,motif,null);}}
public record SlotRange(@NotNull LocalDate date,@NotNull LocalTime heureDebut,@NotNull LocalTime heureFin){}
public record MultiRange(@NotNull LocalDate date,@NotNull LocalTime heureDebut,@NotNull LocalTime heureFin,@Min(1) @Max(30) int jours){}
public record RangeResult(int crees,int ignores){}
public record MoveInput(@NotNull Long disponibiliteId){}
public record Booking(Long id,String utilisateurId,String animalId,String nomAnimal,LocalDateTime dateHeure,String motif,StatutRDV statut,Long veterinaireId,String veterinaire,Long disponibiliteId,Long consultationId,LocalDateTime planningEnvoyeLe){}
public record ConsultationInput(@NotBlank @Size(max=2000) String diagnostic,@NotBlank @Size(max=2000) String traitement,@Size(max=2000) String observations,@NotNull @DecimalMin("0.000") @Digits(integer=9,fraction=3) BigDecimal prix){}
public record Medical(Long id,LocalDate date,String diagnostic,String traitement,String observations,BigDecimal prix,Booking rendezVous){}
public record PlanningInput(@NotNull Long veterinaireId,@NotNull LocalDate date){}
public record VetStats(Long id,String nom,long rendezVous,long consultations){}
public record Statistics(long veterinaires,long actifs,long rendezVous,long consultations,BigDecimal chiffreAffaires,java.util.Map<String,Long> statuts,java.util.List<VetStats> parVeterinaire){}
}
