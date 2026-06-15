import { Component } from '@angular/core';

import { FormBuilder, Validators } from '@angular/forms';

import { Router } from '@angular/router';

import { AuthService } from '../../core/services/auth.service';

import { BRAND_LOGO } from '../../core/config/brand.config';

import { getFormFieldError, resolveApiError } from '../../core/utils/api-error.util';

import { environment } from '../../../environments/environment';



const PASSWORD_PATTERN = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/;



@Component({

  selector: 'app-register',

  templateUrl: './register.page.html',

  styleUrls: ['../auth-shared.scss', './register.page.scss'],

  standalone: false,

})

export class RegisterPage {

  readonly appName = environment.appName;

  readonly brandLogo = BRAND_LOGO;

  errorMessage = '';

  loading = false;



  form = this.formBuilder.group({

    fullName: ['', [Validators.required, Validators.minLength(2)]],

    email: ['', [Validators.required, Validators.email]],

    phone: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{8,15}$/)]],

    password: ['', [Validators.required, Validators.minLength(8), Validators.pattern(PASSWORD_PATTERN)]],

  });



  constructor(

    private readonly formBuilder: FormBuilder,

    private readonly authService: AuthService,

    private readonly router: Router,

  ) {}



  submit(): void {

    if (this.form.invalid) {

      this.form.markAllAsTouched();

      this.errorMessage = 'Revisa los campos marcados antes de continuar.';

      return;

    }



    this.loading = true;

    this.errorMessage = '';



    const { fullName, email, phone, password } = this.form.getRawValue();



    this.authService.register({

      fullName: fullName!,

      email: email!,

      phone: phone!,

      password: password!,

    }).subscribe({

      next: () => {

        this.loading = false;

        this.router.navigate(['/home']);

      },

      error: (error) => {

        this.loading = false;

        this.errorMessage = resolveApiError(error, 'No fue posible completar el registro.');

      },

    });

  }



  fieldError(controlName: 'fullName' | 'email' | 'phone' | 'password'): string {

    const control = this.form.get(controlName);

    if (!control) {

      return '';

    }



    const messages: Record<string, Record<string, string>> = {

      fullName: {

        required: 'El nombre completo es obligatorio.',

        minlength: 'El nombre debe tener al menos 2 caracteres.',

      },

      email: {

        required: 'El correo electrónico es obligatorio.',

        email: 'Ingresa un correo electrónico válido.',

      },

      phone: {

        required: 'El teléfono es obligatorio.',

        pattern: 'Usa un teléfono válido (8 a 15 dígitos, puede incluir +).',

      },

      password: {

        required: 'La contraseña es obligatoria.',

        minlength: 'La contraseña debe tener al menos 8 caracteres.',

        pattern: 'La contraseña debe incluir mayúsculas, minúsculas y números.',

      },

    };



    return getFormFieldError(control, messages[controlName]);

  }

}

