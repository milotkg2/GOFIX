import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { IonicModule } from '@ionic/angular';
import { AdminPageRoutingModule } from './admin-routing.module';
import { SharedModule } from '../shared/shared.module';
import { ServicesAdminPage } from './services-admin/services-admin.page';
import { ReservationsAdminPage } from './reservations-admin/reservations-admin.page';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    IonicModule,
    AdminPageRoutingModule,
    SharedModule,
  ],
  declarations: [ServicesAdminPage, ReservationsAdminPage],
})
export class AdminPageModule {}
