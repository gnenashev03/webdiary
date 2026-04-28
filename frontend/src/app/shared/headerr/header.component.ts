import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { TokenHelper } from '../../core/utils/token.helper';
import { User } from '../../core/models/user.model';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {
  currentUser: User | null = null;
  isAuthenticated = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.checkAuth();
  }

  checkAuth(): void {
    const token = TokenHelper.getAccessToken();
    
    if (!token) {
      this.isAuthenticated = false;
      this.currentUser = null;
      return;
    }

    this.isAuthenticated = true;
    this.loadCurrentUser();
  }

  loadCurrentUser(): void {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        this.currentUser = user;
        this.isAuthenticated = true;
      },
      error: (err) => {
        console.error('Error loading user:', err);
        // Токен есть, но невалиден → очищаем
        if (err.status === 401 || err.status === 403) {
          TokenHelper.clearTokens();
          this.isAuthenticated = false;
          this.currentUser = null;
          this.router.navigate(['/login']);
        }
      }
    });
  }

  onLogout(): void {
    this.authService.logout();
    this.isAuthenticated = false;
    this.currentUser = null;
    this.router.navigate(['/login']);
  }
}
