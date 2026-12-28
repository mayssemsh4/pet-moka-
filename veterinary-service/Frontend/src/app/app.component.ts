import {Component,inject,OnInit} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {RouterLink,RouterLinkActive,RouterOutlet} from '@angular/router';
import {demoAccount,demoMode,currentRole,accountId,commonSession,VeterinaireService} from './features/veterinary/services/api';
import {roleHome} from './features/veterinary/veterinary.routes';
@Component({selector:'app-root',standalone:true,imports:[RouterLink,RouterLinkActive,RouterOutlet,FormsModule],template:`
<header><div class="nav"><a class="brand" [routerLink]="home()"><span>🐾</span> Pet<span>Connect</span></a><nav>
@if(role()==='OWNER'||role()==='SHELTER'){<a routerLink="/veterinary" routerLinkActive="active">Rendez-vous</a><a routerLink="/appointments" routerLinkActive="active">Mes rendez-vous</a><a routerLink="/history" routerLinkActive="active">Historique médical</a>}
@if(role()==='VET'){<a routerLink="/dashboard" routerLinkActive="active">Tableau de bord</a><a routerLink="/planning" routerLinkActive="active">Planning</a><a routerLink="/consultations" routerLinkActive="active">Consultations</a>}
@if(role()==='SECRETARY'){<a routerLink="/secretariat" routerLinkActive="active">Secrétariat</a><a routerLink="/veterinary" routerLinkActive="active">Nouveau rendez-vous</a><a routerLink="/planning" routerLinkActive="active">Disponibilités</a>}
@if(role()==='ADMIN'){<a routerLink="/admin" routerLinkActive="active">Administration</a>}
</nav>@if(demo()){<label class="account">Compte de test (autonome)<select [ngModel]="account()" (ngModelChange)="change($event)">@for(a of accounts;track a.id){<option [ngValue]="a.id">{{a.label}}</option>}</select></label>}@else{<small>{{session()?.prenom}} {{session()?.nom||identity()}} · {{role()}}</small>}</div></header><main><router-outlet/></main><footer>PetConnect · Veterinary Service</footer>`})
export class AppComponent implements OnInit {session=commonSession;account=demoAccount;demo=demoMode;identity=accountId;role=currentRole;home=roleHome;api=inject(VeterinaireService);baseAccounts=[{id:'owner1',label:'Propriétaire · Luna'},{id:'owner2',label:'Propriétaire · Milo'},{id:'secretary',label:'Secrétaire'},{id:'admin',label:'Administrateur'}];accounts=[...this.baseAccounts];
 ngOnInit(){if(!this.demo())return;this.refreshAccounts();this.api.changed.subscribe(()=>this.refreshAccounts());}
 refreshAccounts(){this.api.all().subscribe({next:p=>{const vets=p.filter(v=>v.actif&&v.compteId&&!this.baseAccounts.some(a=>a.id===v.compteId));this.accounts=[...this.baseAccounts,...vets.map(v=>({id:v.compteId,label:'Vétérinaire · '+v.nom}))];if(!this.accounts.some(a=>a.id===this.account()))this.change('owner1');},error:e=>{if(e.status===401&&!this.baseAccounts.some(a=>a.id===this.account()))this.change('owner1');}});}
 change(a:string){demoAccount.set(a);sessionStorage.setItem('petconnect-demo-account',a);window.location.assign(roleHome());}}
