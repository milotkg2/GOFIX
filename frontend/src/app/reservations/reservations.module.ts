import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { IonicModule } from '@ionic/angular';
import { ReservationsPageRoutingModule } from './reservations-routing.module';
import { BookPage } from './book/book.page';
import { MyReservationsPage } from './my-reservations/my-reservations.page';
import { TrackingPage } from './tracking/tracking.page';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    IonicModule,
    ReservationsPageRoutingModule,
  ],
  declarations: [BookPage, MyReservationsPage, TrackingPage],
})
export class ReservationsPageModule {}
