package tn.petconnect.veterinary.service;
import tn.petconnect.veterinary.entity.*;
import tn.petconnect.veterinary.enums.*;
import tn.petconnect.veterinary.repository.*;
import tn.petconnect.veterinary.dto.Api.*;
import tn.petconnect.veterinary.mapper.ApiMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import org.springframework.beans.factory.annotation.Value;
import jakarta.persistence.EntityManager;
import java.time.*;
import java.util.*;
@Service @Transactional
public class VeterinaryService {
 private tn.petconnect.veterinary.integration.AccountDirectory directory;
 @org.springframework.beans.factory.annotation.Autowired public void setAccountDirectory(tn.petconnect.veterinary.integration.AccountDirectory directory){this.directory=directory;}
 private final VeterinaireRepository vets; private final DisponibiliteRepository slots; private final RendezVousRepository bookings; private final ConsultationRepository medical; private final EntityManager em; private final int duration;
 public VeterinaryService(VeterinaireRepository v,DisponibiliteRepository s,RendezVousRepository b,ConsultationRepository m,EntityManager em,@Value("${petconnect.slot-duration:30}") int duration){vets=v;slots=s;bookings=b;medical=m;this.em=em;this.duration=duration;}
 public static LocalDateTime now(){return LocalDateTime.now(ZoneId.of("Africa/Tunis"));}
 private ResponseStatusException err(HttpStatus status,String msg){return new ResponseStatusException(status,msg);}
 private void require(boolean ok,HttpStatus status,String msg){if(!ok)throw err(status,msg);}
 private boolean role(Authentication a,String r){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_"+r));}
 private boolean owner(Authentication a){return role(a,"OWNER")||role(a,"SHELTER");}
 private boolean secretary(Authentication a){return role(a,"SECRETARY");}
 private void requireSecretary(Authentication a){require(secretary(a),HttpStatus.FORBIDDEN,"Secrétaire requise");}
 private void admin(Authentication a){require(role(a,"ADMIN"),HttpStatus.FORBIDDEN,"Administrateur requis");}
 private boolean vetOwn(Authentication a,Veterinaire v){return role(a,"VET")&&a.getName().equals(v.compteId);}
 private void vetAccess(Authentication a,Veterinaire v){require(vetOwn(a,v),HttpStatus.FORBIDDEN,"Ce planning ne vous appartient pas");}
 private Veterinaire v(Long id){return vets.findById(id).orElseThrow(()->err(HttpStatus.NOT_FOUND,"Vétérinaire introuvable"));}
 private Veterinaire lock(Long id){var v=vets.lock(id).orElseThrow(()->err(HttpStatus.NOT_FOUND,"Vétérinaire introuvable"));em.refresh(v,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);return v;}
 private Disponibilite d(Long id){return slots.findById(id).orElseThrow(()->err(HttpStatus.NOT_FOUND,"Créneau introuvable"));}
 private RendezVous r(Long id){return bookings.findById(id).orElseThrow(()->err(HttpStatus.NOT_FOUND,"Rendez-vous introuvable"));}
 private Consultation c(Long id){return medical.findById(id).orElseThrow(()->err(HttpStatus.NOT_FOUND,"Consultation introuvable"));}
 private boolean doctorVisible(RendezVous r){return r.statut==StatutRDV.CONFIRME||r.statut==StatutRDV.TERMINE;}
 private void readBooking(Authentication a,RendezVous r){require((owner(a)&&a.getName().equals(r.utilisateurId))||(vetOwn(a,r.veterinaire)&&doctorVisible(r))||secretary(a),HttpStatus.FORBIDDEN,"Accès au rendez-vous interdit");}
 private boolean active(RendezVous r){return r.statut==StatutRDV.EN_ATTENTE||r.statut==StatutRDV.CONFIRME;}
 private boolean future(Disponibilite d){return LocalDateTime.of(d.date,d.heureDebut).isAfter(now());}
 private void free(Disponibilite d){require(d.disponible&&future(d)&&d.veterinaire.actif,HttpStatus.CONFLICT,"Ce créneau n'est plus disponible");}
 public Page<Vet> search(Authentication a,String nom,String spec,String ville,Pageable p){return vets.search(nom.trim(),spec.trim(),ville.trim(),role(a,"ADMIN"),p).map(ApiMapper::vet);}
 public Map<String,List<String>> filters(){return Map.of("villes",vets.activeCities(),"specialites",vets.activeSpecialties());}
 public Vet getVet(Long id){return ApiMapper.vet(v(id));}
 public Vet saveVet(Authentication a,Long id,VetInput input){admin(a);if(directory!=null)directory.verifyVeterinarian(input.compteId().trim());var v=id==null?new Veterinaire():lock(id);v.nom=input.nom().trim();v.specialite=input.specialite().trim();v.telephone=input.telephone();v.adresse=input.adresse();v.compteId=input.compteId().trim();require(!Set.of("owner1","owner2","admin","secretary").contains(v.compteId.toLowerCase(Locale.ROOT)),HttpStatus.BAD_REQUEST,"Identifiant réservé à un autre rôle");v.email=input.email();v.ville=input.ville()==null?null:input.ville().trim();v.description=input.description();v=vets.saveAndFlush(v);if(id==null){if(!Boolean.FALSE.equals(input.planningInitial()))initialPlanning(v,now().toLocalDate().plusDays(1));v.planningInitialise=true;}return ApiMapper.vet(v);}
 public void deleteVet(Authentication a,Long id){admin(a);var v=lock(id);require(!bookings.existsByVeterinaireId(id),HttpStatus.CONFLICT,"Suppression impossible : ce vétérinaire possède un historique de rendez-vous à conserver.");slots.deleteAll(slots.findByVeterinaireId(id));slots.flush();vets.delete(v);vets.flush();}
 public List<Slot> listSlots(Authentication a,Long id,LocalDate date,boolean libre){var v=v(id);boolean only=libre||!(vetOwn(a,v)||secretary(a));return slots.search(id,date,only,now().toLocalDate(),now().toLocalTime()).stream().map(ApiMapper::slot).toList();}
 public Slot getSlot(Authentication a,Long id){var d=d(id);require(vetOwn(a,d.veterinaire)||(d.disponible&&future(d)),HttpStatus.NOT_FOUND,"Créneau indisponible");return ApiMapper.slot(d);}
 private Slot changeSlot(Authentication a,Long vetId,Long slotId,SlotInput input){var v=lock(vetId);require(vetOwn(a,v)||secretary(a),HttpStatus.FORBIDDEN,"Planning non autorisé");var d=slotId==null?new Disponibilite():d(slotId);if(slotId!=null){em.refresh(d);require(d.disponible&&!bookings.existsByDisponibiliteId(slotId),HttpStatus.CONFLICT,"Créneau réservé ou historique à conserver");}
 var start=input.heureDebut();var end=input.heureFin()==null?start.plusMinutes(duration):input.heureFin();require(end.isAfter(start)&&LocalDateTime.of(input.date(),start).isAfter(now()),HttpStatus.BAD_REQUEST,"Créneau futur avec fin après début requis");
 require(slots.findByVeterinaireIdAndDate(vetId,input.date()).stream().noneMatch(x->!Objects.equals(x.id,slotId)&&start.isBefore(x.heureFin)&&end.isAfter(x.heureDebut)),HttpStatus.CONFLICT,"Chevauchement de créneaux");
 d.veterinaire=v;d.date=input.date();d.heureDebut=start;d.heureFin=end;return ApiMapper.slot(slots.save(d));}
 public Slot addSlot(Authentication a,Long id,SlotInput i){return changeSlot(a,id,null,i);}
 public Slot editSlot(Authentication a,Long id,SlotInput i){return changeSlot(a,d(id).veterinaire.id,id,i);}
 public void deleteSlot(Authentication a,Long id){var d=d(id);var v=lock(d.veterinaire.id);require(vetOwn(a,v)||secretary(a),HttpStatus.FORBIDDEN,"Planning non autorisé");em.refresh(d);require(d.disponible&&!bookings.existsByDisponibiliteId(id),HttpStatus.CONFLICT,"Créneau réservé ou historique");slots.delete(d);}
 private RangeResult addRangeFor(Veterinaire v,LocalDate date,LocalTime start,LocalTime end){
  long minutes=java.time.Duration.between(start,end).toMinutes();
  require(minutes>=duration&&minutes%duration==0&&LocalDateTime.of(date,start).isAfter(now()),HttpStatus.BAD_REQUEST,"Choisissez une plage future dont la durée est un multiple de "+duration+" minutes.");
  var existing=slots.findByVeterinaireIdAndDate(v.id,date);int added=0,skipped=0;
  for(int offset=0;offset<minutes;offset+=duration){var t=start.plusMinutes(offset);var finish=t.plusMinutes(duration);
   if(existing.stream().anyMatch(x->t.isBefore(x.heureFin)&&finish.isAfter(x.heureDebut))){skipped++;continue;}
   var d=new Disponibilite();d.veterinaire=v;d.date=date;d.heureDebut=t;d.heureFin=finish;slots.save(d);added++;
  }
  return new RangeResult(added,skipped);
 }
 private void initialPlanning(Veterinaire v,LocalDate date){for(int day=0;day<14;day++)addRangeFor(v,date.plusDays(day),LocalTime.of(9,0),LocalTime.of(12,0));}
 public RangeResult addRange(Authentication a,Long id,SlotRange range){
  var v=lock(id);require(vetOwn(a,v)||secretary(a),HttpStatus.FORBIDDEN,"Planning non autorisé");var result=addRangeFor(v,range.date(),range.heureDebut(),range.heureFin());v.planningInitialise=true;return result;
 }
 public RangeResult addMultiRange(Authentication a,Long id,MultiRange range){
  var v=lock(id);require(secretary(a),HttpStatus.FORBIDDEN,"Secrétaire requise");require(v.actif,HttpStatus.CONFLICT,"Vétérinaire inactif");int added=0,skipped=0;
  for(int day=0;day<range.jours();day++){var result=addRangeFor(v,range.date().plusDays(day),range.heureDebut(),range.heureFin());added+=result.crees();skipped+=result.ignores();}
  v.planningInitialise=true;return new RangeResult(added,skipped);
 }
 public Booking book(Authentication a,BookingInput i){
  require(owner(a)||secretary(a),HttpStatus.FORBIDDEN,"Propriétaire ou secrétaire requis");
  String who=secretary(a)?i.utilisateurId():a.getName();
  require(who!=null&&!who.isBlank(),HttpStatus.BAD_REQUEST,"Identifiant du propriétaire requis");
  require(secretary(a)||i.utilisateurId()==null||i.utilisateurId().isBlank()||a.getName().equals(i.utilisateurId()),HttpStatus.FORBIDDEN,"Vous ne pouvez réserver que pour votre compte");
  if(directory!=null)directory.verifyOwner(who.trim());
  var d=d(i.disponibiliteId());var v=lock(d.veterinaire.id);em.refresh(d);free(d);
  var r=new RendezVous();r.utilisateurId=who.trim();r.animalId=i.animalId();r.nomAnimal=i.nomAnimal();r.motif=i.motif();r.veterinaire=v;
  if(secretary(a))r.statut=StatutRDV.CONFIRME;
  assign(r,d);return ApiMapper.booking(bookings.saveAndFlush(r));
 }
 private void assign(RendezVous r,Disponibilite d){d.disponible=false;r.disponibilite=d;r.reservationActive=d;r.dateHeure=LocalDateTime.of(d.date,d.heureDebut);}
 private RendezVous lockedBooking(Long id){var r=r(id);lock(r.veterinaire.id);em.refresh(r);em.refresh(r.disponibilite);return r;}
 public Booking detail(Authentication a,Long id){var r=r(id);readBooking(a,r);return ApiMapper.booking(r);}
 public List<Booking> mine(Authentication a,StatutRDV statut,String animal,LocalDate from,LocalDate to){var list=owner(a)?bookings.findByUtilisateurIdOrderByDateHeureDesc(a.getName()):role(a,"VET")?bookings.findByVeterinaireCompteIdOrderByDateHeureDesc(a.getName()):secretary(a)?bookings.findAll():List.<RendezVous>of();return list.stream().filter(r->(!role(a,"VET")||doctorVisible(r))&&(statut==null||r.statut==statut)&&(animal==null||animal.equals(r.animalId))&&(from==null||!r.dateHeure.toLocalDate().isBefore(from))&&(to==null||!r.dateHeure.toLocalDate().isAfter(to))).map(ApiMapper::booking).toList();}
 public List<Booking> vetBookings(Authentication a,Long id){var vet=v(id);require(vetOwn(a,vet)||secretary(a),HttpStatus.FORBIDDEN,"Planning non autorisé");return bookings.findByVeterinaireIdOrderByDateHeureDesc(id).stream().filter(r->secretary(a)||doctorVisible(r)).map(ApiMapper::booking).toList();}
 public Booking confirm(Authentication a,Long id){var r=lockedBooking(id);requireSecretary(a);require(r.statut==StatutRDV.EN_ATTENTE,HttpStatus.CONFLICT,"Transition invalide");require(r.dateHeure.isAfter(now()),HttpStatus.CONFLICT,"Ce rendez-vous est passé : reportez-le à une date future ou annulez-le.");r.statut=StatutRDV.CONFIRME;return ApiMapper.booking(r);}
 public Booking cancel(Authentication a,Long id){var r=lockedBooking(id);require(secretary(a)||(owner(a)&&a.getName().equals(r.utilisateurId)),HttpStatus.FORBIDDEN,"Secrétaire ou propriétaire requis");require(active(r),HttpStatus.CONFLICT,"Rendez-vous déjà clos");r.statut=StatutRDV.ANNULE;r.reservationActive=null;r.planningEnvoyeLe=null;if(future(r.disponibilite))r.disponibilite.disponible=true;return ApiMapper.booking(r);}
 public Booking move(Authentication a,Long id,MoveInput i){var r=lockedBooking(id);require(secretary(a)||(owner(a)&&a.getName().equals(r.utilisateurId)),HttpStatus.FORBIDDEN,"Secrétaire ou propriétaire requis");require(active(r),HttpStatus.CONFLICT,"Rendez-vous clos");var next=d(i.disponibiliteId());require(next.veterinaire.id.equals(r.veterinaire.id),HttpStatus.BAD_REQUEST,"Choisissez un créneau du même vétérinaire");em.refresh(next);free(next);if(future(r.disponibilite))r.disponibilite.disponible=true;assign(r,next);r.statut=StatutRDV.EN_ATTENTE;r.planningEnvoyeLe=null;return ApiMapper.booking(r);}
 private void apply(Consultation c,ConsultationInput i){c.diagnostic=i.diagnostic();c.traitement=i.traitement();c.observations=i.observations();c.prix=i.prix();}
 public Medical consult(Authentication a,Long id,ConsultationInput i){var r=lockedBooking(id);vetAccess(a,r.veterinaire);require(r.statut==StatutRDV.CONFIRME&&!medical.existsByRendezVousId(id),HttpStatus.CONFLICT,"Rendez-vous confirmé et sans consultation requis");require(!r.dateHeure.isAfter(now()),HttpStatus.CONFLICT,"Le rendez-vous n'a pas encore eu lieu");var c=new Consultation();c.date=now().toLocalDate();c.rendezVous=r;apply(c,i);r.statut=StatutRDV.TERMINE;r.reservationActive=null;r.consultation=medical.saveAndFlush(c);return ApiMapper.medical(c);}
 public Medical getMedical(Authentication a,Long id){var c=c(id);require((owner(a)&&a.getName().equals(c.rendezVous.utilisateurId))||vetOwn(a,c.rendezVous.veterinaire),HttpStatus.FORBIDDEN,"Accès médical interdit");return ApiMapper.medical(c);}
 public Medical editMedical(Authentication a,Long id,ConsultationInput i){var c=c(id);vetAccess(a,c.rendezVous.veterinaire);apply(c,i);return ApiMapper.medical(c);}
 public List<Medical> history(Authentication a,String animal){require(owner(a)||role(a,"VET"),HttpStatus.FORBIDDEN,"Accès médical interdit");var list=owner(a)?medical.history(a.getName(),animal):medical.findByRendezVousVeterinaireCompteIdOrderByDateDesc(a.getName());return list.stream().filter(c->animal==null||animal.equals(c.rendezVous.animalId)).map(ApiMapper::medical).toList();}

 public List<Booking> publishPlanning(Authentication a,PlanningInput input){
  requireSecretary(a);lock(input.veterinaireId());require(!input.date().isBefore(now().toLocalDate()),HttpStatus.BAD_REQUEST,"Date de planning passée");
  var rows=bookings.findByVeterinaireIdOrderByDateHeureDesc(input.veterinaireId()).stream().filter(r->r.statut==StatutRDV.CONFIRME&&r.dateHeure.toLocalDate().equals(input.date())).sorted(java.util.Comparator.comparing(r->r.dateHeure)).toList();
  require(!rows.isEmpty(),HttpStatus.CONFLICT,"Aucun rendez-vous confirmé pour cette date");
  var t=now();rows.forEach(r->r.planningEnvoyeLe=t);return rows.stream().map(ApiMapper::booking).toList();
 }
 public Statistics statistics(Authentication a){
  admin(a);var vs=vets.findAll();var rs=bookings.findAll();var cs=medical.findAll();
  var statuts=new LinkedHashMap<String,Long>();for(var st:StatutRDV.values())statuts.put(st.name(),rs.stream().filter(r->r.statut==st).count());
  var details=vs.stream().map(v->new VetStats(v.id,v.nom,rs.stream().filter(r->r.veterinaire.id.equals(v.id)).count(),cs.stream().filter(c->c.rendezVous.veterinaire.id.equals(v.id)).count())).toList();
  return new Statistics(vs.size(),vs.stream().filter(v->v.actif).count(),rs.size(),cs.size(),cs.stream().map(c->c.prix).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add),statuts,details);
 }
}