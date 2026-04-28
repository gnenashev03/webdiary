import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { AuthLayout } from './layouts/auth-layout/auth-layout';
import { MainLayout } from './layouts/main-layout/main-layout';

export const routes: Routes = [
  {
    path: '',
    component: AuthLayout,
    children: [
      { path: '', redirectTo: 'login', pathMatch: 'full' },
      { path: 'login', loadComponent: () => import('./features/auth/login/login').then((m) => m.Login) },
      { path: 'register', loadComponent: () => import('./features/auth/register/register').then((m) => m.Register) }
    ]
  },
  {
    path: '',
    component: MainLayout,
    canActivate: [authGuard],
    children: [
      { path: 'diary', loadComponent: () => import('./features/diary/entry-list/entry-list').then((m) => m.EntryList) },
      { path: 'entries/new', loadComponent: () => import('./features/diary/entry-form/entry-form').then((m) => m.EntryForm) },
      { path: 'entries/:id/edit', loadComponent: () => import('./features/diary/entry-form/entry-form').then((m) => m.EntryForm) },
      { path: 'profile', loadComponent: () => import('./features/profile/profile').then((m) => m.Profile) },
      { path: 'mood-history', loadComponent: () => import('./features/mood-history/mood-history').then((m) => m.MoodHistoryComponent) },
      { path: 'tests', loadComponent: () => import('./features/tests/tests').then((m) => m.TestsPage) }
    ]
  },
  { path: '**', redirectTo: '' }
];
