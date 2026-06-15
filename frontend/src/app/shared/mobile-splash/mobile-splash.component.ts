import { Component, OnDestroy, OnInit } from '@angular/core';
import { Capacitor } from '@capacitor/core';
import { APP_LOGO } from '../../core/config/brand.config';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-mobile-splash',
  templateUrl: './mobile-splash.component.html',
  styleUrls: ['./mobile-splash.component.scss'],
  standalone: false,
})
export class MobileSplashComponent implements OnInit, OnDestroy {
  readonly appLogo = APP_LOGO;
  readonly slogan = environment.slogan;

  visible = Capacitor.isNativePlatform();
  progress = 0;
  progressPercent = 0;

  private timerId?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    if (this.visible) {
      this.startProgress();
    }
  }

  ngOnDestroy(): void {
    this.clearTimer();
  }

  private startProgress(): void {
    const durationMs = 4000;
    const steps = 100;
    const stepMs = durationMs / steps;
    let step = 0;

    this.timerId = setInterval(() => {
      step += 1;
      this.progress = step / steps;
      this.progressPercent = step;

      if (step >= steps) {
        this.clearTimer();
        setTimeout(() => {
          this.visible = false;
        }, 200);
      }
    }, stepMs);
  }

  private clearTimer(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = undefined;
    }
  }
}
