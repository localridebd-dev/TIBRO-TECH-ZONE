import React from 'react';

interface SectionHeaderProps {
  title: string;
  subtitle?: string;
  actionLabel?: string;
  onAction?: () => void;
}

export const SectionHeader: React.FC<SectionHeaderProps> = ({
  title,
  subtitle,
  actionLabel,
  onAction,
}) => {
  return (
    <div className="flex items-center justify-between gap-4">
      <div>
        <div className="flex items-center gap-2.5">
          <span className="w-1 h-5 rounded-full bg-neon-green" />
          <h2 className="font-display text-xl sm:text-2xl font-bold text-white">{title}</h2>
        </div>
        {subtitle && (
          <p className="mt-0.5 pl-3.5 text-xs sm:text-sm text-sage-muted">{subtitle}</p>
        )}
      </div>

      {actionLabel && onAction && (
        <button
          type="button"
          onClick={onAction}
          className="shrink-0 px-3.5 py-2 rounded-xl bg-forest-elevated border border-forest-border font-display text-xs font-bold text-neon-green hover:border-neon-green transition-colors"
        >
          {actionLabel}
        </button>
      )}
    </div>
  );
};
