import { CommonModule } from '@angular/common';
import { afterNextRender, Component, ElementRef, inject, Injector, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { switchMap } from 'rxjs';

import {
  HighlightItem,
  ProgramItem,
  SiteContent,
  SocialContentItem
} from '../models/ngo.model';
import { AdminService } from '../services/admin.service';

@Component({
  selector: 'app-admin',
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent implements OnInit {
  private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);

  username = 'gaurivaid';
  password = '';
  authenticated = false;
  content: SiteContent | null = null;
  isCheckingSession = true;
  isSaving = false;
  message = '';
  errorMessage = '';

  constructor(private readonly adminService: AdminService) {}

  ngOnInit(): void {
    this.adminService
      .refreshCsrfToken()
      .pipe(switchMap(() => this.adminService.getSession()))
      .subscribe({
        next: (session) => {
          this.authenticated = session.authenticated;
          this.username = session.username;
          this.isCheckingSession = false;
          this.loadContent();
        },
        error: (error: HttpErrorResponse) => {
          this.isCheckingSession = false;
          if (error.status !== 401) {
            this.errorMessage = this.errorMessageFrom(error, 'Unable to check the admin session.');
          }
        }
      });
  }

  login(): void {
    this.clearMessages();
    this.adminService.login(this.username.trim(), this.password).subscribe({
      next: (session) => {
        this.authenticated = session.authenticated;
        this.username = session.username;
        this.password = '';
        this.loadContent();
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage = this.errorMessageFrom(error, 'Unable to sign in.');
      }
    });
  }

  logout(): void {
    this.clearMessages();
    this.adminService.logout().subscribe({
      next: () => {
        this.authenticated = false;
        this.content = null;
        this.password = '';
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage = this.errorMessageFrom(error, 'Unable to sign out.');
      }
    });
  }

  save(): void {
    if (!this.content) {
      return;
    }

    this.clearMessages();
    this.isSaving = true;
    this.adminService.saveContent(this.content).subscribe({
      next: (content) => {
        this.content = content;
        this.isSaving = false;
        this.message = 'Content saved. The public website now uses these changes.';
      },
      error: (error: HttpErrorResponse) => {
        this.isSaving = false;
        this.errorMessage = this.errorMessageFrom(error, 'Unable to save the content.');
      }
    });
  }

  addFocusArea(): void {
    this.content?.profile.focusAreas.push('');
    this.focusNewEntry('focusArea');
  }

  removeFocusArea(index: number): void {
    this.content?.profile.focusAreas.splice(index, 1);
  }

  addProgram(): void {
    const program: ProgramItem = {
      id: `program-${Date.now()}`,
      title: '',
      audience: '',
      summary: '',
      outcome: ''
    };
    this.content?.programs.push(program);
    this.focusNewEntry('programTitle');
  }

  removeProgram(index: number): void {
    this.content?.programs.splice(index, 1);
  }

  addHighlight(): void {
    const highlight: HighlightItem = { date: '', title: '', summary: '' };
    this.content?.highlights.push(highlight);
    this.focusNewEntry('highlightDate');
  }

  removeHighlight(index: number): void {
    this.content?.highlights.splice(index, 1);
  }

  addSocialItem(): void {
    const item: SocialContentItem = {
      id: `social-${Date.now()}`,
      platform: 'facebook',
      contentType: 'text',
      title: '',
      text: '',
      postUrl: '',
      embedUrl: null,
      mediaUrl: null,
      publishedAt: ''
    };
    this.content?.socialContent.push(item);
    this.focusNewEntry('socialTitle');
  }

  removeSocialItem(index: number): void {
    this.content?.socialContent.splice(index, 1);
  }

  private focusNewEntry(fieldName: string): void {
    afterNextRender(() => {
      const fields = this.elementRef.nativeElement.querySelectorAll<HTMLInputElement>(
        `input[data-entry-field="${fieldName}"]`
      );
      const field = fields[fields.length - 1];
      if (field) {
        field.focus({ preventScroll: true });
        field.scrollIntoView({ block: 'center', behavior: 'instant' });
      }
    }, { injector: this.injector });
  }

  private loadContent(): void {
    this.adminService.getContent().subscribe({
      next: (content) => {
        this.content = content;
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage = this.errorMessageFrom(error, 'Unable to load site content.');
      }
    });
  }

  private clearMessages(): void {
    this.message = '';
    this.errorMessage = '';
  }

  private errorMessageFrom(error: HttpErrorResponse, fallback: string): string {
    const apiMessage = error.error?.message;
    return typeof apiMessage === 'string' && apiMessage.length > 0 ? apiMessage : fallback;
  }
}
