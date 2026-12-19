import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map, retry, timeout } from 'rxjs';

import { ContactRequestPayload, ContactResponse, SiteContent } from '../models/ngo.model';

type StepUpWindow = typeof globalThis & {
  __STEPUP_API__?: string;
};

@Injectable({ providedIn: 'root' })
export class SiteContentService {
  private static readonly REQUEST_TIMEOUT_MS = 8000;
  private static readonly CONTENT_RETRY_COUNT = 1;

  private readonly apiBaseUrl =
    (globalThis as StepUpWindow).__STEPUP_API__?.trim() || '/api';

  constructor(private readonly httpClient: HttpClient) {}

  getSiteContent(): Observable<SiteContent> {
    return this.httpClient.get<SiteContent>(`${this.apiBaseUrl}/site-content`).pipe(
      timeout(SiteContentService.REQUEST_TIMEOUT_MS),
      retry({ count: SiteContentService.CONTENT_RETRY_COUNT, delay: 300 }),
      map((content) => ({
        ...content,
        socialContent: content.socialContent ?? []
      }))
    );
  }

  submitContact(payload: ContactRequestPayload): Observable<ContactResponse> {
    return this.httpClient
      .post<ContactResponse>(`${this.apiBaseUrl}/contact`, payload)
      .pipe(timeout(SiteContentService.REQUEST_TIMEOUT_MS));
  }
}
