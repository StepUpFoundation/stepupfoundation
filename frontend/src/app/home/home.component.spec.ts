import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { HomeComponent } from './home.component';
import { SiteContentService } from '../services/site-content.service';

describe('HomeComponent', () => {
  let siteContentServiceSpy: jasmine.SpyObj<SiteContentService>;

  beforeEach(async () => {
    siteContentServiceSpy = jasmine.createSpyObj<SiteContentService>('SiteContentService', [
      'getSiteContent',
      'submitContact'
    ]);

    siteContentServiceSpy.getSiteContent.and.returnValue(
      of({
        profile: {
          name: 'Step Up Foundation',
          tagline: 'Healthier adolescents. Stronger communities.',
          mission: 'Improving the emotional and physical health of adolescents.',
          location: 'Pune, Maharashtra, India',
          phone: '+91 98237 23451',
          email: 'contact@stepupfoundation.org',
          website: 'http://www.stepup-foundation.org/contact_us',
          socialLinks: {
            facebook: 'https://www.facebook.com/stepupfoundation2010/',
            instagram: 'https://www.instagram.com/step.up_foundation/'
          },
          stats: {
            schoolsReached: '20+',
            adolescentParticipants: '1,500+',
            communityWorkshops: '60+'
          },
          focusAreas: ['School partnerships']
        },
        programs: [],
        highlights: [],
        socialContent: []
      })
    );

    siteContentServiceSpy.submitContact.and.returnValue(
      of({
        referenceId: 'SUF-TEST123',
        message: 'Thanks',
        expectedResponseBy: '2026-03-21'
      })
    );

    await TestBed.configureTestingModule({
      imports: [HomeComponent],
      providers: [{ provide: SiteContentService, useValue: siteContentServiceSpy }]
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render foundation heading', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Step Up Foundation');
  });

  it('should show fallback warning when content API fails', () => {
    siteContentServiceSpy.getSiteContent.and.returnValue(throwError(() => new Error('Service unavailable')));

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const app = fixture.componentInstance;
    expect(app.loadError).toContain('Live API is currently unavailable');

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.alert.warning')?.textContent).toContain(
      'Live API is currently unavailable'
    );
  });

  it('should reject phone values without digits', () => {
    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const app = fixture.componentInstance;
    app.contactForm.controls.phone.setValue('+++++++');

    expect(app.contactForm.controls.phone.hasError('pattern')).toBeTrue();
  });

  it('should set error submit state when contact submission fails', () => {
    siteContentServiceSpy.submitContact.and.returnValue(throwError(() => new Error('Submission failed')));

    const fixture = TestBed.createComponent(HomeComponent);
    fixture.detectChanges();

    const app = fixture.componentInstance;
    app.contactForm.setValue({
      name: 'Test User',
      email: 'test@example.com',
      phone: '+91 9876543210',
      message: 'I want to volunteer.'
    });

    app.submitContactForm();

    expect(app.submitState).toBe('error');
    expect(app.submitMessage).toContain('could not be submitted right now');
  });
});
