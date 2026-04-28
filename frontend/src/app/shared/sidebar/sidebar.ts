import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './sidebar.html',
  styleUrls: ['./sidebar.css']
})
export class Sidebar {
  menuItems = [
    { path: '/diary', icon: 'bi-journal-text', label: 'Мои записи' },
    { path: '/entries/new', icon: 'bi-plus-circle', label: 'Новая запись' },
    { path: '/mood-history', icon: 'bi-activity', label: 'Календарь' },
    { path: '/profile', icon: 'bi-person', label: 'Профиль' }
  ];
}
