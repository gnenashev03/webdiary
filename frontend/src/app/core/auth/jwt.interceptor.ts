import { HttpInterceptorFn } from '@angular/common/http';
import { TokenHelper } from '../utils/token.helper';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const token = TokenHelper.getAccessToken();
  const publicUrls = [
    '/api/auth/login',
    '/api/auth/register'
  ];

  const isPublicUrl = publicUrls.some(url => req.url.includes(url));

  if (!isPublicUrl && token) {
    const cloned = req.clone({
      headers: req.headers.set('Authorization', `Bearer ${token}`)
    });
    return next(cloned);
  }

  return next(req);
};