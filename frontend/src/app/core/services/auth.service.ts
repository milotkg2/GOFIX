import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthResponse, User } from '../models/user.model';
import { ApiService } from './api.service';
import { MessageResponse } from '../models/api.model';

export interface RegisterPayload {
  fullName: string;
  email: string;
  password: string;
  phone: string;
}

export interface LoginPayload {
  email: string;
  password: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly tokenKey = 'gofix_token';
  private readonly userKey = 'gofix_user';

  constructor(
    private readonly apiService: ApiService,
    private readonly router: Router,
  ) {}

  get token(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  get isAuthenticated(): boolean {
    return !!this.token;
  }

  get currentUser(): User | null {
    return this.getStoredUser();
  }

  get isAdmin(): boolean {
    return this.currentUser?.role === 'ADMIN';
  }

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.apiService.post<AuthResponse>('/auth/register', payload).pipe(
      tap((response) => this.setSession(response.token, response.user)),
    );
  }

  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.apiService.post<AuthResponse>('/auth/login', payload).pipe(
      tap((response) => this.setSession(response.token, response.user)),
    );
  }

  forgotPassword(email: string): Observable<MessageResponse> {
    return this.apiService.post<MessageResponse>('/auth/forgot-password', { email });
  }

  resetPassword(token: string, newPassword: string): Observable<MessageResponse> {
    return this.apiService.post<MessageResponse>('/auth/reset-password', { token, newPassword });
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.userKey);
    this.router.navigate(['/auth/login']);
  }

  private setSession(token: string, user: User): void {
    localStorage.setItem(this.tokenKey, token);
    localStorage.setItem(this.userKey, JSON.stringify(user));
  }

  private getStoredUser(): User | null {
    const raw = localStorage.getItem(this.userKey);
    if (!raw) {
      return null;
    }

    try {
      return JSON.parse(raw) as User;
    } catch {
      return null;
    }
  }
}
