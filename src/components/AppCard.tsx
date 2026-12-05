import React from 'react';
import { Download, HardDrive, Star } from 'lucide-react';
import { MarketplaceApp } from '../types/marketplace';
import { AppIconBadge } from './AppIcon';

interface AppCardProps {
  app: MarketplaceApp;
  onSelectApp: (app: MarketplaceApp) => void;
  onDownloadApp: (app: MarketplaceApp) => void;
}

export const AppCard: React.FC<AppCardProps> = ({
  app,
  onSelectApp,
  onDownloadApp,
}) => {
  return (
    <article
      onClick={() => onSelectApp(app)}
      className="group cursor-pointer rounded-2xl bg-forest-surface border border-forest-border p-4 flex flex-col justify-between hover:border-neon-green/60 hover:-translate-y-0.5 transition-all duration-200 shadow-card"
    >
      <div>
        <div className="flex items-start gap-3">
          <AppIconBadge iconStyle={app.iconStyle} logoUrl={app.logoUrl} alt={`${app.name} logo`} size="md" />
          <div className="min-w-0 flex-1">
            <div className="flex items-center justify-between gap-2">
              <h3 className="font-sans font-bold text-base text-white truncate group-hover:text-neon-green transition-colors">
                {app.name}
              </h3>
              {app.isDemo && (
                <span className="shrink-0 px-2 py-0.5 rounded-md bg-neon-green/15 border border-neon-green/40 font-mono text-[10px] font-bold text-neon-green">
                  DEMO
                </span>
              )}
            </div>
            <p className="text-xs text-sage-muted truncate mt-0.5">
              {app.category} • {app.developer}
            </p>
          </div>
        </div>

        <p className="mt-3 text-sm text-sage-soft/90 line-clamp-2 min-h-[40px]">
          {app.shortDescription}
        </p>

        <div className="mt-3 flex flex-wrap items-center gap-1.5">
          <span className="px-2 py-1 rounded-lg bg-forest-elevated font-mono text-[11px] font-medium text-sage-soft">
            {app.version}
          </span>
          <span className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-forest-elevated font-mono text-[11px] font-medium text-sage-soft">
            <HardDrive className="w-3 h-3 text-sage-dim" />
            {app.fileSize}
          </span>
          <span className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-forest-elevated font-mono text-[11px] font-bold text-white">
            <Star className="w-3 h-3 text-amber-400 fill-amber-400" />
            {app.rating.toFixed(1)}
          </span>
        </div>
      </div>

      <button
        type="button"
        onClick={(e) => {
          e.stopPropagation();
          onDownloadApp(app);
        }}
        className="mt-4 w-full h-11 rounded-xl bg-neon-green text-forest-void font-display font-bold text-sm inline-flex items-center justify-center gap-2 hover:brightness-110 transition-all"
      >
        <Download className="w-4 h-4" />
        Download APK
      </button>
    </article>
  );
};
