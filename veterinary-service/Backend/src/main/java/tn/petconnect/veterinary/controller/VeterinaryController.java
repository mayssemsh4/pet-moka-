package tn.petconnect.veterinary.controller;
import tn.petconnect.veterinary.dto.Api.*;
import tn.petconnect.veterinary.enums.StatutRDV;
import tn.petconnect.veterinary.service.VeterinaryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import java.time.*;
import java.util.*;
@io.swagger.v3.oas.annotations.tags.Tag(name="MS3 Vétérinaire",description="API REST : annuaire, créneaux, réservations, consultations et administration")
@RestController @RequestMapping("/api")
public class VeterinaryController {
private final VeterinaryService s;
public VeterinaryController(VeterinaryService s){this.s=s;}
@io.swagger.v3.oas.annotations.Operation(summary="Identité authentifiée")
@GetMapping("/me") Map<String,Object> me(Authentication a){return Map.of("username",a.getName(),"roles",a.getAuthorities().stream().map(x->x.getAuthority()).toList());}
@io.swagger.v3.oas.annotations.Operation(summary="Rechercher les vétérinaires")
@GetMapping("/veterinaires") Map<String,Object> vets(Authentication a,@RequestParam(defaultValue="") String nom,@RequestParam(defaultValue="") String specialite,@RequestParam(defaultValue="") String ville,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="false") boolean recent){var result=s.search(a,nom,specialite,ville,PageRequest.of(Math.max(0,page),Math.max(1,Math.min(100,size)),recent?Sort.by(Sort.Direction.DESC,"id"):Sort.by("nom","id")));return Map.of("content",result.getContent(),"totalPages",result.getTotalPages(),"totalElements",result.getTotalElements(),"page",result.getNumber(),"size",result.getSize());}
@io.swagger.v3.oas.annotations.Operation(summary="Filtres actifs")
@GetMapping("/veterinaires/filtres") Map<String,List<String>> filters(){return s.filters();}
@io.swagger.v3.oas.annotations.Operation(summary="Consulter un vétérinaire")
@GetMapping("/veterinaires/{id}") Vet vet(@PathVariable Long id){return s.getVet(id);}
@io.swagger.v3.oas.annotations.Operation(summary="Admin : créer un vétérinaire")
@PostMapping("/veterinaires") @ResponseStatus(HttpStatus.CREATED) Vet addVet(Authentication a,@Valid @RequestBody VetInput i){return s.saveVet(a,null,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Admin : modifier un vétérinaire")
@PutMapping("/veterinaires/{id}") Vet editVet(Authentication a,@PathVariable Long id,@Valid @RequestBody VetInput i){return s.saveVet(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Admin : supprimer sans historique")
@DeleteMapping("/veterinaires/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteVet(Authentication a,@PathVariable Long id){s.deleteVet(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Lister les créneaux")
@GetMapping("/veterinaires/{id}/disponibilites") List<Slot> slots(Authentication a,@PathVariable Long id,@RequestParam(required=false) LocalDate date,@RequestParam(defaultValue="true") boolean libre){return s.listSlots(a,id,date,libre);}
@io.swagger.v3.oas.annotations.Operation(summary="Ajouter un créneau")
@PostMapping("/veterinaires/{id}/disponibilites") @ResponseStatus(HttpStatus.CREATED) Slot addSlot(Authentication a,@PathVariable Long id,@Valid @RequestBody SlotInput i){return s.addSlot(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Générer les créneaux d’une journée")
@PostMapping("/veterinaires/{id}/disponibilites/plage") @ResponseStatus(HttpStatus.CREATED) RangeResult addRange(Authentication a,@PathVariable Long id,@Valid @RequestBody SlotRange i){return s.addRange(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Secrétaire : générer une période")
@PostMapping("/veterinaires/{id}/disponibilites/periode") @ResponseStatus(HttpStatus.CREATED) RangeResult addMultiRange(Authentication a,@PathVariable Long id,@Valid @RequestBody MultiRange i){return s.addMultiRange(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Consulter un créneau")
@GetMapping("/disponibilites/{id}") Slot slot(Authentication a,@PathVariable Long id){return s.getSlot(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Modifier un créneau libre")
@PutMapping("/disponibilites/{id}") Slot editSlot(Authentication a,@PathVariable Long id,@Valid @RequestBody SlotInput i){return s.editSlot(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Supprimer un créneau libre sans historique")
@DeleteMapping("/disponibilites/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteSlot(Authentication a,@PathVariable Long id){s.deleteSlot(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Propriétaire ou secrétaire : réserver")
@PostMapping("/rendez-vous") @ResponseStatus(HttpStatus.CREATED) Booking book(Authentication a,@Valid @RequestBody BookingInput i){return s.book(a,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Rendez-vous accessibles selon le rôle")
@GetMapping({"/rendez-vous","/rendez-vous/mine"}) List<Booking> mine(Authentication a,@RequestParam(required=false) StatutRDV statut,@RequestParam(required=false) String animalId,@RequestParam(required=false) LocalDate from,@RequestParam(required=false) LocalDate to){return s.mine(a,statut,animalId,from,to);}
@io.swagger.v3.oas.annotations.Operation(summary="Détail autorisé d’un rendez-vous")
@GetMapping("/rendez-vous/{id}") Booking booking(Authentication a,@PathVariable Long id){return s.detail(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Planning autorisé")
@GetMapping("/veterinaires/{id}/rendez-vous") List<Booking> vetBook(Authentication a,@PathVariable Long id){return s.vetBookings(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Secrétaire : confirmer")
@PatchMapping("/rendez-vous/{id}/confirmer") Booking confirm(Authentication a,@PathVariable Long id){return s.confirm(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Annuler un rendez-vous")
@PatchMapping("/rendez-vous/{id}/annuler") Booking cancel(Authentication a,@PathVariable Long id){return s.cancel(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Reporter un rendez-vous")
@PatchMapping("/rendez-vous/{id}/reporter") Booking move(Authentication a,@PathVariable Long id,@Valid @RequestBody MoveInput i){return s.move(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Vétérinaire : enregistrer la consultation")
@PostMapping("/rendez-vous/{id}/consultation") @ResponseStatus(HttpStatus.CREATED) Medical addMedical(Authentication a,@PathVariable Long id,@Valid @RequestBody ConsultationInput i){return s.consult(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Consulter le dossier médical autorisé")
@GetMapping("/consultations/{id}") Medical medical(Authentication a,@PathVariable Long id){return s.getMedical(a,id);}
@io.swagger.v3.oas.annotations.Operation(summary="Vétérinaire : modifier la consultation")
@PutMapping("/consultations/{id}") Medical updateMedical(Authentication a,@PathVariable Long id,@Valid @RequestBody ConsultationInput i){return s.editMedical(a,id,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Historique médical autorisé")
@GetMapping({"/consultations/mine","/historique-medical"}) List<Medical> history(Authentication a,@RequestParam(required=false) String animalId){return s.history(a,animalId);}
 
@io.swagger.v3.oas.annotations.Operation(summary="Secrétaire : transmettre le planning")
@PostMapping("/planning/envoyer") List<Booking> publish(Authentication a,@Valid @RequestBody PlanningInput i){return s.publishPlanning(a,i);}
@io.swagger.v3.oas.annotations.Operation(summary="Admin : statistiques")
@GetMapping("/admin/statistiques") Statistics statistics(Authentication a){return s.statistics(a);}
}
