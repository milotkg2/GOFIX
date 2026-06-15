import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { IonicModule } from '@ionic/angular';
import { ServicesPageRoutingModule } from './services-routing.module';
import { SharedModule } from '../shared/shared.module';
import { ServicesListPage } from './services-list/services-list.page';

@NgModule({
  imports: [CommonModule, RouterModule, IonicModule, ServicesPageRoutingModule, SharedModule],
  declarations: [ServicesListPage],
})
export class ServicesPageModule {}
