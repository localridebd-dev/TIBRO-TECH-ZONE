export type AppCategory =
  | 'Social Media'
  | 'Entertainment'
  | 'Photography'
  | 'Video Editing'
  | 'Games'
  | 'Productivity'
  | 'Tools'
  | 'Education';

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
  | 'app-details';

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
  /**
   * Replace `null` with a verified direct `.apk` URL when connecting live hosting.
   * While `null`, the UI clearly labels the item as Demo Catalog data.
   */
  apkDownloadUrl: string | null;
  isDemo: boolean;
  sections: MarketplaceSection[];
  iconStyle: AppIconStyle;
  screenshots: ScreenshotPreview[];
  installSteps: string[];
  relatedAppIds: string[];
}

export interface CategoryMeta {
  name: AppCategory;
  tagline: string;
  accentColor: string;
}
