export type DefaultAppCategory =
  | 'Social Media'
  | 'Entertainment'
  | 'Photography'
  | 'Video Editing'
  | 'Games'
  | 'Productivity'
  | 'Tools'
  | 'Education';

export type AppCategory = DefaultAppCategory | (string & {});

export type MarketplaceSection =
  | 'featured'
  | 'popular'
  | 'latest'
  | 'popular_games';

export type PageRoute =
  | 'home'
  | 'apps'
  | 'games'
  | 'categories'
  | 'about'
  | 'contact'
  | 'privacy'
  | 'disclaimer'
  | 'app-details'
  | 'admin';

export type IconGlyph =
  | 'pulse-chat'
  | 'circle-sync'
  | 'forest-stream'
  | 'sound-wave'
  | 'shutter-pro'
  | 'lens-lab'
  | 'reel-forge'
  | 'motion-cut'
  | 'cyber-drift'
  | 'shadow-arena'
  | 'orbit-raid'
  | 'zen-notes'
  | 'task-matrix'
  | 'sys-pulse'
  | 'net-pulse'
  | 'code-spark';

export interface AppIconStyle {
  gradientStart: string;
  gradientEnd: string;
  accentColor: string;
  glyph: IconGlyph;
}

export interface ScreenshotPreview {
  title: string;
  caption: string;
  primaryColor: string;
  accentColor: string;
  highlightMetric: string;
}

export interface MarketplaceApp {
  id: string;
  name: string;
  developer: string;
  packageName: string;
  category: AppCategory;
  shortDescription: string;
  fullDescription: string;
  highlights: string[];
  version: string;
  fileSize: string;
  rating: number;
  downloadCountLabel: string;
  updatedDate: string;
  minAndroidVersion: string;
  logoUrl?: string | null;
  apkDownloadUrl: string | null;
  isDemo: boolean;
  sections: MarketplaceSection[];
  iconStyle: AppIconStyle;
  screenshots: ScreenshotPreview[];
  installSteps: string[];
  relatedAppIds: string[];
}

export interface CategoryMeta {
  id?: string;
  name: AppCategory;
  tagline: string;
  accentColor: string;
  sortOrder?: number;
}
