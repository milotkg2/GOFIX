import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { IonicModule } from '@ionic/angular';
import { ServicesPageRoutingModule } from './services-routing.module';
import { ServicesListPage } from './services-list/services-list.page';

@NgModule({
  imports: [CommonModule, RouterModule, IonicModule, ServicesPageRoutingModule],
  declarations: [ServicesListPage],
})
export class ServicesPageModule {}
