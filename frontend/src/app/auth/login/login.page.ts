import { Component, OnInit } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { PlatformService } from '../../core/services/platform.service';
import { BRAND_LOGO } from '../../core/config/brand.config';
import { ApiErrorResponse } from '../../core/models/api.model';
import { resolveApiError } from '../../core/utils/api-error.util';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-login',
  templateUrl: './login.page.html',
  styleUrls: ['../auth-shared.scss', './login.page.scss'],
  standalone: false,
})
export class LoginPage implements OnInit {
  readonly appName = environment.appName;
  readonly brandLogo = BRAND_LOGO;
  errorMessage = '';
  infoMessage = '';
  loading = false;

  form = this.formBuilder.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
    private readonly platform: PlatformService
  ) {}

  ngOnInit(): void {
    const notice = this.route.snapshot.queryParamMap.get('notice');
    if (notice === 'admin-web-only') {
      this.infoMessage = 'La app móvil es solo para clientes. Los administradores deben usar la versión web.';
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage = 'Ingresa tu correo y contraseña.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.infoMessage = '';

    const { email, password } = this.form.getRawValue();

    this.authService.login({ email: email!, password: password! }).subscribe({
      next: (response) => {
        this.loading = false;

        if (this.platform.isNativeApp() && response.user.role === 'ADMIN') {
          this.authService.clearSession();
          this.errorMessage = 'Los administradores deben iniciar sesión en la versión web (navegador).';
          return;
        }

        this.router.navigate([response.user.role === 'ADMIN' ? '/admin/reservations' : '/home']);
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = this.resolveError(error);
      },
    });
  }

  private resolveError(error: { error?: ApiErrorResponse }): string {
    return resolveApiError(error, 'No fue posible iniciar sesión.');
  }
}
