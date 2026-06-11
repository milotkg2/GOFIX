import { Component, OnInit } from '@angular/core';
import { ApiService } from '../core/services/api.service';
import { AuthService } from '../core/services/auth.service';
import { User } from '../core/models/user.model';
import { environment } from '../../environments/environment';

interface HealthResponse {
  status: string;
  service: string;
  message: string;
}

@Component({
  selector: 'app-home',
  templateUrl: 'home.page.html',
  styleUrls: ['home.page.scss'],
  standalone: false,
})
export class HomePage implements OnInit {
  readonly appName = environment.appName;
  readonly slogan = environment.slogan;

  loading = false;
  apiStatus = '';
  apiError = '';
  currentUser: User | null = null;

  constructor(
    private readonly apiService: ApiService,
    private readonly authService: AuthService,
  ) {}

  get isAuthenticated(): boolean {
    return this.authService.isAuthenticated;
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin;
  }

  ngOnInit(): void {
    this.currentUser = this.authService.currentUser;
    this.checkHealth();
  }

  logout(): void {
    this.authService.logout();
    this.currentUser = null;
  }

  checkHealth(): void {
    this.loading = true;
    this.apiStatus = '';
    this.apiError = '';

    this.apiService.get<HealthResponse>('/health').subscribe({
      next: (response) => {
        this.apiStatus = `${response.service}: ${response.message}`;
        this.loading = false;
      },
      error: () => {
        this.apiError = 'No se pudo conectar con el backend. Verifica que esté en ejecución.';
        this.loading = false;
      },
    });
  }
}
