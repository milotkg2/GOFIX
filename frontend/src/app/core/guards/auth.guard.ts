import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { PlatformService } from '../services/platform.service';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated) {
    return true;
  }

  return router.createUrlTree(['/auth/login']);
};

export const guestGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.isAuthenticated) {
    return true;
  }

  return router.createUrlTree(['/home']);
};

export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const platform = inject(PlatformService);

  if (platform.isNativeApp()) {
    return router.createUrlTree(['/home'], { queryParams: { notice: 'admin-web-only' } });
  }

  if (authService.isAuthenticated && authService.isAdmin) {
    return true;
  }

  return router.createUrlTree(['/home']);
};

export const clientOnlyGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const platform = inject(PlatformService);

  if (!authService.isAuthenticated) {
    return router.createUrlTree(['/auth/login']);
  }

  if (platform.isNativeApp() && authService.isAdmin) {
    authService.clearSession();
    return router.createUrlTree(['/auth/login'], { queryParams: { notice: 'admin-web-only' } });
  }

  if (authService.isAdmin && platform.isWeb()) {
    return router.createUrlTree(['/home']);
  }

  return true;
};
