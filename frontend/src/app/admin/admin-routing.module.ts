import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { adminGuard } from '../core/guards/auth.guard';
import { ServicesAdminPage } from './services-admin/services-admin.page';
import { ReservationsAdminPage } from './reservations-admin/reservations-admin.page';

const routes: Routes = [
  {
    path: 'services',
    component: ServicesAdminPage,
    canActivate: [adminGuard],
  },
  {
    path: 'reservations',
    component: ReservationsAdminPage,
    canActivate: [adminGuard],
  },
  {
    path: '',
    redirectTo: 'services',
    pathMatch: 'full',
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AdminPageRoutingModule {}
