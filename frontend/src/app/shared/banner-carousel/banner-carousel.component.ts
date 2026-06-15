import { Component, OnDestroy, OnInit } from '@angular/core';
import { BANNER_INTERVAL_MS, BANNER_SLIDES } from '../../core/config/banner-slides.config';

@Component({
  selector: 'app-banner-carousel',
  templateUrl: './banner-carousel.component.html',
  styleUrls: ['./banner-carousel.component.scss'],
  standalone: false,
})
export class BannerCarouselComponent implements OnInit, OnDestroy {
  readonly slides = BANNER_SLIDES;
  activeIndex = 0;
  private intervalId?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    this.intervalId = setInterval(() => this.next(), BANNER_INTERVAL_MS);
  }

  ngOnDestroy(): void {
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  }

  private next(): void {
    this.activeIndex = (this.activeIndex + 1) % this.slides.length;
  }
}
