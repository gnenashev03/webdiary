import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

import { TokenHelper } from '../utils/token.helper';

/*export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
  return false;
};*/
export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const token = TokenHelper.getAccessToken();

  if (!token) {
    // 🔹 Если токена нет → на логин
    router.navigate(['/login'], { 
      queryParams: { returnUrl: state.url } 
    });
    return false;
  }

  return true;
};