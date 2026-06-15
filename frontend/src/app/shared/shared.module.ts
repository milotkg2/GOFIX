import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { IonicModule } from '@ionic/angular';
import { WebNavComponent } from './web-nav/web-nav.component';
import { WebFooterComponent } from './web-footer/web-footer.component';
import { BannerCarouselComponent } from './banner-carousel/banner-carousel.component';

@NgModule({
  declarations: [WebNavComponent, WebFooterComponent, BannerCarouselComponent],
  imports: [CommonModule, RouterModule, IonicModule],
  exports: [WebNavComponent, WebFooterComponent, BannerCarouselComponent],
})
export class SharedModule {}
