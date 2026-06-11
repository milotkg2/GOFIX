import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { authGuard } from '../core/guards/auth.guard';
import { BookPage } from './book/book.page';
import { MyReservationsPage } from './my-reservations/my-reservations.page';

const routes: Routes = [
  {
    path: 'book',
    component: BookPage,
    canActivate: [authGuard],
  },
  {
    path: 'my',
    component: MyReservationsPage,
    canActivate: [authGuard],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class ReservationsPageRoutingModule {}
