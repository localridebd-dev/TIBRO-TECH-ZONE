import React, { useState } from 'react';
import { X } from 'lucide-react';
import { DEFAULT_APK_INSTALL_STEPS } from '../data/appsCatalog';
import { isValidOptionalHttpUrl, sanitizeFirestoreId } from '../services/firestoreMarketplace';
import {
  CategoryMeta,
  IconGlyph,
  MarketplaceApp,
  MarketplaceSection,
} from '../types/marketplace';
import { AppIconBadge } from './AppIcon';

const COLOR_PRESETS = [
  '#22FF66',
  '#00E5FF',
  '#34D399',
  '#60A5FA',
  '#A78BFA',
  '#FFB74D',
  '#FF6B8B',
  '#FACC15',
];

const GLYPH_OPTIONS: { value: IconGlyph; label: string }[] = [
  { value: 'pulse-chat', label: 'Chat' },
  { value: 'forest-stream', label: 'Video' },
  { value: 'shutter-pro', label: 'Camera' },
  { value: 'reel-forge', label: 'Reel' },
  { value: 'cyber-drift', label: 'Game' },
  { value: 'shadow-arena', label: 'Shield' },
  { value: 'zen-notes', label: 'Notes' },
  { value: 'sys-pulse', label: 'Tools' },
  { value: 'code-spark', label: 'Code' },
  { value: 'sound-wave', label: 'Audio' },
];

const SECTION_OPTIONS: { value: MarketplaceSection; label: string }[] = [
  { value: 'featured', label: 'Featured Apps' },
  { value: 'popular', label: 'Popular Apps' },
  { value: 'latest', label: 'Latest Apps' },
  { value: 'popular_games', label: 'Popular Games' },
];

interface AppEditorModalProps {
  initialApp: MarketplaceApp | null;
  categories: CategoryMeta[];
  isBusy: boolean;
  onClose: () => void;
  onSave: (app: MarketplaceApp, isNew: boolean) => Promise<void>;
}

