import { Component, HostListener, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { EntryService } from '../../../core/services/entry.service';
import { MoodService } from '../../../core/services/mood.service';
import { MediaService } from '../../../core/services/media.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Entry, EntryCreate } from '../../../core/models/entry.model';
import { Mood } from '../../../core/models/mood.model';
import { Media } from '../../../core/models/media.model';

@Component({
  selector: 'app-entry-form',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './entry-form.html',
  styleUrls: ['./entry-form.css']
})
export class EntryForm implements OnInit {
  entryId: number | null = null;
  isEditMode = false;
  
  title = '';
  content = '';
  selectedMood: string | null = null;
  
  moods: Mood[] = [];
  isLoading = false;
  errorMessage = '';
  uploadProgress = 0;
  isUploading = false;
  
  selectedFiles: File[] = [];
  uploadedMedia: Media[] = [];
  currentUserId: number | null = null;
  moodDropdownOpen = false;

  constructor(
    private entryService: EntryService,
    private moodService: MoodService,
    private mediaService: MediaService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.getCurrentUserId().subscribe({
      next: (id) => {
        if (id) {
          this.currentUserId = id;
          this.loadMoods();
          
          const idParam = this.route.snapshot.paramMap.get('id');
          if (idParam) {
            this.entryId = +idParam;
            this.isEditMode = true;
            this.loadEntry();
            this.loadMedia();
          }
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

  loadMoods(): void {
    this.moodService.getAllMoods().subscribe({
      next: (moods) => this.moods = moods,
      error: (err) => console.error('Error loading moods:', err)
    });
  }
loadEntry(): void {
  if (!this.entryId) {
    console.error('❌ entryId is null!');
    return;
  }
  
  console.log('🔍 Loading entry with ID:', this.entryId);
  
  this.entryService.getEntryById(this.entryId).subscribe({
    next: (entry: Entry) => {
      console.log('✅ Entry loaded:', entry);
      this.title = entry.title;
      this.content = entry.content;
      this.selectedMood = entry.moodName;
      this.isLoading = false;
    },
    error: (err) => {
      console.error('❌ Error loading entry:', err);
      console.error('Status:', err?.status);
      console.error('Status Text:', err?.statusText);
      console.error('Error message:', err?.message);
      console.error('Error body:', err?.error);
      
      this.isLoading = false;
      
      if (err?.status === 403 || err?.status === 401) {
        this.errorMessage = 'Нет доступа к этой записи. Проверьте авторизацию.';
      } else if (err?.status === 404) {
        this.errorMessage = 'Запись не найдена';
      } else if (err?.status === 0) {
        this.errorMessage = 'Сервер недоступен. Проверьте подключение';
      } else {
        this.errorMessage = 'Не удалось загрузить запись';
      }
    }
  });
}

  loadMedia(): void {
    if (!this.entryId) return;
    
    this.mediaService.getMediaByEntryId(this.entryId).subscribe({
      next: (media) => this.uploadedMedia = media,
      error: (err) => {
        // 🔹 Тихо игнорируем ошибки загрузки медиа, чтобы не ломать UI
        console.warn('Could not load media for entry:', this.entryId, err);
      }
    });
  }

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files) {
      const files = Array.from(input.files);
      
      const validFiles = files.filter(file => {
        if (!file.type.startsWith('image/')) {
          this.errorMessage = 'Только изображения поддерживаются';
          return false;
        }
        if (file.size > 10 * 1024 * 1024) {
          this.errorMessage = 'Файл слишком большой (макс. 10 МБ)';
          return false;
        }
        return true;
      });
      
      this.selectedFiles = [...this.selectedFiles, ...validFiles];
      input.value = '';
    }
  }

  removeSelectedFile(index: number): void {
    this.selectedFiles.splice(index, 1);
  }

  removeUploadedMedia(mediaId: number): void {
    if (confirm('Удалить это фото?')) {
      this.mediaService.deleteMedia(mediaId).subscribe({
        next: () => {
          this.uploadedMedia = this.uploadedMedia.filter(m => m.id !== mediaId);
        },
        error: (err) => {
          this.errorMessage = 'Ошибка удаления';
          console.error('Error deleting media:', err);
        }
      });
    }
  }

  onSave(): void {
    if (!this.title.trim() || !this.content.trim()) {
      this.errorMessage = 'Заполните заголовок и содержание';
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    const entryData: EntryCreate = {
      title: this.title.trim(),
      content: this.content.trim(),
      moodName: this.selectedMood
    };

    const entryRequest = this.isEditMode && this.entryId
      ? this.entryService.updateEntry(this.entryId, entryData)
      : this.entryService.createEntry(this.currentUserId!, entryData);

    entryRequest.subscribe({
      next: (entry) => {
        if (this.selectedFiles.length > 0) {
          this.uploadFiles(entry.id);
        } else {
          this.router.navigate(['/diary']);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Ошибка сохранения записи';
      }
    });
  }

  uploadFiles(entryId: number): void {
    if (this.selectedFiles.length === 0) {
      this.router.navigate(['/diary']);
      return;
    }

    this.isUploading = true;
    this.uploadProgress = 0;
    let uploadedCount = 0;
    
    const uploadNext = () => {
      if (uploadedCount >= this.selectedFiles.length) {
        this.isUploading = false;
        this.router.navigate(['/diary']);
        return;
      }

      const file = this.selectedFiles[uploadedCount];
      
      this.mediaService.uploadMediaWithProgress(entryId, file).subscribe({
        next: (event) => {
          if (event.type === 1) {
            const progress = Math.round((100 * event.loaded) / (event.total || 100));
            this.uploadProgress = Math.round(((uploadedCount + progress / 100) / this.selectedFiles.length) * 100);
          } else if (event.type === 4) {
            uploadedCount++;
            if (event.body) {
              this.uploadedMedia.push(event.body);
            }
            uploadNext();
          }
        },
        error: (err) => {
          this.isUploading = false;
          this.errorMessage = `Ошибка загрузки файла: ${file.name}`;
          console.error('Error uploading file:', err);
          uploadedCount++;
          uploadNext();
        }
      });
    };
    
    uploadNext();
  }

  onCancel(): void {
    this.router.navigate(['/diary']);
  }

  getFilePreview(file: File): string {
    return URL.createObjectURL(file);
  }

  getMoodEmoji(moodName: string | null): string {
    if (!moodName) return '';
    const mood = this.moods.find(m => m.name === moodName);
    return mood?.emoji || '';
  }

  selectMood(moodName: string | null): void {
    this.selectedMood = moodName;
  }

  toggleMoodDropdown(): void {
    this.moodDropdownOpen = !this.moodDropdownOpen;
  }

  @HostListener('document:click', ['$event'])
  onClickOutside(event: Event): void {
    const target = event.target as HTMLElement;
    if (!target.closest('.mood-dropdown')) {
      this.moodDropdownOpen = false;
    }
  }

  getMediaUrl(filePath: string): string {
    let cleanPath = filePath.replace(/^\.?\//, '').replace(/\\/g, '/');
    return '/' + cleanPath;
  }
}