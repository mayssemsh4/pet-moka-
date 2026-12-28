import {Routes,Router} from '@angular/router';
import {inject} from '@angular/core';
import {currentRole,Role} from './services/api';
import {BookingPage,AppointmentsPage,HistoryPage,PlanningPage,AdminPage} from './pages/pages';
export function roleHome(){return currentRole()==='ADMIN'?'/admin':currentRole()==='VET'?'/dashboard':currentRole()==='SECRETARY'?'/secretariat':'/veterinary';}
const guard=(...roles:Role[])=>()=>roles.includes(currentRole() as Role)||inject(Router).parseUrl(roleHome());
export const routes:Routes=[{path:'',pathMatch:'full',redirectTo:'veterinary'},{path:'veterinary',component:BookingPage,canActivate:[guard('OWNER','SHELTER','SECRETARY')]},{path:'appointments',component:AppointmentsPage,canActivate:[guard('OWNER','SHELTER')]},{path:'dashboard',component:AppointmentsPage,data:{dashboard:true},canActivate:[guard('VET')]},{path:'consultations',component:AppointmentsPage,canActivate:[guard('VET')]},{path:'history',component:HistoryPage,canActivate:[guard('OWNER','SHELTER')]},{path:'secretariat',component:AppointmentsPage,canActivate:[guard('SECRETARY')]},{path:'planning',component:PlanningPage,canActivate:[guard('VET','SECRETARY')]},{path:'admin',component:AdminPage,canActivate:[guard('ADMIN')]},{path:'**',redirectTo:'veterinary'}];
