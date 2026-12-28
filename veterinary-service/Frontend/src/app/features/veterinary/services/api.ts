import {Injectable,inject,signal,computed} from '@angular/core';
import {HttpClient,HttpInterceptorFn,HttpParams} from '@angular/common/http';
import {Subject,tap,expand,reduce,EMPTY} from 'rxjs';
import {Vet,Slot,Booking,Medical,Page,Stats} from '../models/types';
export const demoAccount=signal(sessionStorage.getItem('petconnect-demo-account')||'owner1');
export type Role='OWNER'|'VET'|'SECRETARY'|'ADMIN'|'SHELTER';
export interface CommonSession {subject:string;userId?:number|string;role:Role|'USER'|'VETERINARIAN';accessToken:string;nom?:string;prenom?:string;email?:string}
export const demoMode=signal(true);
export const commonSession=signal<CommonSession|null>(null);
export const gatewayPrefix=signal('');
export function configureVeterinaryGateway(prefix='/api/veterinary'){gatewayPrefix.set(prefix.replace(/\/$/,''));}
export function disableDemo(){demoMode.set(false);}
export function setCommonSession(session:CommonSession){disableDemo();commonSession.set(session);}
export function clearCommonSession(){disableDemo();commonSession.set(null);}
export const accountId=computed(()=>String(commonSession()?.userId??commonSession()?.subject??'')||(demoMode()?demoAccount():''));
export const currentRole=computed<Role|null>(()=>(commonSession()?.role==='USER'?'OWNER':commonSession()?.role==='VETERINARIAN'?'VET':commonSession()?.role as Role|undefined)||(demoMode()?(demoAccount()==='admin'?'ADMIN':demoAccount()==='secretary'?'SECRETARY':['owner1','owner2'].includes(demoAccount())?'OWNER':'VET'):null));
export const authInterceptor:HttpInterceptorFn=(r,next)=>{
 // Never rewrite other group services' API requests when registered in the shared app.
 if(!/^\/api\/(veterinaires|disponibilites|rendez-vous|consultations|historique-medical)(?:[/?]|$)/.test(r.url) && !/^\/api\/(admin\/statistiques|planning\/envoyer)(?:[?]|$)/.test(r.url))return next(r);
 const session=commonSession();const authorization=session?'Bearer '+session.accessToken:demoMode()?'Basic '+btoa(demoAccount()+':PetConnect-demo-2026'):'';
 const url=session&&gatewayPrefix()?gatewayPrefix()+r.url.slice(4):r.url;
 return next(r.clone({url,...(authorization?{setHeaders:{Authorization:authorization}}:{})}));
};
@Injectable({providedIn:'root'}) export class VeterinaireService {
 h=inject(HttpClient); changed=new Subject<void>(); all(){return this.list("","","",0,100,true).pipe(expand(p=>p.page+1<p.totalPages?this.list("","","",p.page+1,100,true):EMPTY),reduce((rows,p)=>rows.concat(p.content),[] as Vet[]));} stats(){return this.h.get<Stats>('/api/admin/statistiques')} filters(){return this.h.get<{villes:string[];specialites:string[]}>('/api/veterinaires/filtres')} list(nom='',ville='',specialite='',page=0,size=100,recent=false){return this.h.get<Page<Vet>>('/api/veterinaires',{params:{nom,ville,specialite,page,size,recent}})} save(v:Partial<Vet>,id?:number){return (id?this.h.put<Vet>('/api/veterinaires/'+id,v):this.h.post<Vet>('/api/veterinaires',v)).pipe(tap(()=>this.changed.next()))} delete(id:number){return this.h.delete('/api/veterinaires/'+id).pipe(tap(()=>this.changed.next()))}
}
@Injectable({providedIn:'root'}) export class DisponibiliteService {
 h=inject(HttpClient); period(id:number,body:object){return this.h.post<{crees:number;ignores:number}>('/api/veterinaires/'+id+'/disponibilites/periode',body)} range(id:number,body:object){return this.h.post<{crees:number;ignores:number}>('/api/veterinaires/'+id+'/disponibilites/plage',body)} list(id:number,date?:string,libre=true){let params=new HttpParams().set('libre',libre);if(date)params=params.set('date',date);return this.h.get<Slot[]>('/api/veterinaires/'+id+'/disponibilites',{params})} save(vet:number,body:object,id?:number){return id?this.h.put<Slot>('/api/disponibilites/'+id,body):this.h.post<Slot>('/api/veterinaires/'+vet+'/disponibilites',body)} delete(id:number){return this.h.delete('/api/disponibilites/'+id)}
}
@Injectable({providedIn:'root'}) export class RendezVousService {
 h=inject(HttpClient); forVet(id:number){return this.h.get<Booking[]>('/api/veterinaires/'+id+'/rendez-vous')} publish(veterinaireId:number,date:string){return this.h.post<Booking[]>('/api/planning/envoyer',{veterinaireId,date})} mine(){return this.h.get<Booking[]>('/api/rendez-vous/mine')} book(body:object){return this.h.post<Booking>('/api/rendez-vous',body)} action(id:number,action:string,body:object={}){return this.h.patch<Booking>('/api/rendez-vous/'+id+'/'+action,body)}
}
@Injectable({providedIn:'root'}) export class ConsultationService {
 h=inject(HttpClient); detail(id:number){return this.h.get<Medical>('/api/consultations/'+id)} history(){return this.h.get<Medical[]>('/api/historique-medical')} save(id:number,body:object,edit=false){return edit?this.h.put<Medical>('/api/consultations/'+id,body):this.h.post<Medical>('/api/rendez-vous/'+id+'/consultation',body)}
}
export function errorMessage(e:any){return e?.error?.message||('Erreur API ('+(e?.status||'connexion')+'). Vérifiez que le service est démarré.');}
