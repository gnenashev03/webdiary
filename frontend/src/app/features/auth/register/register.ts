import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { RegisterRequest } from '../../../core/models/user.model';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './register.html',
  styleUrls: ['./register.css']
})
export class Register {
  username = '';
  email = '';
  password = '';
  confirmPassword = '';
  
  isLoading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  onRegister(): void {
    this.errorMessage = '';
    this.successMessage = '';

    // 🔹 Валидация
    if (!this.username.trim() || !this.email.trim() || !this.password) {
      this.errorMessage = 'Заполните все обязательные поля';
      return;
    }

    if (this.password !== this.confirmPassword) {
      this.errorMessage = 'Пароли не совпадают';
      return;
    }

    if (this.password.length < 6) {
      this.errorMessage = 'Пароль должен быть не менее 6 символов';
      return;
    }

    this.isLoading = true;

    const registerRequest: RegisterRequest = {
      username: this.username.trim(),
      email: this.email.trim(),
      password: this.password
    };

    this.authService.register(registerRequest).subscribe({
      next: (response) => {
        // ✅ Успешная регистрация
        this.successMessage = 'Регистрация успешна! Перенаправляем...';
        
        // 🔹 Сохраняем токены (уже сделано в authService.register через tap)
        // 🔹 Перенаправляем на /diary
        setTimeout(() => {
          this.router.navigate(['/diary']);
        }, 1000);
      },
      error: (err) => {
        // ❌ Ошибка регистрации
        this.isLoading = false;
        
        // 🔹 Красивое сообщение об ошибке
        if (err.status === 400) {
          this.errorMessage = err.error?.message || 'Неверные данные регистрации';
        } else if (err.status === 409) {
          this.errorMessage = 'Пользователь с таким именем или email уже существует';
        } else if (err.status === 0) {
          this.errorMessage = 'Сервер недоступен. Проверьте подключение';
        } else {
          this.errorMessage = 'Ошибка регистрации. Попробуйте позже';
        }
        
        console.error('Registration error:', err);
      }
    });
  }
}