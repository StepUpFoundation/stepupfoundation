import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';

import { SiteContent } from '../models/ngo.model';
import { AdminService } from '../services/admin.service';
import { AdminComponent } from './admin.component';

describe('AdminComponent', () => {
  const content: SiteContent = {
    profile: {
      name: 'Step Up Foundation',
      tagline: 'Tagline',
      mission: 'Mission',
      location: 'Pune',
      phone: '+91 1234567890',
      email: 'admin@example.com',
      website: 'https://example.com',
      socialLinks: {
        facebook: 'https://facebook.com/example',
        instagram: 'https://instagram.com/example'
      },
      stats: {
        schoolsReached: '20+',
        adolescentParticipants: '1,500+',
        communityWorkshops: '60+'
      },
      focusAreas: ['Health']
    },
    programs: [],
    highlights: [],
    socialContent: []
  };

  let adminService: jasmine.SpyObj<AdminService>;

  beforeEach(async () => {
    adminService = jasmine.createSpyObj<AdminService>('AdminService', [
      'refreshCsrfToken',
      'getSession',
      'getContent',
      'login',
      'logout',
      'saveContent'
    ]);
    adminService.refreshCsrfToken.and.returnValue(of({}));
    adminService.getSession.and.returnValue(
      of({ username: 'gaurivaid', authenticated: true })
    );
    adminService.getContent.and.returnValue(of(structuredClone(content)));
    adminService.saveContent.and.returnValue(of(content));

    await TestBed.configureTestingModule({
      imports: [AdminComponent],
      providers: [{ provide: AdminService, useValue: adminService }]
    }).compileComponents();
  });

  it('loads content for an authenticated admin session', () => {
    const fixture = TestBed.createComponent(AdminComponent);
    fixture.detectChanges();

    expect(fixture.componentInstance.authenticated).toBeTrue();
    expect(fixture.componentInstance.content?.profile.name).toBe('Step Up Foundation');
    expect(adminService.getContent).toHaveBeenCalled();
  });

  it('saves edited content', () => {
    const fixture = TestBed.createComponent(AdminComponent);
    fixture.detectChanges();

    fixture.componentInstance.save();

    expect(adminService.saveContent).toHaveBeenCalledWith(content);
    expect(fixture.componentInstance.message).toContain('Content saved');
  });

  for (const { buttonText, fieldName } of [
    { buttonText: 'Add focus area', fieldName: 'focusArea' },
    { buttonText: 'Add program', fieldName: 'programTitle' },
    { buttonText: 'Add highlight', fieldName: 'highlightDate' },
    { buttonText: 'Add social item', fieldName: 'socialTitle' }
  ]) {
    it(`scrolls to and focuses the new field when clicking ${buttonText}`, async () => {
      const fixture = TestBed.createComponent(AdminComponent);
      fixture.detectChanges();
      await fixture.whenStable();
      const host: HTMLElement = fixture.nativeElement;
      const button = Array.from(host.querySelectorAll('button')).find(
        (candidate) => candidate.textContent?.trim() === buttonText
      );
      if (!button) {
        throw new Error(`Missing ${buttonText} button`);
      }
      const selector = `input[data-entry-field="${fieldName}"]`;
      const scroll = spyOn(HTMLElement.prototype, 'scrollIntoView');

      for (let addition = 0; addition < 2; addition++) {
        const previousCount = host.querySelectorAll(selector).length;
        button.click();
        fixture.detectChanges();
        await fixture.whenStable();

        const fields = host.querySelectorAll<HTMLInputElement>(selector);
        const newField = fields[fields.length - 1];
        expect(fields.length).toBe(previousCount + 1);
        expect(document.activeElement).toBe(newField);
        expect(scroll.calls.mostRecent().object).toBe(newField);
        expect(scroll).toHaveBeenCalledWith({ block: 'center', behavior: 'instant' });
      }
      expect(adminService.saveContent).not.toHaveBeenCalled();
    });
  }
});
