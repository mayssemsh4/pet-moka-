package tn.petconnect.veterinary.mapper;
import tn.petconnect.veterinary.dto.Api.*;
import tn.petconnect.veterinary.entity.*;
public final class ApiMapper {
public static Vet vet(Veterinaire v){return new Vet(v.id,v.nom,v.specialite,v.telephone,v.adresse,v.compteId,v.actif,v.email,v.ville,v.description);}
public static Slot slot(Disponibilite d){return new Slot(d.id,d.veterinaire.id,d.date,d.heureDebut,d.heureFin,d.disponible);}
public static Booking booking(RendezVous r){return new Booking(r.id,r.utilisateurId,r.animalId,r.nomAnimal,r.dateHeure,r.motif,r.statut,r.veterinaire.id,r.veterinaire.nom,r.disponibilite.id,r.consultation==null?null:r.consultation.id,r.planningEnvoyeLe);}
public static Medical medical(Consultation c){return new Medical(c.id,c.date,c.diagnostic,c.traitement,c.observations,c.prix,booking(c.rendezVous));}
}
