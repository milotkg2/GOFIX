import { Component } from '@angular/core';
import { PlatformService } from '../../core/services/platform.service';
import { BRAND_LOGO } from '../../core/config/brand.config';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-web-footer',
  templateUrl: './web-footer.component.html',
  styleUrls: ['./web-footer.component.scss'],
  standalone: false,
})
export class WebFooterComponent {
  readonly appName = environment.appName;
  readonly slogan = environment.slogan;
  readonly brandLogo = BRAND_LOGO;
  readonly year = new Date().getFullYear();

  constructor(readonly platform: PlatformService) {}
}
