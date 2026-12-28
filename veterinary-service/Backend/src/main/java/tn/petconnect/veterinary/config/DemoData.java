package tn.petconnect.veterinary.config;
import tn.petconnect.veterinary.entity.*;
import tn.petconnect.veterinary.repository.*;
import tn.petconnect.veterinary.enums.*;
import tn.petconnect.veterinary.service.VeterinaryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.*;
import java.math.BigDecimal;
@Configuration @Profile("demo")
public class DemoData {
@Bean @org.springframework.core.annotation.Order(0) CommandLineRunner seed(VeterinaireRepository vets,DisponibiliteRepository slots,RendezVousRepository rdv,ConsultationRepository consultations,TransactionTemplate tx){return args->tx.executeWithoutResult(status->{
if(vets.count()>0){
 LocalDate today=VeterinaryService.now().toLocalDate();
 for(var v:vets.findAll())if(v.actif&&!v.planningInitialise){
  if(slots.findByVeterinaireId(v.id).isEmpty())for(int day=1;day<=14;day++)for(int t=0;t<6;t++){var d=new Disponibilite();d.veterinaire=v;d.date=today.plusDays(day);d.heureDebut=LocalTime.of(9,0).plusMinutes(t*30L);d.heureFin=d.heureDebut.plusMinutes(30);slots.save(d);}
  v.planningInitialise=true;vets.save(v);
 }
 for(var v:vets.findAll())if(v.actif&&v.compteId!=null&&v.compteId.matches("vet[1-9][0-9]*")&&v.adresse!=null&&v.adresse.startsWith("Cabinet démo")){
 for(int day=1;day<=14;day++){var date=today.plusDays(day);if(slots.findByVeterinaireIdAndDate(v.id,date).isEmpty())for(int t=0;t<6;t++){var d=new Disponibilite();d.veterinaire=v;d.date=date;d.heureDebut=LocalTime.of(9,0).plusMinutes(t*30L);d.heureFin=d.heureDebut.plusMinutes(30);slots.save(d);}}}
 return;}

String[] names={"Sarra Ben Ali","Karim Hammami","Amel Trabelsi","Inès Mansour","Yassine Gharbi","Nour Naccache","Mehdi Chaabane","Lina Saïdi","Rim Hamdi","Sami Khelifi"};
String[] cities={"Tunis","Ariana","La Marsa","Ben Arous","El Mourouj","Hammamet","Nabeul","Sousse","Tunis","Ariana"};
String[] specs={"Médecine générale","Chirurgie vétérinaire","Dermatologie animale","Dentisterie vétérinaire","Ophtalmologie vétérinaire"};
LocalDate today=VeterinaryService.now().toLocalDate();
for(int n=0;n<10;n++){var v=new Veterinaire();v.nom="Dr. "+names[n];v.adresse="Cabinet démo — "+cities[n];v.telephone="Contact fictif";v.specialite=specs[n%5];v.ville=cities[n];v.email="vet"+(n+1)+"@petconnect.example";v.description="Cabinet de démonstration : soins et suivi des animaux de compagnie.";v.compteId="vet"+(n+1);v.planningInitialise=true;vets.save(v);
for(int day=1;day<=14;day++){for(int t=0;t<6;t++){var d=new Disponibilite();d.veterinaire=v;d.date=today.plusDays(day);d.heureDebut=LocalTime.of(9,0).plusMinutes(t*30L);d.heureFin=d.heureDebut.plusMinutes(30);slots.save(d);}}
if(n<8){var d=new Disponibilite();d.veterinaire=v;d.date=today.minusDays(n+1);d.heureDebut=LocalTime.of(10,0);d.heureFin=d.heureDebut.plusMinutes(30);d.disponible=false;slots.save(d);var r=new RendezVous();r.veterinaire=v;r.disponibilite=d;r.dateHeure=LocalDateTime.of(d.date,d.heureDebut);r.utilisateurId=n%2==0?"owner1":"owner2";r.animalId=n%2==0?"animal-luna":"animal-milo";r.nomAnimal=n%2==0?"Luna":"Milo";r.motif="Contrôle de démonstration";r.statut=StatutRDV.TERMINE;rdv.save(r);var c=new Consultation();c.rendezVous=r;c.date=d.date;c.diagnostic="Donnée fictive de démonstration";c.traitement="Exemple non médical";c.observations="Dossier fictif";c.prix=new BigDecimal("45.000");consultations.save(c);}
if(n<7){var d=new Disponibilite();d.veterinaire=v;d.date=n==0?today.minusDays(1):today.plusDays(2);d.heureDebut=LocalTime.of(14,0);d.heureFin=d.heureDebut.plusMinutes(30);d.disponible=n==6;slots.save(d);var r=new RendezVous();r.veterinaire=v;r.disponibilite=d;r.dateHeure=LocalDateTime.of(d.date,d.heureDebut);r.utilisateurId="owner1";r.animalId="animal-luna";r.nomAnimal="Luna";r.motif="Rendez-vous fictif";r.statut=n==6?StatutRDV.ANNULE:n%2==0?StatutRDV.CONFIRME:StatutRDV.EN_ATTENTE;r.reservationActive=n==6?null:d;rdv.save(r);}
}});}
}
