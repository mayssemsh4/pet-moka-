package tn.petconnect.veterinary.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import tn.petconnect.veterinary.enums.StatutRDV;
@Entity @Table(indexes=@Index(columnList="veterinaire_id,date")) public class Disponibilite {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false) public LocalDate date;
@Column(nullable=false) public LocalTime heureDebut;
@Column(nullable=false) public LocalTime heureFin;
public boolean disponible=true;
@ManyToOne(fetch=FetchType.EAGER,optional=false) public Veterinaire veterinaire;
}