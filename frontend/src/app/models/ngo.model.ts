export interface SocialLinks {
  facebook: string;
  instagram: string;
}

export interface ImpactStats {
  schoolsReached: string;
  adolescentParticipants: string;
  communityWorkshops: string;
}

export interface NgoProfile {
  name: string;
  tagline: string;
  mission: string;
  location: string;
  phone: string;
  email: string;
  website: string;
  socialLinks: SocialLinks;
  stats: ImpactStats;
  focusAreas: string[];
}

export interface ProgramItem {
  id: string;
  title: string;
  audience: string;
  summary: string;
  outcome: string;
}

export interface HighlightItem {
  date: string;
  title: string;
  summary: string;
}

export type SocialPlatform = 'facebook' | 'instagram';
export type SocialContentType = 'text' | 'image' | 'video';

export interface SocialContentItem {
  id: string;
  platform: SocialPlatform;
  contentType: SocialContentType;
  title: string;
  text: string;
  postUrl: string;
  embedUrl: string | null;
  mediaUrl: string | null;
  publishedAt: string;
}

export interface SiteContent {
  profile: NgoProfile;
  programs: ProgramItem[];
  highlights: HighlightItem[];
  socialContent: SocialContentItem[];
}

export interface ContactRequestPayload {
  name: string;
  email: string;
  phone: string;
  message: string;
}

export interface ContactResponse {
  referenceId: string;
  message: string;
  expectedResponseBy: string;
}
