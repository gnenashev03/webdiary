import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { TokenHelper } from '../utils/token.helper';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.isAuthenticated()) {
    router.navigate(['/login']);
    return false;
  }

  // Получаем ожидаемые роли из маршрута
  const expectedRoles = route.data['roles'] as Array<string>;

  if (!expectedRoles || expectedRoles.length === 0) {
    return true;
  }

  // 🔍 Здесь можно декодировать JWT и проверить роль
  // Для простоты: если роль ADMIN требуется — проверяем username
  const token = TokenHelper.getAccessToken();
  if (token) {
    const payload = JSON.parse(atob(token.split('.')[1]));
    // В реальном проекте: проверять payload.roles или payload.authorities
    // Пока заглушка: если username = "admin" → ADMIN
    if (expectedRoles.includes('ADMIN') && payload.sub !== 'admin') {
      router.navigate(['/unauthorized']);
      return false;
    }
  }

  return true;
};