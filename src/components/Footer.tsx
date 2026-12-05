import React from 'react';
import { PageRoute } from '../types/marketplace';

interface FooterProps {
  onNavigate: (page: PageRoute) => void;
}

const FOOTER_LINKS: { route: PageRoute; label: string }[] = [
  { route: 'home', label: 'Home' },
  { route: 'apps', label: 'Apps' },
  { route: 'games', label: 'Games' },
  { route: 'categories', label: 'Categories' },
  { route: 'about', label: 'About Us' },
  { route: 'contact', label: 'Contact Us' },
  { route: 'privacy', label: 'Privacy Policy' },
  { route: 'disclaimer', label: 'Disclaimer' },
  { route: 'admin', label: 'Admin Panel' },
];

export const Footer: React.FC<FooterProps> = ({ onNavigate }) => {
  return (
    <footer className="mt-12 rounded-3xl bg-forest-void border border-forest-border p-6 sm:p-8 text-center">
      <div className="flex flex-col items-center">
        <img
          src="./assets/tibro-logo.png"
          alt="TIBRO TECH ZONE official logo"
          className="h-11 w-auto object-contain"
        />
        <p className="mt-2.5 text-xs sm:text-sm text-sage-muted max-w-lg">
          Curated Android apps, games, and utilities built for speed and clarity.
        </p>

        <div className="mt-5 flex flex-wrap justify-center gap-2">
          {FOOTER_LINKS.map((link) => (
            <button
              key={link.route}
              type="button"
              onClick={() => onNavigate(link.route)}
              className="px-3.5 py-2 rounded-xl bg-forest-surface border border-forest-border text-xs font-semibold text-sage-soft hover:border-neon-green hover:text-neon-green transition-colors"
            >
              {link.label}
            </button>
          ))}
        </div>

        <div className="w-full h-px bg-forest-border my-6" />

        <p className="font-mono text-[11px] font-bold text-neon-green">
          DEMO CATALOG • STRUCTURED FOR REAL APK LINKS
        </p>
        <p className="mt-1 text-xs text-sage-dim">
          © 2026 TIBRO TECH ZONE. All rights reserved.
        </p>
      </div>
    </footer>
  );
};
