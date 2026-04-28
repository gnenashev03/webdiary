import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

interface TestRow {
  layer: 'Backend' | 'Frontend';
  suite: string;
  file: string;
  check: string;
  status: string;
}

@Component({
  selector: 'app-tests-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './tests.html',
  styleUrls: ['./tests.css']
})
export class TestsPage {
  readonly backendTests: TestRow[] = [
    {
      layer: 'Backend',
      suite: 'WebApplicationTests',
      file: 'backend/src/test/java/ru/ssau/web/WebApplicationTests.java',
      check: '@SpringBootApplication присутствует на WebApplication',
      status: 'Реализован'
    },
    {
      layer: 'Backend',
      suite: 'WebApplicationTests',
      file: 'backend/src/test/java/ru/ssau/web/WebApplicationTests.java',
      check: 'main(String[] args) существует и публичен',
      status: 'Реализован'
    },
    {
      layer: 'Backend',
      suite: 'WebApplicationTests',
      file: 'backend/src/test/java/ru/ssau/web/WebApplicationTests.java',
      check: 'Основные контроллеры помечены как @RestController',
      status: 'Реализован'
    },
    {
      layer: 'Backend',
      suite: 'WebApplicationTests',
      file: 'backend/src/test/java/ru/ssau/web/WebApplicationTests.java',
      check: 'Ключевые сервисы и security config присутствуют',
      status: 'Реализован'
    }
  ];

  readonly frontendTests: TestRow[] = [
    { layer: 'Frontend', suite: 'App', file: 'frontend/src/app/app.spec.ts', check: 'Корневое приложение создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'Login', file: 'frontend/src/app/features/auth/login/login.spec.ts', check: 'Компонент логина создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'Register', file: 'frontend/src/app/features/auth/register/register.spec.ts', check: 'Компонент регистрации создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'EntryDetail', file: 'frontend/src/app/features/diary/entry-detail/entry-detail.spec.ts', check: 'Компонент деталей записи создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'EntryForm', file: 'frontend/src/app/features/diary/entry-form/entry-form.spec.ts', check: 'Форма записи создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'EntryList', file: 'frontend/src/app/features/diary/entry-list/entry-list.spec.ts', check: 'Список записей создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'MoodHistory', file: 'frontend/src/app/features/mood-history/mood-history.spec.ts', check: 'Календарь записей создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'Profile', file: 'frontend/src/app/features/profile/profile.spec.ts', check: 'Профиль создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'AuthLayout', file: 'frontend/src/app/layouts/auth-layout/auth-layout.spec.ts', check: 'Auth layout создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'MainLayout', file: 'frontend/src/app/layouts/main-layout/main-layout.spec.ts', check: 'Main layout создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'Header', file: 'frontend/src/app/shared/headerr/header.component.spec.ts', check: 'Header создаётся', status: 'Smoke' },
    { layer: 'Frontend', suite: 'Sidebar', file: 'frontend/src/app/shared/sidebar/sidebar.spec.ts', check: 'Sidebar создаётся', status: 'Smoke' }
  ];
}
