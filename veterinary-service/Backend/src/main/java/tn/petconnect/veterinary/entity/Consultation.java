package tn.petconnect.veterinary.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import tn.petconnect.veterinary.enums.StatutRDV;
@Entity public class Consultation {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false) public LocalDate date;
@Column(nullable=false,length=2000) public String diagnostic;
@Column(nullable=false,length=2000) public String traitement;
@Column(length=2000) public String observations;
@Column(nullable=false,precision=12,scale=3) public BigDecimal prix;
public Integer noteAvis; @Column(length=1000) public String commentaireAvis; public LocalDateTime dateAvis;
@OneToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(unique=true,nullable=false) public RendezVous rendezVous;
}