export interface Vet {id:number;nom:string;specialite:string;telephone:string;adresse:string;compteId:string;actif:boolean;email:string|null;ville:string|null;description:string|null}
export interface Slot {id:number;veterinaireId:number;date:string;heureDebut:string;heureFin:string;disponible:boolean}
export type Status='EN_ATTENTE'|'CONFIRME'|'ANNULE'|'TERMINE';
export interface Booking {id:number;utilisateurId:string;animalId:string;nomAnimal:string;dateHeure:string;motif:string;statut:Status;veterinaireId:number;veterinaire:string;disponibiliteId:number;consultationId:number|null;planningEnvoyeLe:string|null}
export interface Medical {id:number;date:string;diagnostic:string;traitement:string;observations:string;prix:number;rendezVous:Booking}
export interface Page<T>{content:T[];totalPages:number;totalElements:number;page:number;size:number}

export interface Stats{veterinaires:number;actifs:number;rendezVous:number;consultations:number;chiffreAffaires:number;statuts:Record<string,number>;parVeterinaire:{id:number;nom:string;rendezVous:number;consultations:number}[]}
