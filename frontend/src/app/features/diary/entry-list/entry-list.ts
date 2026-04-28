import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { EntryService } from '../../../core/services/entry.service';
import { MediaService } from '../../../core/services/media.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Entry } from '../../../core/models/entry.model';
import { Media } from '../../../core/models/media.model';

@Component({
  selector: 'app-entry-list',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './entry-list.html',
  styleUrls: ['./entry-list.css']
})
export class EntryList implements OnInit {
  entries: Entry[] = [];
  entryMedia: Map<number, Media[]> = new Map();
  isLoading = true;
  errorMessage = '';
  currentUserId: number | null = null;

  constructor(
    private entryService: EntryService,
    private mediaService: MediaService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.getCurrentUserId().subscribe({
      next: (id) => {
        if (id) {
          this.currentUserId = id;
          this.loadEntries();
        } else {
          this.errorMessage = 'Не удалось получить ID пользователя';
          this.isLoading = false;
        }
      },
      error: (err) => {
        this.errorMessage = 'Ошибка авторизации';
        this.isLoading = false;
      }
    });
  }

  loadEntries(): void {
    if (!this.currentUserId) return;
    
    this.isLoading = true;
    this.entryService.getEntriesByUserId(this.currentUserId).subscribe({
      next: (data) => {
        this.entries = data;
        this.entries.forEach(entry => {
          this.loadEntryMedia(entry.id);
        });
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = 'Не удалось загрузить записы';
        this.isLoading = false;
      }
    });
  }

  loadEntryMedia(entryId: number): void {
    this.mediaService.getMediaByEntryId(entryId).subscribe({
      next: (media) => {
        this.entryMedia.set(entryId, media);
      },
      error: (err) => {
        console.error(`Error loading media for entry ${entryId}:`, err);
      }
    });
  }

  getEntryMedia(entryId: number): Media[] {
    return this.entryMedia.get(entryId) || [];
  }

 getMediaUrl(filePath: string): string {
  console.log('🔍 Raw filePath:', filePath);
  
  // 🔑 ШАГ 1: Сначала конвертируем \ в / (Windows → Unix)
  let cleanPath = filePath.replace(/\\/g, '/');
  console.log('  1. После \\ → /:', cleanPath);
  
  // 🔑 ШАГ 2: Убираем ./ или ../ с начала (теперь, когда все /)
  cleanPath = cleanPath.replace(/^\.\//, '').replace(/^\.\.\//, '');
  console.log('  2. После удаления ./ :', cleanPath);
  
  // 🔑 ШАГ 3: Убираем ведущий слэш, если есть
  cleanPath = cleanPath.replace(/^\//, '');
  console.log('  3. После удаления ведущего /:', cleanPath);
  
  // 🔑 ШАГ 4: Добавляем uploads/ ТОЛЬКО если его нет
  if (!cleanPath.startsWith('uploads/')) {
    cleanPath = 'uploads/' + cleanPath;
  }
  console.log('  4. После проверки uploads/:', cleanPath);
  
  const result = '/' + cleanPath;
  console.log('✅ Final URL:', result);
  return result;
}
  openImage(filePath: string): void {
    const url = this.getMediaUrl(filePath);
    window.open(url, '_blank');
  }

  onViewEntry(entry: Entry): void {
    this.router.navigate([`/entries/${entry.id}/edit`]);
  }

  onDeleteEntry(entryId: number): void {
    if (confirm('Удалить эту запись?')) {
      this.entryService.deleteEntry(entryId).subscribe({
        next: () => {
          this.entries = this.entries.filter(e => e.id !== entryId);
          this.entryMedia.delete(entryId);
        },
        error: (err) => {
          this.errorMessage = 'Не удалось удалить запись';
        }
      });
    }
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('ru-RU', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
}