export const AppEditorModal: React.FC<AppEditorModalProps> = ({
  initialApp,
  categories,
  isBusy,
  onClose,
  onSave,
}) => {
  const isNew = initialApp === null;
  const [name, setName] = useState(initialApp?.name ?? '');
  const [logoUrl, setLogoUrl] = useState(initialApp?.logoUrl ?? '');
  const [apkDownloadUrl, setApkDownloadUrl] = useState(initialApp?.apkDownloadUrl ?? '');
  const [category, setCategory] = useState<string>(
    initialApp?.category ?? categories[0]?.name ?? 'Tools'
  );
  const [version, setVersion] = useState(initialApp?.version ?? 'v1.0.0');
  const [updatedDate, setUpdatedDate] = useState(initialApp?.updatedDate ?? 'Dec 05, 2026');
  const [fileSize, setFileSize] = useState(initialApp?.fileSize ?? '18.5 MB');
  const [rating, setRating] = useState(String(initialApp?.rating ?? 4.8));
  const [developer, setDeveloper] = useState(initialApp?.developer ?? 'TIBRO TECH ZONE');
  const [packageName, setPackageName] = useState(initialApp?.packageName ?? '');
  const [minAndroidVersion, setMinAndroidVersion] = useState(
    initialApp?.minAndroidVersion ?? 'Android 8.0+'
  );
  const [shortDescription, setShortDescription] = useState(initialApp?.shortDescription ?? '');
  const [fullDescription, setFullDescription] = useState(initialApp?.fullDescription ?? '');
  const [highlightsText, setHighlightsText] = useState(
    initialApp?.highlights.join('\n') ?? 'Fast Android APK performance\nClean dark UI experience'
  );
  const [sections, setSections] = useState<MarketplaceSection[]>(
    initialApp?.sections ?? ['latest']
  );
  const [isDemo, setIsDemo] = useState<boolean>(initialApp?.isDemo ?? false);
  const [accentColor, setAccentColor] = useState(
    initialApp?.iconStyle.accentColor ?? '#22FF66'
  );
  const [glyph, setGlyph] = useState<IconGlyph>(initialApp?.iconStyle.glyph ?? 'sys-pulse');
  const [error, setError] = useState<string | null>(null);

  const previewStyle = {
    gradientStart: initialApp?.iconStyle.gradientStart ?? '#0A3D22',
    gradientEnd: initialApp?.iconStyle.gradientEnd ?? '#05180E',
    accentColor,
    glyph,
  };

  const toggleSection = (sec: MarketplaceSection) => {
    setSections((prev) =>
      prev.includes(sec) ? prev.filter((item) => item !== sec) : [...prev, sec]
    );
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const cleanName = name.trim();
    const cleanShort = shortDescription.trim();
    const cleanFull = fullDescription.trim() || cleanShort;
    const cleanLogo = logoUrl.trim() || null;
    const cleanApk = apkDownloadUrl.trim() || null;
    const parsedRating = Number(rating);

    if (!cleanName || cleanName.length > 80) {
      setError('App Name is required (max 80 characters).');
      return;
    }
    if (!category.trim()) {
      setError('Please select a category.');
      return;
    }
    if (!cleanShort || cleanShort.length > 240) {
      setError('Short Description is required (max 240 characters).');
      return;
    }
    if (!version.trim() || !updatedDate.trim() || !fileSize.trim()) {
      setError('Version, Update Date, and File Size are required.');
      return;
    }
    if (Number.isNaN(parsedRating) || parsedRating < 0 || parsedRating > 5) {
      setError('Rating must be between 0.0 and 5.0.');
      return;
    }
    if (!isValidOptionalHttpUrl(cleanLogo)) {
      setError('Logo URL must start with https:// or http://.');
      return;
    }
    if (!isValidOptionalHttpUrl(cleanApk)) {
      setError('APK Download Link must start with https:// or http://.');
      return;
    }

    setError(null);
    const appId =
      initialApp?.id ?? sanitizeFirestoreId(`${cleanName}_${Date.now() % 10000}`, 'app');
    const slugPkg = cleanName.toLowerCase().replace(/[^a-z0-9]+/g, '') || 'app';

    const payload: MarketplaceApp = {
      id: appId,
      name: cleanName,
      developer: developer.trim() || 'TIBRO TECH ZONE',
      packageName: packageName.trim() || `com.tibrotech.${slugPkg}`,
      category: category.trim(),
      shortDescription: cleanShort,
      fullDescription: cleanFull,
      highlights: highlightsText
        .split('\n')
        .map((line) => line.trim())
        .filter(Boolean),
      version: version.trim(),
      fileSize: fileSize.trim(),
      rating: parsedRating,
      downloadCountLabel:
        initialApp?.downloadCountLabel ?? (isDemo ? 'Demo Listing' : 'Verified APK'),
      updatedDate: updatedDate.trim(),
      minAndroidVersion: minAndroidVersion.trim() || 'Android 8.0+',
      logoUrl: cleanLogo,
      apkDownloadUrl: cleanApk,
      isDemo,
      sections: sections.length > 0 ? sections : ['latest'],
      iconStyle: previewStyle,
      screenshots: initialApp?.screenshots ?? [
        {
          title: `${cleanName} Interface`,
          caption: cleanShort.slice(0, 48),
          primaryColor: previewStyle.gradientStart,
          accentColor,
          highlightMetric: version.trim(),
        },
      ],
      installSteps: initialApp?.installSteps ?? DEFAULT_APK_INSTALL_STEPS,
      relatedAppIds: initialApp?.relatedAppIds ?? [],
    };

    try {
      await onSave(payload, isNew);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save app.');
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4"
      role="dialog"
      aria-modal="true"
      onClick={onClose}
    >
      <div
        className="w-full max-w-2xl max-h-[90vh] flex flex-col rounded-3xl bg-forest-deep border border-forest-border shadow-card"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between gap-4 px-6 py-4 border-b border-forest-border">
          <div className="flex items-center gap-3">
            <AppIconBadge
              iconStyle={previewStyle}
              logoUrl={logoUrl.trim() || null}
              alt="Logo preview"
              size="md"
            />
            <div>
              <h3 className="font-display text-lg font-bold text-white">
                {isNew ? 'Add New Android App' : `Edit ${initialApp?.name}`}
              </h3>
              <p className="text-xs text-neon-green">
                Changes save to Firestore & appear live in the App Catalogue
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-2 rounded-xl text-sage-muted hover:text-white hover:bg-forest-surface"
            aria-label="Close app editor"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="overflow-y-auto p-6 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">App Name *</span>
              <input
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g. Tibro Booster Pro"
                className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>

            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Category *</span>
              <select
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              >
                {categories.map((cat) => (
                  <option key={cat.name} value={cat.name}>
                    {cat.name}
                  </option>
                ))}
              </select>
            </label>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">
                App Logo Image URL (optional)
              </span>
              <input
                type="url"
                value={logoUrl}
                onChange={(e) => setLogoUrl(e.target.value)}
                placeholder="https://example.com/app-icon.png"
                className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>

            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">
                APK Download Link (https://...)
              </span>
              <input
                type="url"
                value={apkDownloadUrl}
                onChange={(e) => {
                  setApkDownloadUrl(e.target.value);
                  if (e.target.value.trim() && isNew) setIsDemo(false);
                }}
                placeholder="https://cdn.example.com/app-v1.apk"
                className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Version *</span>
              <input
                type="text"
                required
                value={version}
                onChange={(e) => setVersion(e.target.value)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Update Date *</span>
              <input
                type="text"
                required
                value={updatedDate}
                onChange={(e) => setUpdatedDate(e.target.value)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">File Size *</span>
              <input
                type="text"
                required
                value={fileSize}
                onChange={(e) => setFileSize(e.target.value)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Rating (0-5)</span>
              <input
                type="number"
                step="0.1"
                min="0"
                max="5"
                value={rating}
                onChange={(e) => setRating(e.target.value)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Developer</span>
              <input
                type="text"
                value={developer}
                onChange={(e) => setDeveloper(e.target.value)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Package ID</span>
              <input
                type="text"
                value={packageName}
                onChange={(e) => setPackageName(e.target.value)}
                placeholder="com.tibrotech.app"
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Min Android</span>
              <input
                type="text"
                value={minAndroidVersion}
                onChange={(e) => setMinAndroidVersion(e.target.value)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              />
            </label>
          </div>

          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-soft">
              Short Description * (shown on catalog cards)
            </span>
            <textarea
              required
              rows={2}
              value={shortDescription}
              onChange={(e) => setShortDescription(e.target.value)}
              maxLength={240}
              className="w-full p-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>

          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-soft">Full Description *</span>
            <textarea
              required
              rows={3}
              value={fullDescription}
              onChange={(e) => setFullDescription(e.target.value)}
              className="w-full p-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>

          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-soft">
              Key Highlights (one per line)
            </span>
            <textarea
              rows={2}
              value={highlightsText}
              onChange={(e) => setHighlightsText(e.target.value)}
              className="w-full p-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>

          <div className="space-y-2">
            <span className="text-xs font-semibold text-sage-soft block">Homepage Sections</span>
            <div className="flex flex-wrap gap-2">
              {SECTION_OPTIONS.map((sec) => {
                const active = sections.includes(sec.value);
                return (
                  <button
                    key={sec.value}
                    type="button"
                    onClick={() => toggleSection(sec.value)}
                    className={`px-3 py-1.5 rounded-xl text-xs font-semibold border transition-colors ${
                      active
                        ? 'bg-neon-green text-forest-void border-neon-green'
                        : 'bg-forest-surface border-forest-border text-sage-soft hover:border-neon-green/60'
                    }`}
                  >
                    {sec.label}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-2">
              <span className="text-xs font-semibold text-sage-soft block">Accent Color</span>
              <div className="flex flex-wrap gap-2">
                {COLOR_PRESETS.map((hex) => (
                  <button
                    key={hex}
                    type="button"
                    onClick={() => setAccentColor(hex)}
                    className={`w-7 h-7 rounded-full border-2 ${
                      accentColor.toLowerCase() === hex.toLowerCase()
                        ? 'border-white scale-110'
                        : 'border-transparent'
                    }`}
                    style={{ backgroundColor: hex }}
                    aria-label={`Select color ${hex}`}
                  />
                ))}
              </div>
            </div>

            <label className="block space-y-1.5">
              <span className="text-xs font-semibold text-sage-soft">Fallback Icon Style</span>
              <select
                value={glyph}
                onChange={(e) => setGlyph(e.target.value as IconGlyph)}
                className="w-full h-10 px-3 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
              >
                {GLYPH_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
            </label>
          </div>

          <label className="flex items-center justify-between gap-3 p-3 rounded-2xl bg-forest-surface border border-forest-border cursor-pointer">
            <div>
              <p className="text-sm font-semibold text-white">Mark as Demo App</p>
              <p className="text-xs text-sage-muted">
                Demo apps carry the DEMO badge and can be bulk-removed anytime.
              </p>
            </div>
            <input
              type="checkbox"
              checked={isDemo}
              onChange={(e) => setIsDemo(e.target.checked)}
              className="w-5 h-5 accent-[#22FF66]"
            />
          </label>

          {error && (
            <div className="p-3 rounded-xl bg-red-500/15 border border-red-500/40 text-xs text-red-200">
              {error}
            </div>
          )}

          <div className="pt-2 flex gap-3">
            <button
              type="button"
              onClick={onClose}
              disabled={isBusy}
              className="flex-1 h-11 rounded-xl border border-forest-border text-sm font-display font-bold text-sage-soft hover:text-white"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isBusy}
              className="flex-1 h-11 rounded-xl bg-neon-green text-forest-void text-sm font-display font-bold hover:brightness-110 disabled:opacity-60"
            >
              {isBusy ? 'Saving...' : isNew ? 'Publish App' : 'Save Changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

interface CategoryEditorModalProps {
  initialCategory: CategoryMeta | null;
  isBusy: boolean;
  onClose: () => void;
  onSave: (category: CategoryMeta, isNew: boolean) => Promise<void>;
}

export const CategoryEditorModal: React.FC<CategoryEditorModalProps> = ({
  initialCategory,
  isBusy,
  onClose,
  onSave,
}) => {
  const isNew = initialCategory === null;
  const [name, setName] = useState(initialCategory?.name ?? '');
  const [tagline, setTagline] = useState(initialCategory?.tagline ?? '');
  const [accentColor, setAccentColor] = useState(initialCategory?.accentColor ?? '#22FF66');
  const [sortOrder, setSortOrder] = useState(String(initialCategory?.sortOrder ?? 10));
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim() || name.trim().length > 60) {
      setError('Category Name must be 1 to 60 characters.');
      return;
    }
    if (!tagline.trim() || tagline.trim().length > 160) {
      setError('Tagline must be 1 to 160 characters.');
      return;
    }
    setError(null);
    try {
      await onSave(
        {
          id: initialCategory?.id ?? sanitizeFirestoreId(name, 'cat'),
          name: name.trim(),
          tagline: tagline.trim(),
          accentColor,
          sortOrder: Number(sortOrder) || 0,
        },
        isNew
      );
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save category.');
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-4"
      role="dialog"
      aria-modal="true"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-3xl bg-forest-deep border border-forest-border p-6 shadow-card"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between mb-4">
          <h3 className="font-display text-lg font-bold text-white">
            {isNew ? 'Add Category' : `Edit ${initialCategory?.name}`}
          </h3>
          <button
            type="button"
            onClick={onClose}
            className="p-2 rounded-xl text-sage-muted hover:text-white"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-soft">Category Name *</span>
            <input
              type="text"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>
          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-soft">Tagline *</span>
            <input
              type="text"
              required
              value={tagline}
              onChange={(e) => setTagline(e.target.value)}
              className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>
          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-soft">Sort Order</span>
            <input
              type="number"
              min="0"
              max="1000"
              value={sortOrder}
              onChange={(e) => setSortOrder(e.target.value)}
              className="w-full h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>

          <div className="space-y-2">
            <span className="text-xs font-semibold text-sage-soft block">Accent Color</span>
            <div className="flex flex-wrap gap-2">
              {COLOR_PRESETS.map((hex) => (
                <button
                  key={hex}
                  type="button"
                  onClick={() => setAccentColor(hex)}
                  className={`w-7 h-7 rounded-full border-2 ${
                    accentColor.toLowerCase() === hex.toLowerCase()
                      ? 'border-white scale-110'
                      : 'border-transparent'
                  }`}
                  style={{ backgroundColor: hex }}
                />
              ))}
            </div>
          </div>

          {error && (
            <div className="p-3 rounded-xl bg-red-500/15 border border-red-500/40 text-xs text-red-200">
              {error}
            </div>
          )}

          <div className="flex gap-3 pt-2">
            <button
              type="button"
              onClick={onClose}
              disabled={isBusy}
              className="flex-1 h-11 rounded-xl border border-forest-border text-sm font-display font-bold text-sage-soft"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isBusy}
              className="flex-1 h-11 rounded-xl bg-neon-green text-forest-void text-sm font-display font-bold hover:brightness-110 disabled:opacity-60"
            >
              {isBusy ? 'Saving...' : 'Save Category'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
