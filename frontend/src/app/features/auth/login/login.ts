import { Component } from '@angular/core';
import { Router, ActivatedRoute, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { LoginRequest } from '../../../core/models/user.model';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterModule],  
  templateUrl: './login.html',
  styleUrls: ['./login.css']
})
export class Login {
  username = '';
  password = '';
  errorMessage = '';
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    console.log('🔍 [Login] Component initialized');  // ← Отладка
  }

  onLogin(event: Event): void {
  event.preventDefault();
  this.errorMessage = '';
  
  if (!this.username.trim() || !this.password) {
    this.errorMessage = 'Введите логин и пароль';
    return;
  }

  this.isLoading = true;

  const loginRequest: LoginRequest = {
    username: this.username.trim(),
    password: this.password
  };

  this.authService.login(loginRequest).subscribe({
    next: (response) => {
      // ✅ Успех: токены уже сохранены в сервисе, редирект
      this.router.navigate(['/diary']);
    },
    error: (err) => {
      // ❌ Ошибка: СБРАСЫВАЕМ isLoading и показываем сообщение
      this.isLoading = false;  // ← ЭТО БЫЛО ПРОПУЩЕНО!
      
      if (err.status === 401 || err.status === 403) {
        this.errorMessage = 'Неверный логин или пароль';
      } else if (err.status === 0) {
        this.errorMessage = 'Сервер недоступен. Проверьте подключение';
      } else {
        this.errorMessage = 'Ошибка входа. Попробуйте позже';
      }
      
      console.error('Login error:', err);
    }
  });
}
}