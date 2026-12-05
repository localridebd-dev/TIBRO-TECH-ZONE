import React from 'react';
import {
  ArrowLeft,
  Calendar,
  CheckCircle2,
  Download,
  HardDrive,
  ShieldCheck,
  Smartphone,
  Star,
} from 'lucide-react';
import { MarketplaceApp } from '../types/marketplace';
import { AppCard } from '../components/AppCard';
import { AppIconBadge } from '../components/AppIcon';
import { SectionHeader } from '../components/SectionHeader';

interface AppDetailsPageProps {
  app: MarketplaceApp;
  relatedApps: MarketplaceApp[];
  onBack: () => void;
  onDownloadApp: (app: MarketplaceApp) => void;
  onSelectApp: (app: MarketplaceApp) => void;
}

export const AppDetailsPage: React.FC<AppDetailsPageProps> = ({
  app,
  relatedApps,
  onBack,
  onDownloadApp,
  onSelectApp,
}) => {
  return (
    <div className="space-y-8">
      {/* Breadcrumb Back Bar */}
      <div className="flex items-center gap-3">
        <button
          type="button"
          onClick={onBack}
          className="w-11 h-11 rounded-full bg-forest-surface border border-forest-border flex items-center justify-center text-white hover:border-neon-green hover:text-neon-green transition-colors"
          aria-label="Go back"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>
        <div>
          <p className="font-mono text-xs font-bold text-neon-green">{app.category}</p>
          <h1 className="font-display text-xl sm:text-2xl font-bold text-white">{app.name}</h1>
        </div>
      </div>

      {/* App Identity Hero Card */}
      <section className="rounded-3xl bg-forest-surface border border-forest-border p-6 sm:p-8 shadow-card">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-6">
          <div className="flex items-center gap-5">
            <AppIconBadge iconStyle={app.iconStyle} logoUrl={app.logoUrl} alt={`${app.name} logo`} size="lg" />
            <div>
              <div className="flex flex-wrap items-center gap-2.5">
                <h2 className="font-display text-2xl sm:text-3xl font-bold text-white">
                  {app.name}
                </h2>
                {app.isDemo && (
                  <span className="px-2.5 py-1 rounded-lg bg-neon-green/15 border border-neon-green/40 font-mono text-xs font-bold text-neon-green">
                    DEMO DATA
                  </span>
                )}
              </div>
              <p className="mt-1 text-sm font-semibold text-neon-green">{app.developer}</p>
              <p className="mt-0.5 font-mono text-xs text-sage-muted">{app.packageName}</p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => onDownloadApp(app)}
            className="h-12 px-7 rounded-2xl bg-neon-green text-forest-void font-display font-bold text-sm inline-flex items-center justify-center gap-2 hover:brightness-110 transition-all shadow-neon"
          >
            <Download className="w-5 h-5" />
            Download APK ({app.fileSize})
          </button>
        </div>

        <div className="my-6 h-px bg-forest-border" />

        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
          <div className="rounded-2xl bg-forest-elevated p-3.5 text-center">
            <div className="inline-flex items-center gap-1.5 font-display font-bold text-white">
              <Star className="w-4 h-4 text-amber-400 fill-amber-400" />
              {app.rating.toFixed(1)}
            </div>
            <p className="mt-1 text-xs text-sage-muted">Rating</p>
          </div>
          <div className="rounded-2xl bg-forest-elevated p-3.5 text-center">
            <div className="inline-flex items-center gap-1.5 font-mono font-bold text-white text-sm">
              <ShieldCheck className="w-4 h-4 text-neon-green" />
              {app.version}
            </div>
            <p className="mt-1 text-xs text-sage-muted">Version</p>
          </div>
          <div className="rounded-2xl bg-forest-elevated p-3.5 text-center">
            <div className="inline-flex items-center gap-1.5 font-mono font-bold text-white text-sm">
              <HardDrive className="w-4 h-4 text-sage-soft" />
              {app.fileSize}
            </div>
            <p className="mt-1 text-xs text-sage-muted">File Size</p>
          </div>
          <div className="rounded-2xl bg-forest-elevated p-3.5 text-center">
            <div className="inline-flex items-center gap-1.5 font-mono font-bold text-white text-sm">
              <Calendar className="w-4 h-4 text-sage-muted" />
              {app.updatedDate}
            </div>
            <p className="mt-1 text-xs text-sage-muted">Updated</p>
          </div>
        </div>

        <div className="mt-4 flex items-center justify-center gap-2 text-xs text-sage-muted">
          <Smartphone className="w-4 h-4" />
          <span>
            Requires {app.minAndroidVersion} • {app.downloadCountLabel}
          </span>
        </div>
      </section>

      {/* Screenshots */}
      <section className="space-y-4">
        <SectionHeader title="Screenshots" subtitle="Interactive interface previews" />
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {app.screenshots.map((shot) => (
            <div
              key={shot.title}
              className="rounded-3xl p-5 h-64 flex flex-col justify-between border"
              style={{
                background: `linear-gradient(180deg, ${shot.primaryColor}, #030B06)`,
                borderColor: `${shot.accentColor}66`,
              }}
            >
              <div className="flex items-center justify-between">
                <AppIconBadge iconStyle={app.iconStyle} logoUrl={app.logoUrl} alt={`${app.name} logo`} size="sm" />
                <span
                  className="px-2.5 py-1 rounded-lg font-mono text-[11px] font-bold border"
                  style={{
                    backgroundColor: `${shot.accentColor}24`,
                    borderColor: `${shot.accentColor}77`,
                    color: shot.accentColor,
                  }}
                >
                  {shot.highlightMetric}
                </span>
              </div>

              <div className="space-y-2.5">
                <div
                  className="h-20 rounded-2xl"
                  style={{ backgroundColor: `${shot.accentColor}22` }}
                />
                <div className="h-2.5 w-3/4 rounded-full bg-white/20" />
                <div
                  className="h-2.5 w-1/2 rounded-full"
                  style={{ backgroundColor: `${shot.accentColor}77` }}
                />
              </div>

              <div>
                <h3 className="font-display font-bold text-white">{shot.title}</h3>
                <p className="text-xs text-sage-soft/80">{shot.caption}</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Description & Highlights + Installation Instructions */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <section className="rounded-3xl bg-forest-surface border border-forest-border p-6 space-y-4">
          <SectionHeader title="About this app" />
          <p className="text-sm sm:text-base text-sage-soft leading-relaxed">
            {app.fullDescription}
          </p>
          <div className="h-px bg-forest-border" />
          <ul className="space-y-2.5">
            {app.highlights.map((item) => (
              <li key={item} className="flex items-start gap-2.5 text-sm text-sage-soft/90">
                <CheckCircle2 className="w-4 h-4 text-neon-green shrink-0 mt-1" />
                <span>{item}</span>
              </li>
            ))}
          </ul>
        </section>

        <section className="rounded-3xl bg-forest-surface border border-forest-border p-6 space-y-4">
          <SectionHeader
            title="Installation Instructions"
            subtitle="Follow these safe steps to install APK files on Android"
          />
          <ol className="space-y-3.5">
            {app.installSteps.map((step, idx) => (
              <li key={step} className="flex items-start gap-3">
                <span className="w-7 h-7 shrink-0 rounded-full bg-neon-green/15 border border-neon-green/45 flex items-center justify-center font-display text-xs font-bold text-neon-green">
                  {idx + 1}
                </span>
                <p className="text-sm text-sage-soft leading-relaxed">{step}</p>
              </li>
            ))}
          </ol>
        </section>
      </div>

      {/* Related Apps */}
      {relatedApps.length > 0 && (
        <section className="space-y-4">
          <SectionHeader
            title="Related Apps"
            subtitle="More curated Android picks you may enjoy"
          />
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            {relatedApps.map((related) => (
              <AppCard
                key={related.id}
                app={related}
                onSelectApp={onSelectApp}
                onDownloadApp={onDownloadApp}
              />
            ))}
          </div>
        </section>
      )}
    </div>
  );
};
