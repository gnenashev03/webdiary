import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MoodHistory, MoodHistoryCreate } from '../models/mood-history.model';

@Injectable({
  providedIn: 'root'
})
export class MoodHistoryService {
  private readonly apiUrl = '/api/mood-history';

  constructor(private http: HttpClient) {}

  getHistoryByUserId(userId: number): Observable<MoodHistory[]> {
    return this.http.get<MoodHistory[]>(`${this.apiUrl}/user/${userId}`);
  }

  trackMood(history: MoodHistoryCreate): Observable<MoodHistory> {
    return this.http.post<MoodHistory>(`${this.apiUrl}/track`, history);
  }

  deleteHistory(historyId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${historyId}`);
  }

  // Дополнительный метод для получения статистики (если нужно)
  getMoodStats(userId: number, days: number = 30): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/stats/${userId}?days=${days}`);
  }
}