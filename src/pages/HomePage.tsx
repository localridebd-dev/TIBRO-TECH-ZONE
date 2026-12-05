import React from 'react';
import { APP_CATEGORIES } from '../data/appsCatalog';
import { AppCategory, CategoryMeta, MarketplaceApp, PageRoute } from '../types/marketplace';
import { AppCard } from '../components/AppCard';
import { getCategoryIcon } from '../components/AppIcon';
import { HeroBanner } from '../components/HeroBanner';
import { EmptyResultsCard, SearchFilterBar } from '../components/SearchFilterBar';
import { SectionHeader } from '../components/SectionHeader';

interface HomePageProps {
  allApps: MarketplaceApp[];
  filteredApps: MarketplaceApp[];
  categories?: CategoryMeta[];
  searchQuery: string;
  selectedCategory: AppCategory | null;
  onSearchQueryChange: (query: string) => void;
  onCategorySelected: (category: AppCategory | null) => void;
  onResetFilters: () => void;
  onSelectApp: (app: MarketplaceApp) => void;
  onDownloadApp: (app: MarketplaceApp) => void;
  onNavigate: (page: PageRoute) => void;
}

export const HomePage: React.FC<HomePageProps> = ({
  allApps,
  filteredApps,
  categories = APP_CATEGORIES,
  searchQuery,
  selectedCategory,
  onSearchQueryChange,
  onCategorySelected,
  onResetFilters,
  onSelectApp,
  onDownloadApp,
  onNavigate,
}) => {
  const isSearchActive = searchQuery.trim().length > 0 || selectedCategory !== null;

  const featuredApps = allApps.filter((a) => a.sections.includes('featured'));
  const popularApps = allApps.filter((a) => a.sections.includes('popular'));
  const latestApps = allApps.filter((a) => a.sections.includes('latest'));
  const popularGames = allApps.filter((a) => a.sections.includes('popular_games'));

  const getCategoryCount = (cat: AppCategory) =>
    allApps.filter((a) => a.category === cat).length;

  return (
    <div className="space-y-8">
      <HeroBanner
        onExploreApps={() => onNavigate('apps')}
        onExploreGames={() => onNavigate('games')}
      />

      <SearchFilterBar
        searchQuery={searchQuery}
        onSearchQueryChange={onSearchQueryChange}
        selectedCategory={selectedCategory}
        onCategorySelected={onCategorySelected}
        categories={categories}
        totalMatchingCount={filteredApps.length}
      />

      {isSearchActive ? (
        <section className="space-y-4">
          <SectionHeader
            title={
              selectedCategory
                ? `${selectedCategory}${searchQuery ? ` • "${searchQuery}"` : ''}`
                : `Search results for "${searchQuery}"`
            }
            subtitle={`${filteredApps.length} matching apps`}
            actionLabel="Reset Filters"
            onAction={onResetFilters}
          />
          {filteredApps.length === 0 ? (
            <EmptyResultsCard onReset={onResetFilters} />
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
              {filteredApps.map((app) => (
                <AppCard
                  key={app.id}
                  app={app}
                  onSelectApp={onSelectApp}
                  onDownloadApp={onDownloadApp}
                />
              ))}
            </div>
          )}
        </section>
      ) : (
        <>
          {/* Browse Categories */}
          <section className="space-y-4">
            <SectionHeader
              title="Browse Categories"
              subtitle={`${categories.length} curated Android app categories`}
              actionLabel="View All"
              onAction={() => onNavigate('categories')}
            />
            <div className="grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-8 gap-3">
              {categories.map((category) => (
                <button
                  key={category.name}
                  type="button"
                  onClick={() => onCategorySelected(category.name)}
                  className="p-3 rounded-2xl bg-forest-surface border border-forest-border hover:border-neon-green/60 text-left flex flex-col gap-2.5 transition-all"
                >
                  <div
                    className="w-10 h-10 rounded-xl flex items-center justify-center border"
                    style={{
                      backgroundColor: `${category.accentColor}1E`,
                      borderColor: `${category.accentColor}55`,
                      color: category.accentColor,
                    }}
                  >
                    {getCategoryIcon(category.name, 'w-5 h-5')}
                  </div>
                  <div>
                    <p className="font-sans text-xs font-bold text-white truncate">
                      {category.name}
                    </p>
                    <p className="font-mono text-[11px] text-neon-green">
                      {getCategoryCount(category.name)} apps
                    </p>
                  </div>
                </button>
              ))}
            </div>
          </section>

          {/* Featured Apps */}
          <section className="space-y-4">
            <SectionHeader
              title="Featured Apps"
              subtitle="Handpicked flagship builds for Android"
              actionLabel="View All"
              onAction={() => onNavigate('apps')}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              {featuredApps.slice(0, 4).map((app) => (
                <AppCard
                  key={app.id}
                  app={app}
                  onSelectApp={onSelectApp}
                  onDownloadApp={onDownloadApp}
                />
              ))}
            </div>
          </section>

          {/* Popular Apps */}
          <section className="space-y-4">
            <SectionHeader
              title="Popular Apps"
              subtitle="Most explored utilities, media, and creative tools"
              actionLabel="View All"
              onAction={() => onNavigate('apps')}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              {popularApps.slice(0, 4).map((app) => (
                <AppCard
                  key={app.id}
                  app={app}
                  onSelectApp={onSelectApp}
                  onDownloadApp={onDownloadApp}
                />
              ))}
            </div>
          </section>

          {/* Latest Apps */}
          <section className="space-y-4">
            <SectionHeader
              title="Latest Apps"
              subtitle="Freshly updated Android APK catalog releases"
              actionLabel="View All"
              onAction={() => onNavigate('apps')}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              {latestApps.slice(0, 4).map((app) => (
                <AppCard
                  key={app.id}
                  app={app}
                  onSelectApp={onSelectApp}
                  onDownloadApp={onDownloadApp}
                />
              ))}
            </div>
          </section>

          {/* Popular Games */}
          <section className="space-y-4">
            <SectionHeader
              title="Popular Games"
              subtitle="High-FPS action, racing, and strategy titles"
              actionLabel="All Games"
              onAction={() => onNavigate('games')}
            />
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {popularGames.map((app) => (
                <AppCard
                  key={app.id}
                  app={app}
                  onSelectApp={onSelectApp}
                  onDownloadApp={onDownloadApp}
                />
              ))}
            </div>
          </section>
        </>
      )}
    </div>
  );
};
