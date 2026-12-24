
import { Routes } from '@angular/router';

import { LoginComponent } from './pages/login/login.component';
import { OffersComponent } from './pages/offers/offers.component';
import { RegisterComponent } from './pages/register/register.component';
import { StudentDashboardComponent } from './pages/student-dashboard/student-dashboard.component';
import { CompanyDashboardComponent } from './pages/company-dashboard/company-dashboard.component';
import { CreateOfferComponent } from './pages/create-offer/create-offer.component';
import { MyOffersComponent } from './pages/my-offers/my-offers.component';
import { EditOfferComponent } from './pages/edit-offer/edit-offer.component';
import { ApplyOfferComponent } from './pages/apply-offer/apply-offer.component';
import { MyApplicationsComponent } from './pages/my-applications/my-applications.component';
import { CompanyApplicationsComponent } from './pages/company-applications/company-applications.component';
import { AdminDashboardComponent } from './pages/admin-dashboard/admin-dashboard.component';
import { HomeComponent } from './pages/home/home.component';

import { authGuard, roleGuard } from './guards/auth.guard';

export const routes: Routes = [

  {
    path: 'home',
    component: HomeComponent
  },

  {
    path: 'login',
    component: LoginComponent
  },

  {
    path: 'register',
    component: RegisterComponent
  },

  {
    path: 'offers',
    component: OffersComponent
  },

  {
    path: 'admin-dashboard',
    component: AdminDashboardComponent,
    canActivate: [authGuard, roleGuard('ADMIN')]
  },

  {
    path: 'student-dashboard',
    component: StudentDashboardComponent,
    canActivate: [authGuard, roleGuard('STUDENT')]
  },

  {
    path: 'company-dashboard',
    component: CompanyDashboardComponent,
    canActivate: [authGuard, roleGuard('COMPANY')]
  },

  {
    path: 'create-offer',
    component: CreateOfferComponent,
    canActivate: [authGuard, roleGuard('COMPANY')]
  },

  {
    path: 'my-offers',
    component: MyOffersComponent,
    canActivate: [authGuard, roleGuard('COMPANY')]
  },

  {
    path: 'edit-offer/:id',
    component: EditOfferComponent,
    canActivate: [authGuard, roleGuard('COMPANY')]
  },

  {
    path: 'company-applications',
    component: CompanyApplicationsComponent,
    canActivate: [authGuard, roleGuard('COMPANY')]
  },

  {
    path: 'apply/:id',
    component: ApplyOfferComponent,
    canActivate: [authGuard, roleGuard('STUDENT')]
  },

  {
    path: 'my-applications',
    component: MyApplicationsComponent,
    canActivate: [authGuard, roleGuard('STUDENT')]
  },

  // Default route: open the homepage
  {
    path: '',
    redirectTo: 'home',
    pathMatch: 'full'
  },

  // Unknown URLs: redirect to the homepage
  {
    path: '**',
    redirectTo: 'home'
  }

];
