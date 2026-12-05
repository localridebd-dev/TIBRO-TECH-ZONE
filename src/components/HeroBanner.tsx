import React from 'react';
import { Gamepad2, LayoutGrid } from 'lucide-react';

interface HeroBannerProps {
  onExploreApps: () => void;
  onExploreGames: () => void;
}

export const HeroBanner: React.FC<HeroBannerProps> = ({
  onExploreApps,
  onExploreGames,
}) => {
  return (
    <section
      aria-label="TIBRO TECH ZONE Hero"
      className="relative overflow-hidden rounded-3xl border border-forest-border bg-forest-void shadow-card"
    >
      {/* Subtle Background Grid */}
      <div
        className="pointer-events-none absolute inset-0 opacity-20"
        style={{
          backgroundImage:
            'linear-gradient(to right, rgba(34,255,102,0.14) 1px, transparent 1px), linear-gradient(to bottom, rgba(34,255,102,0.14) 1px, transparent 1px)',
          backgroundSize: '44px 44px',
        }}
      />

      <div className="relative grid grid-cols-1 lg:grid-cols-12 items-center min-h-[290px] sm:min-h-[340px]">
        {/* Left Brand Copy & CTAs */}
        <div className="lg:col-span-7 z-10 p-6 sm:p-10 lg:pr-4 flex flex-col justify-center">
          <div className="inline-flex items-center gap-2 self-start px-3 py-1 rounded-full bg-neon-green/15 border border-neon-green/40 mb-4">
            <span className="w-2 h-2 rounded-full bg-neon-green animate-pulse" />
            <span className="font-mono text-[11px] font-bold tracking-wider text-neon-green">
              ANDROID APK MARKETPLACE
            </span>
          </div>

          <h1 className="font-display text-3xl sm:text-5xl font-bold tracking-tight text-white leading-tight">
            TIBRO TECH ZONE
          </h1>

          <p className="mt-2 font-display text-lg sm:text-2xl font-semibold text-neon-green">
            Explore. Download. Experience.
          </p>

          <p className="mt-3 max-w-xl text-sm sm:text-base text-sage-muted leading-relaxed">
            Curated Android apps, high-FPS games, category filters, and clear APK installation
            guides built for speed and clarity.
          </p>

          <div className="mt-6 flex flex-wrap items-center gap-3">
            <button
              type="button"
              onClick={onExploreApps}
              className="inline-flex items-center gap-2 px-5 py-3 rounded-xl bg-neon-green text-forest-void font-display font-bold text-sm hover:brightness-110 transition-all shadow-neon"
            >
              <LayoutGrid className="w-4 h-4" />
              Explore Apps
            </button>
            <button
              type="button"
              onClick={onExploreGames}
              className="inline-flex items-center gap-2 px-5 py-3 rounded-xl bg-forest-surface/90 border border-neon-green/60 text-sage-soft font-display font-bold text-sm hover:bg-forest-elevated hover:text-white transition-all"
            >
              <Gamepad2 className="w-4 h-4 text-neon-green" />
              Popular Games
            </button>
          </div>
        </div>

        {/* Right Side Preserved Personal Photo Holding Smartphone */}
        <div className="lg:col-span-5 relative h-64 sm:h-80 lg:h-[360px] w-full overflow-hidden">
          <img
            src="./assets/hero-banner.jpg"
            alt="TIBRO TECH ZONE founder holding a smartphone with happy surprised expression in green tech lighting"
            className="w-full h-full object-cover object-right"
          />
          {/* Smooth studio blend into left dark forest background */}
          <div
            className="pointer-events-none absolute inset-0"
            style={{
              background:
                'linear-gradient(90deg, #030B06 0%, rgba(3,11,6,0.72) 22%, rgba(3,11,6,0) 58%)',
            }}
          />
          <div
            className="pointer-events-none absolute inset-0 lg:hidden"
            style={{
              background:
                'linear-gradient(180deg, #030B06 0%, rgba(3,11,6,0.2) 30%, rgba(3,11,6,0) 65%)',
            }}
          />
        </div>
      </div>
    </section>
  );
};
