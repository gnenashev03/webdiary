import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { EntryService } from '../../core/services/entry.service';
import { Entry } from '../../core/models/entry.model';

interface CalendarDay {
  date: Date;
  dateKey: string;
  dayNumber: number;
  isCurrentMonth: boolean;
  isToday: boolean;
  isSelected: boolean;
  entriesCount: number;
  moodEmoji: string | null;
}

@Component({
  selector: 'app-mood-history',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './mood-history.html',
  styleUrls: ['./mood-history.css']
})
export class MoodHistoryComponent implements OnInit {
  entries: Entry[] = [];
  selectedEntries: Entry[] = [];
  calendarDays: CalendarDay[] = [];
  selectedDate = this.startOfDay(new Date());
  displayedMonth = new Date(this.selectedDate.getFullYear(), this.selectedDate.getMonth(), 1);
  isLoading = true;
  errorMessage = '';
  currentUserId: number | null = null;
  readonly weekDays = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'];

  constructor(
    private authService: AuthService,
    private entryService: EntryService,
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
      error: () => {
        this.errorMessage = 'Ошибка авторизации';
        this.isLoading = false;
      }
    });
  }

  loadEntries(): void {
    if (!this.currentUserId) {
      return;
    }

    this.isLoading = true;
    this.entryService.getEntriesByUserId(this.currentUserId).subscribe({
      next: (entries) => {
        this.entries = [...entries].sort(
          (left, right) => new Date(right.createdAt).getTime() - new Date(left.createdAt).getTime()
        );
        this.syncSelectedEntries();
        this.buildCalendar();
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'Не удалось загрузить записи';
        this.isLoading = false;
      }
    });
  }

  goToPreviousMonth(): void {
    this.displayedMonth = new Date(
      this.displayedMonth.getFullYear(),
      this.displayedMonth.getMonth() - 1,
      1
    );
    this.buildCalendar();
  }

  goToNextMonth(): void {
    this.displayedMonth = new Date(
      this.displayedMonth.getFullYear(),
      this.displayedMonth.getMonth() + 1,
      1
    );
    this.buildCalendar();
  }

  goToToday(): void {
    this.selectedDate = this.startOfDay(new Date());
    this.displayedMonth = new Date(
      this.selectedDate.getFullYear(),
      this.selectedDate.getMonth(),
      1
    );
    this.syncSelectedEntries();
    this.buildCalendar();
  }

  selectDay(day: CalendarDay): void {
    this.selectedDate = this.startOfDay(day.date);
    if (!day.isCurrentMonth) {
      this.displayedMonth = new Date(day.date.getFullYear(), day.date.getMonth(), 1);
    }
    this.syncSelectedEntries();
    this.buildCalendar();
  }

  openEntry(entry: Entry): void {
    this.router.navigate([`/entries/${entry.id}/edit`]);
  }

  formatSelectedDate(): string {
    return this.selectedDate.toLocaleDateString('ru-RU', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  }

  formatMonthLabel(): string {
    return this.displayedMonth.toLocaleDateString('ru-RU', {
      month: 'long',
      year: 'numeric'
    });
  }

  formatEntryTime(dateString: string): string {
    return new Date(dateString).toLocaleTimeString('ru-RU', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  getEntriesLabel(count: number): string {
    const lastTwoDigits = count % 100;
    const lastDigit = count % 10;

    if (lastTwoDigits >= 11 && lastTwoDigits <= 14) {
      return `${count} записей`;
    }

    if (lastDigit === 1) {
      return `${count} запись`;
    }

    if (lastDigit >= 2 && lastDigit <= 4) {
      return `${count} записи`;
    }

    return `${count} записей`;
  }

  private buildCalendar(): void {
    const firstDayOfMonth = new Date(
      this.displayedMonth.getFullYear(),
      this.displayedMonth.getMonth(),
      1
    );
    const startOffset = (firstDayOfMonth.getDay() + 6) % 7;
    const gridStartDate = new Date(firstDayOfMonth);
    gridStartDate.setDate(firstDayOfMonth.getDate() - startOffset);

    const days: CalendarDay[] = [];
    for (let index = 0; index < 42; index++) {
      const currentDate = new Date(gridStartDate);
      currentDate.setDate(gridStartDate.getDate() + index);
      const dateKey = this.toDateKey(currentDate);
      const entries = this.getEntriesForDate(currentDate);

      days.push({
        date: currentDate,
        dateKey,
        dayNumber: currentDate.getDate(),
        isCurrentMonth:
          currentDate.getMonth() === this.displayedMonth.getMonth() &&
          currentDate.getFullYear() === this.displayedMonth.getFullYear(),
        isToday: this.toDateKey(currentDate) === this.toDateKey(new Date()),
        isSelected: dateKey === this.toDateKey(this.selectedDate),
        entriesCount: entries.length,
        moodEmoji: entries[0]?.moodEmoji ?? null
      });
    }

    const hasTrailingWeekOnly =
      days.length === 42 &&
      days.slice(35).every((day) => !day.isCurrentMonth && day.entriesCount === 0);

    this.calendarDays = hasTrailingWeekOnly ? days.slice(0, 35) : days;
  }

  private syncSelectedEntries(): void {
    this.selectedEntries = this.getEntriesForDate(this.selectedDate);
  }

  private getEntriesForDate(date: Date): Entry[] {
    const key = this.toDateKey(date);
    return this.entries.filter((entry) => this.toDateKey(new Date(entry.createdAt)) === key);
  }

  private toDateKey(date: Date): string {
    return this.startOfDay(date).toISOString().slice(0, 10);
  }

  private startOfDay(date: Date): Date {
    return new Date(date.getFullYear(), date.getMonth(), date.getDate());
  }
}
