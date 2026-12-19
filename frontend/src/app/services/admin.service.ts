import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, switchMap } from 'rxjs';

import { SiteContent } from '../models/ngo.model';

interface AdminSession {
  username: string;
  authenticated: boolean;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly apiBaseUrl = '/api';
  private readonly requestOptions = { withCredentials: true };

  constructor(private readonly httpClient: HttpClient) {}

  getSession(): Observable<AdminSession> {
    return this.httpClient.get<AdminSession>(
      `${this.apiBaseUrl}/admin/session`,
      this.requestOptions
    );
  }

  login(username: string, password: string): Observable<AdminSession> {
    const body = new HttpParams().set('username', username).set('password', password);

    return this.refreshCsrfToken().pipe(
      switchMap(() =>
        this.httpClient.post<AdminSession>(`${this.apiBaseUrl}/admin/login`, body, {
          ...this.requestOptions,
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
      )
    );
  }

  logout(): Observable<{ authenticated: boolean }> {
    return this.httpClient.post<{ authenticated: boolean }>(
      `${this.apiBaseUrl}/admin/logout`,
      {},
      this.requestOptions
    );
  }

  getContent(): Observable<SiteContent> {
    return this.httpClient.get<SiteContent>(`${this.apiBaseUrl}/site-content`);
  }

  saveContent(content: SiteContent): Observable<SiteContent> {
    return this.httpClient.put<SiteContent>(
      `${this.apiBaseUrl}/admin/content`,
      content,
      this.requestOptions
    );
  }

  refreshCsrfToken(): Observable<unknown> {
    return this.httpClient.get(`${this.apiBaseUrl}/auth/csrf`, this.requestOptions);
  }
}
