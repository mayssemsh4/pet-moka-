package tn.petconnect.veterinary.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import tn.petconnect.veterinary.enums.StatutRDV;
@Entity public class Veterinaire {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false) public String nom;
@Column(nullable=false) public String specialite;
public String telephone; public String adresse; public String email; public String ville; @Column(length=1000) public String description; @Column(unique=true) public String compteId;
public boolean actif=true;
@Column(nullable=false,columnDefinition="BOOLEAN DEFAULT FALSE") public boolean planningInitialise=false;
@OneToMany(mappedBy="veterinaire",fetch=FetchType.LAZY) public List<Disponibilite> disponibilites=new ArrayList<>();
@OneToMany(mappedBy="veterinaire",fetch=FetchType.LAZY) public List<RendezVous> rendezVous=new ArrayList<>();
}