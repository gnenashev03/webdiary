import { Injectable } from '@angular/core';
import { HttpClient, HttpEventType, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Media } from '../models/media.model';

@Injectable({
  providedIn: 'root'
})
export class MediaService {
  private readonly apiUrl = '/api/media';

  constructor(private http: HttpClient) {}

  getMediaByEntryId(entryId: number): Observable<Media[]> {
    return this.http.get<Media[]>(`${this.apiUrl}/entry/${entryId}`);
  }

  uploadMedia(entryId: number, file: File): Observable<Media> {
    const formData = new FormData();
    formData.append('file', file, file.name);
    
    return this.http.post<Media>(`${this.apiUrl}/upload/${entryId}`, formData);
  }

  uploadMediaWithProgress(entryId: number, file: File): Observable<any> {
  const formData = new FormData();
  formData.append('file', file, file.name);
  
  return this.http.post<Media>(`${this.apiUrl}/upload/${entryId}`, formData, {
    reportProgress: true,
    observe: 'events'
  });
}

  deleteMedia(mediaId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${mediaId}`);
  }

  // Метод для скачивания файла (если нужно)
  downloadFile(filePath: string): Observable<Blob> {
    return this.http.get(filePath, { responseType: 'blob' });
  }
}