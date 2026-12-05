import React, { useState } from 'react';
import { Menu, Search, ShieldCheck, X } from 'lucide-react';
import { PageRoute } from '../types/marketplace';

interface HeaderProps {
  currentPage: PageRoute;
  onNavigate: (page: PageRoute) => void;
  onSearchClick: () => void;
}

const NAV_ITEMS: { route: PageRoute; label: string }[] = [
  { route: 'home', label: 'Home' },
  { route: 'apps', label: 'Apps' },
  { route: 'games', label: 'Games' },
  { route: 'categories', label: 'Categories' },
  { route: 'about', label: 'About' },
  { route: 'contact', label: 'Contact' },
];

export const Header: React.FC<HeaderProps> = ({
  currentPage,
  onNavigate,
  onSearchClick,
}) => {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const handleNav = (route: PageRoute) => {
    onNavigate(route);
    setMobileMenuOpen(false);
  };

  return (
    <header className="sticky top-0 z-40 w-full bg-forest-void/95 backdrop-blur-md border-b border-forest-border">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
        <button
          type="button"
          onClick={() => handleNav('home')}
          className="flex items-center focus:outline-none focus-visible:ring-2 focus-visible:ring-neon-green rounded-lg p-1"
          aria-label="TIBRO TECH ZONE Home"
        >
          <img
            src="./assets/tibro-logo.png"
            alt="TIBRO TECH ZONE official logo"
            className="h-9 sm:h-10 w-auto object-contain"
          />
        </button>

        {/* Desktop Navigation */}
        <nav className="hidden md:flex items-center gap-1 lg:gap-2" aria-label="Main navigation">
          {NAV_ITEMS.map((item) => {
            const active = currentPage === item.route;
            return (
              <button
                key={item.route}
                type="button"
                onClick={() => handleNav(item.route)}
                className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition-all duration-200 ${
                  active
                    ? 'bg-neon-green/15 text-neon-green border border-neon-green/35'
                    : 'text-sage-soft hover:text-neon-green hover:bg-forest-surface'
                }`}
              >
                {item.label}
              </button>
            );
          })}
          <button
            type="button"
            onClick={() => handleNav('admin')}
            className={`ml-2 px-3 py-2 rounded-xl border text-xs font-semibold inline-flex items-center gap-1.5 transition-colors ${
              currentPage === 'admin'
                ? 'bg-neon-green text-forest-void border-neon-green'
                : 'bg-forest-surface border-forest-border text-sage-soft hover:border-neon-green hover:text-neon-green'
            }`}
            aria-label="Open Admin Panel"
          >
            <ShieldCheck className="w-4 h-4" />
            Admin
          </button>
          <button
            type="button"
            onClick={onSearchClick}
            className="p-2.5 rounded-xl bg-forest-surface border border-forest-border text-neon-green hover:border-neon-green transition-colors"
            aria-label="Jump to search"
          >
            <Search className="w-4 h-4" />
          </button>
        </nav>

        {/* Mobile Actions */}
        <div className="flex md:hidden items-center gap-2">
          <button
            type="button"
            onClick={onSearchClick}
            className="p-2.5 rounded-xl bg-forest-surface border border-forest-border text-sage-soft hover:text-neon-green"
            aria-label="Search apps"
          >
            <Search className="w-5 h-5" />
          </button>
          <button
            type="button"
            onClick={() => setMobileMenuOpen((prev) => !prev)}
            className="p-2.5 rounded-xl bg-forest-surface border border-forest-border text-neon-green"
            aria-label={mobileMenuOpen ? 'Close navigation menu' : 'Open navigation menu'}
            aria-expanded={mobileMenuOpen}
          >
            {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>
      </div>

      {/* Mobile Navigation Drawer */}
      {mobileMenuOpen && (
        <div className="md:hidden bg-forest-deep border-t border-forest-border px-4 py-4 space-y-2">
          <div className="grid grid-cols-2 gap-2">
            {NAV_ITEMS.map((item) => {
              const active = currentPage === item.route;
              return (
                <button
                  key={item.route}
                  type="button"
                  onClick={() => handleNav(item.route)}
                  className={`px-4 py-3 rounded-xl text-left text-sm font-semibold transition-colors ${
                    active
                      ? 'bg-neon-green text-forest-void'
                      : 'bg-forest-surface text-sage-soft border border-forest-border hover:border-neon-green'
                  }`}
                >
                  {item.label}
                </button>
              );
            })}
          </div>
          <div className="pt-2 border-t border-forest-border flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => handleNav('privacy')}
              className="flex-1 py-2.5 px-3 rounded-xl bg-forest-surface border border-forest-border text-xs font-medium text-sage-muted hover:text-white"
            >
              Privacy Policy
            </button>
            <button
              type="button"
              onClick={() => handleNav('disclaimer')}
              className="flex-1 py-2.5 px-3 rounded-xl bg-forest-surface border border-forest-border text-xs font-medium text-sage-muted hover:text-white"
            >
              Disclaimer
            </button>
            <button
              type="button"
              onClick={() => handleNav('admin')}
              className="w-full py-2.5 px-3 rounded-xl bg-forest-surface border border-neon-green/40 text-xs font-semibold text-neon-green hover:bg-neon-green/10 inline-flex items-center justify-center gap-1.5"
            >
              <ShieldCheck className="w-4 h-4" />
              Admin Panel
            </button>
          </div>
        </div>
      )}
    </header>
  );
};
