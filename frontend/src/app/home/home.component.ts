import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';

import {
  ContactRequestPayload,
  HighlightItem,
  NgoProfile,
  ProgramItem,
  SocialContentItem,
  SiteContent
} from '../models/ngo.model';
import { SiteContentService } from '../services/site-content.service';

@Component({
  selector: 'app-home',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent implements OnInit {
  private static readonly INITIAL_SOCIAL_ITEMS = 6;

  profile: NgoProfile | null = null;
  programs: ProgramItem[] = [];
  highlights: HighlightItem[] = [];
  socialContent: SocialContentItem[] = [];
  visibleSocialContent: SocialContentItem[] = [];
  hasMoreSocialContent = false;
  visibleSocialCount = HomeComponent.INITIAL_SOCIAL_ITEMS;

  isLoading = true;
  loadError = '';

  submitState: 'idle' | 'sending' | 'sent' | 'error' = 'idle';
  submitMessage = '';

  readonly currentYear = new Date().getFullYear();

  readonly quickLinks = [
    { label: 'Mission', href: '#hero' },
    { label: 'Programs', href: '#programs' },
    { label: 'Highlights', href: '#highlights' },
    { label: 'Social', href: '#social' },
    { label: 'Contact', href: '#contact' }
  ];

  private readonly embedUrlCache = new Map<string, SafeResourceUrl>();

  readonly contactForm: FormGroup<{
    name: FormControl<string>;
    email: FormControl<string>;
    phone: FormControl<string>;
    message: FormControl<string>;
  }>;

  private readonly fallbackContent: SiteContent = {
    profile: {
      name: 'Step Up Foundation',
      tagline: 'Healthier adolescents. Stronger communities.',
      mission:
        'Improving the emotional and physical health of adolescents and equipping them with practical life skills to become leaders of change.',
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
      focusAreas: [
        'School partnerships for adolescent wellbeing',
        'Emotional and physical health education',
        'Life-skill and leadership readiness',
        'Community-based training for women and youth'
      ]
    },
    programs: [
      {
        id: 'school-health',
        title: 'School Health Sessions',
        audience: 'Middle and high-school adolescents',
        summary:
          'Structured school workshops focused on emotional wellness, healthy habits, and confidence building.',
        outcome:
          'Students gain practical tools to manage stress, peer pressure, and daily health choices.'
      },
      {
        id: 'youth-leadership',
        title: 'Youth Leadership Labs',
        audience: 'Teenage change-makers',
        summary:
          'Activity-based learning modules that improve communication, teamwork, and community responsibility.',
        outcome:
          'Participants are better equipped to lead peer groups and contribute positively in school and neighborhoods.'
      },
      {
        id: 'community-training',
        title: 'Community Skill Training',
        audience: 'Women and families in local communities',
        summary:
          'Hands-on training initiatives that connect wellbeing with practical livelihood-oriented skills.',
        outcome:
          'Families build confidence, self-reliance, and stronger support systems at the community level.'
      }
    ],
    highlights: [
      {
        date: 'March 2024',
        title: 'Adolescent Health Education at S P College',
        summary:
          'A focused awareness session on adolescent emotional and physical health with student participation.'
      },
      {
        date: 'Ongoing',
        title: 'School Outreach in Pune',
        summary:
          'Regular collaboration with schools to deliver preventive and supportive health education programs.'
      },
      {
        date: 'Ongoing',
        title: 'Community Empowerment Activities',
        summary:
          'Programs designed to support women, youth, and families through practical training and wellbeing support.'
      }
    ],
    socialContent: [
      {
        id: 'fb-photo-809497381221662',
        platform: 'facebook',
        contentType: 'image',
        title: 'School Outreach Photo Update',
        text: 'Photo update from school outreach activities posted on the Step Up Foundation Facebook page.',
        postUrl: 'https://www.facebook.com/photo/?fbid=809497381221662&set=pcb.809497554554978',
        embedUrl:
          'https://www.facebook.com/plugins/post.php?href=https%3A%2F%2Fwww.facebook.com%2Fphoto%2F%3Ffbid%3D809497381221662%26set%3Dpcb.809497554554978&show_text=false&width=500',
        mediaUrl: null,
        publishedAt: '2024-03'
      },
      {
        id: 'fb-reel-647840113625751',
        platform: 'facebook',
        contentType: 'video',
        title: 'Facebook Reel Update',
        text: 'Recent video reel from Step Up Foundation\'s Facebook reel stream.',
        postUrl: 'https://www.facebook.com/reel/647840113625751/?s=fb_shorts_profile&stack_idx=0',
        embedUrl:
          'https://www.facebook.com/plugins/video.php?href=https%3A%2F%2Fwww.facebook.com%2Freel%2F647840113625751%2F%3Fs%3Dfb_shorts_profile%26stack_idx%3D0&show_text=false&width=500',
        mediaUrl: null,
        publishedAt: '2024'
      },
      {
        id: 'fb-shared-yt-89bB4eBoKc',
        platform: 'facebook',
        contentType: 'video',
        title: 'YouTube Video Shared via Facebook',
        text: 'Video link shared on the Step Up Foundation Facebook page.',
        postUrl: 'https://youtu.be/-89bB4eBoKc?si=9erMh0Ajx07_hIke',
        embedUrl: 'https://www.youtube.com/embed/-89bB4eBoKc?si=9erMh0Ajx07_hIke',
        mediaUrl: null,
        publishedAt: '2026'
      },
      {
        id: 'fb-shared-yt-SM9hnP7qkuc',
        platform: 'facebook',
        contentType: 'video',
        title: 'YouTube Awareness Clip Shared via Facebook',
        text: 'Second YouTube clip shared from the NGO Facebook feed.',
        postUrl: 'https://youtu.be/SM9hnP7qkuc',
        embedUrl: 'https://www.youtube.com/embed/SM9hnP7qkuc',
        mediaUrl: null,
        publishedAt: '2026'
      },
      {
        id: 'ig-bio-focus',
        platform: 'instagram',
        contentType: 'text',
        title: 'Instagram Mission Snapshot',
        text: 'Mental illness can affect physical health, education, employment, and relationships. StepUp Foundation is working towards improving mental and physical health of teenagers.',
        postUrl: 'https://www.instagram.com/step.up_foundation/',
        embedUrl: null,
        mediaUrl: null,
        publishedAt: '2026'
      },
      {
        id: 'ig-photo-preview-1',
        platform: 'instagram',
        contentType: 'image',
        title: 'Instagram Photo Preview',
        text: 'Publicly indexed preview image from Step Up Foundation\'s Instagram profile.',
        postUrl: 'https://www.instagram.com/step.up_foundation/',
        embedUrl: null,
        mediaUrl:
          'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRa6HvnCQHpjCms7Mi6s0Asj9-QsJB8tPdKkePQuBgptXZctFr3BLQyi-9sPQ&s',
        publishedAt: '2026'
      },
      {
        id: 'ig-reels-hub',
        platform: 'instagram',
        contentType: 'video',
        title: 'Instagram Reels Hub',
        text: 'Watch short video updates from Step Up Foundation reels.',
        postUrl: 'https://www.instagram.com/step.up_foundation/reels/',
        embedUrl: null,
        mediaUrl: null,
        publishedAt: '2026'
      }
    ]
  };

  constructor(
    private readonly siteContentService: SiteContentService,
    private readonly formBuilder: FormBuilder,
    private readonly domSanitizer: DomSanitizer
  ) {
    this.contactForm = this.formBuilder.nonNullable.group({
      name: ['', [Validators.required, Validators.maxLength(80)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
      phone: ['', [Validators.pattern(/^$|^(?=(?:\D*\d){7,15}\D*$)[0-9+()\-\s]{7,20}$/)]],
      message: ['', [Validators.required, Validators.maxLength(1200)]]
    });
  }

  ngOnInit(): void {
    this.loadSiteContent();
  }

  loadSiteContent(): void {
    this.isLoading = true;
    this.loadError = '';

    this.siteContentService.getSiteContent().subscribe({
      next: (content) => {
        this.applyContent(content);
        this.isLoading = false;
      },
      error: () => {
        this.applyContent(this.fallbackContent);
        this.loadError = 'Live API is currently unavailable, so a verified profile snapshot is shown.';
        this.isLoading = false;
      }
    });
  }

  submitContactForm(): void {
    if (this.contactForm.invalid) {
      this.contactForm.markAllAsTouched();
      return;
    }

    const payload: ContactRequestPayload = this.contactForm.getRawValue();

    this.submitState = 'sending';
    this.submitMessage = '';

    this.siteContentService.submitContact(payload).subscribe({
      next: (response) => {
        this.submitState = 'sent';
        this.submitMessage = `${response.message} Reference: ${response.referenceId}.`;
        this.contactForm.reset({ name: '', email: '', phone: '', message: '' });
      },
      error: () => {
        this.submitState = 'error';
        this.submitMessage =
          'Your message could not be submitted right now. Please contact the team via phone or email.';
      }
    });
  }

  fieldInvalid(fieldName: 'name' | 'email' | 'phone' | 'message'): boolean {
    const control = this.contactForm.controls[fieldName];
    return control.invalid && (control.touched || control.dirty);
  }

  scrollToContact(): void {
    document.getElementById('contact')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  toSafeResourceUrl(url: string): SafeResourceUrl {
    const cached = this.embedUrlCache.get(url);
    if (cached) {
      return cached;
    }

    const safeUrl = this.domSanitizer.bypassSecurityTrustResourceUrl(url);
    this.embedUrlCache.set(url, safeUrl);
    return safeUrl;
  }

  platformLabel(platform: 'facebook' | 'instagram'): string {
    return platform === 'facebook' ? 'Facebook' : 'Instagram';
  }

  loadMoreSocialContent(): void {
    this.visibleSocialCount = Math.min(
      this.visibleSocialCount + HomeComponent.INITIAL_SOCIAL_ITEMS,
      this.socialContent.length
    );
    this.updateVisibleSocialContent();
  }

  private applyContent(content: SiteContent): void {
    this.profile = content.profile;
    this.programs = content.programs;
    this.highlights = content.highlights;
    this.socialContent = content.socialContent?.length ? content.socialContent : this.fallbackContent.socialContent;
    this.visibleSocialCount = HomeComponent.INITIAL_SOCIAL_ITEMS;
    this.updateVisibleSocialContent();
  }

  private updateVisibleSocialContent(): void {
    this.visibleSocialContent = this.socialContent.slice(0, this.visibleSocialCount);
    this.hasMoreSocialContent = this.visibleSocialCount < this.socialContent.length;
  }
}
