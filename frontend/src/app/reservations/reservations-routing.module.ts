import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { authGuard, clientOnlyGuard } from '../core/guards/auth.guard';
import { BookPage } from './book/book.page';
import { MyReservationsPage } from './my-reservations/my-reservations.page';
import { TrackingPage } from './tracking/tracking.page';

const routes: Routes = [
  {
    path: 'book',
    component: BookPage,
    canActivate: [clientOnlyGuard],
  },
  {
    path: 'my',
    component: MyReservationsPage,
    canActivate: [clientOnlyGuard],
  },
  {
    path: ':id/tracking',
    component: TrackingPage,
    canActivate: [authGuard],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ReservationsPageRoutingModule {}
