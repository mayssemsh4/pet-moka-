package tn.petconnect.veterinary.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import tn.petconnect.veterinary.enums.StatutRDV;
@Entity @Table(name="rendez_vous",indexes=@Index(columnList="utilisateur_id,animal_id"),uniqueConstraints=@UniqueConstraint(columnNames="reservation_active_id")) public class RendezVous {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false) public String utilisateurId;
@Column(nullable=false) public String animalId;
@Column(nullable=false) public String nomAnimal;
@Column(nullable=false) public LocalDateTime dateHeure;
@Column(nullable=false) public String motif;
@Enumerated(EnumType.STRING) @Column(nullable=false) public StatutRDV statut=StatutRDV.EN_ATTENTE;
public LocalDateTime planningEnvoyeLe;
@ManyToOne(fetch=FetchType.EAGER,optional=false) public Veterinaire veterinaire;
@ManyToOne(fetch=FetchType.EAGER,optional=false) public Disponibilite disponibilite;
@OneToOne(fetch=FetchType.EAGER) @JoinColumn(name="reservation_active_id") public Disponibilite reservationActive;
@OneToOne(mappedBy="rendezVous",fetch=FetchType.EAGER) public Consultation consultation;
}