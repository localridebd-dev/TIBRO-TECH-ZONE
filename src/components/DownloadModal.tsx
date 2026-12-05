import React from 'react';
import { CheckCircle2, ExternalLink, Info, X } from 'lucide-react';
import { MarketplaceApp } from '../types/marketplace';
import { AppIconBadge } from './AppIcon';

interface DownloadModalProps {
  app: MarketplaceApp | null;
  onClose: () => void;
  onViewDetails: (app: MarketplaceApp) => void;
}

export const DownloadModal: React.FC<DownloadModalProps> = ({
  app,
  onClose,
  onViewDetails,
}) => {
  if (!app) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 backdrop-blur-sm p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="download-modal-title"
      onClick={onClose}
    >
      <div
        className="w-full max-w-md rounded-3xl bg-forest-surface border border-forest-border p-6 shadow-card"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3">
            <AppIconBadge iconStyle={app.iconStyle} logoUrl={app.logoUrl} alt={`${app.name} logo`} size="md" />
            <div>
              <h3 id="download-modal-title" className="font-display text-lg font-bold text-white">
                {app.name}
              </h3>
              <p className="font-mono text-xs text-neon-green">
                {app.version} • {app.fileSize}
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="p-2 rounded-xl text-sage-muted hover:text-white hover:bg-forest-elevated"
            aria-label="Close modal"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="mt-4 rounded-2xl bg-forest-elevated border border-forest-border p-3.5 space-y-2 text-xs">
          <div className="flex justify-between gap-2">
            <span className="text-sage-muted">Package ID</span>
            <span className="font-mono text-white truncate">{app.packageName}</span>
          </div>
          <div className="flex justify-between gap-2">
            <span className="text-sage-muted">Android Req.</span>
            <span className="font-mono text-white">{app.minAndroidVersion}</span>
          </div>
          <div className="flex justify-between gap-2">
            <span className="text-sage-muted">Updated</span>
            <span className="font-mono text-white">{app.updatedDate}</span>
          </div>
        </div>

        <div className="mt-4 rounded-2xl bg-neon-green/10 border border-neon-green/35 p-3.5 flex items-start gap-3">
          {app.apkDownloadUrl ? (
            <CheckCircle2 className="w-5 h-5 text-neon-green shrink-0 mt-0.5" />
          ) : (
            <Info className="w-5 h-5 text-neon-green shrink-0 mt-0.5" />
          )}
          <div>
            <p className="text-xs font-bold text-white">
              {app.apkDownloadUrl ? 'Verified APK URL Ready' : 'APK Download Package (Demo)'}
            </p>
            <p className="mt-1 text-xs text-sage-soft/90 leading-relaxed">
              {app.apkDownloadUrl ??
                'This marketplace entry uses structured demo metadata. No fake APK file is hosted here—set apkDownloadUrl in src/data/appsCatalog.ts to enable live APK downloads.'}
            </p>
          </div>
        </div>

        <div className="mt-5 flex gap-3">
          <button
            type="button"
            onClick={() => {
              onClose();
              onViewDetails(app);
            }}
            className="flex-1 h-11 rounded-xl border border-forest-border text-sm font-display font-bold text-sage-soft hover:border-neon-green hover:text-white transition-colors"
          >
            App Details
          </button>
          {app.apkDownloadUrl ? (
            <a
              href={app.apkDownloadUrl}
              target="_blank"
              rel="noopener noreferrer"
              onClick={onClose}
              className="flex-1 h-11 rounded-xl bg-neon-green text-forest-void text-sm font-display font-bold inline-flex items-center justify-center gap-2 hover:brightness-110"
            >
              <ExternalLink className="w-4 h-4" />
              Open APK Link
            </a>
          ) : (
            <button
              type="button"
              onClick={onClose}
              className="flex-1 h-11 rounded-xl bg-neon-green text-forest-void text-sm font-display font-bold hover:brightness-110"
            >
              Got It
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
