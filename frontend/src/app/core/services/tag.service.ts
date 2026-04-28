import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Tag, TagCreate } from '../models/tag.model';

@Injectable({
  providedIn: 'root'
})
export class TagService {
  private readonly apiUrl = '/api/tags';

  constructor(private http: HttpClient) {}

  getTagsByUserId(userId: number): Observable<Tag[]> {
    return this.http.get<Tag[]>(`${this.apiUrl}?userId=${userId}`);
  }

  createTag(userId: number, tag: TagCreate): Observable<Tag> {
    return this.http.post<Tag>(`${this.apiUrl}?userId=${userId}`, tag);
  }

  updateTag(tagId: number, tag: Partial<Tag>): Observable<Tag> {
    return this.http.put<Tag>(`${this.apiUrl}/${tagId}`, tag);
  }

  deleteTag(tagId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${tagId}`);
  }
}