import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable, of, tap } from 'rxjs';
import { User, LoginRequest, RegisterRequest, AuthResponse } from '../models/user.model';
import { TokenHelper } from '../utils/token.helper';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = '/api/auth';

  constructor(private http: HttpClient) {}

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, request).pipe(
      tap(response => {
        TokenHelper.setAccessToken(response.accessToken);
        TokenHelper.setRefreshToken(response.refreshToken);
      })
    );
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, request).pipe(
      tap(response => {
        TokenHelper.setAccessToken(response.accessToken);
        TokenHelper.setRefreshToken(response.refreshToken);
      })
    );
  }

  private currentUserCache: User | null = null;

    getCurrentUser(): Observable<User> {
      if (this.currentUserCache) {
        return of(this.currentUserCache);
      }
      return this.http.get<User>(`${this.apiUrl}/me`).pipe(
        tap(user => this.currentUserCache = user)
      );
    }

  getCurrentUserId(): Observable<number | null> {
    return this.getCurrentUser().pipe(
      map(user => user?.id ?? null)
    );
  }

  logout(): void {
    TokenHelper.logout();
    this.currentUserCache = null; 
  }

  

  isAuthenticated(): boolean {
    return TokenHelper.isAuthenticated();
  }

  getAccessToken(): string | null {
    return TokenHelper.getAccessToken();
  }

 

  getCurrentUsername(): string | null {
    return TokenHelper.getUsernameFromToken();
  }
  

    
}