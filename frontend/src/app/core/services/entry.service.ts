import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Entry, EntryCreate } from '../models/entry.model';

@Injectable({
  providedIn: 'root'
})
export class EntryService {
  private readonly apiUrl = '/api/entries';

  constructor(private http: HttpClient) {}

  getEntriesByUserId(userId: number): Observable<Entry[]> {
    return this.http.get<Entry[]>(`${this.apiUrl}?userId=${userId}`);
  }

  getEntryById(entryId: number): Observable<Entry> {
    return this.http.get<Entry>(`${this.apiUrl}/${entryId}`);
  }

  createEntry(userId: number, entry: EntryCreate): Observable<Entry> {
    return this.http.post<Entry>(`${this.apiUrl}?userId=${userId}`, entry);
  }

  updateEntry(entryId: number, entry: Partial<EntryCreate>): Observable<Entry> {
    return this.http.put<Entry>(`${this.apiUrl}/${entryId}`, entry);
  }

  deleteEntry(entryId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${entryId}`);
  }

  // ADMIN ONLY
  getAllEntries(): Observable<Entry[]> {
    return this.http.get<Entry[]>(`${this.apiUrl}/admin/all`);
  }

  deleteEntryAdmin(entryId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/admin/${entryId}`);
  }
}