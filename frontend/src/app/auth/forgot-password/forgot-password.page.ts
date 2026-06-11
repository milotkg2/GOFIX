import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-forgot-password',
  templateUrl: './forgot-password.page.html',
  styleUrls: ['../auth-shared.scss', './forgot-password.page.scss'],
  standalone: false,
})
export class ForgotPasswordPage {
  errorMessage = '';
  successMessage = '';
  loading = false;

  form = this.formBuilder.group({
    email: ['', [Validators.required, Validators.email]],
  });

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly authService: AuthService,
  ) {}

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.authService.forgotPassword(this.form.value.email!).subscribe({
      next: (response) => {
        this.loading = false;
        this.successMessage = response.message;
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'No fue posible procesar la solicitud.';
      },
    });
  }
}
