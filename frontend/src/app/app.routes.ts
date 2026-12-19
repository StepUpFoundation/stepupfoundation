import { Routes } from '@angular/router';

import { AdminComponent } from './admin/admin.component';
import { HomeComponent } from './home/home.component';

export const routes: Routes = [
  { path: '', component: HomeComponent, title: 'Step Up Foundation' },
  { path: 'admin', component: AdminComponent, title: 'Step Up Foundation Admin' },
  { path: '**', redirectTo: '' }
];
