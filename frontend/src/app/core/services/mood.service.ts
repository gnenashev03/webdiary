import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Mood } from '../models/mood.model';

@Injectable({
  providedIn: 'root'
})
export class MoodService {
  private readonly apiUrl = '/api/moods';

  constructor(private http: HttpClient) {}

  getAllMoods(): Observable<Mood[]> {
    return this.http.get<Mood[]>(this.apiUrl);
  }

  getMoodById(id: number): Observable<Mood> {
    return this.http.get<Mood>(`${this.apiUrl}/${id}`);
  }

  // ADMIN ONLY
  createMood(mood: Partial<Mood>): Observable<Mood> {
    return this.http.post<Mood>(this.apiUrl, mood);
  }

  updateMood(id: number, mood: Partial<Mood>): Observable<Mood> {
    return this.http.put<Mood>(`${this.apiUrl}/${id}`, mood);
  }

  deleteMood(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}