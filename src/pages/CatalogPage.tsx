import React from 'react';
import { APP_CATEGORIES } from '../data/appsCatalog';
import { AppCategory, CategoryMeta, MarketplaceApp, PageRoute } from '../types/marketplace';
import { AppCard } from '../components/AppCard';
import { getCategoryIcon } from '../components/AppIcon';
import { EmptyResultsCard, SearchFilterBar } from '../components/SearchFilterBar';
import { SectionHeader } from '../components/SectionHeader';

interface CatalogPageProps {
  gamesOnly: boolean;
  apps: MarketplaceApp[];
  categories?: CategoryMeta[];
  searchQuery: string;
  selectedCategory: AppCategory | null;
  onSearchQueryChange: (q: string) => void;
  onCategorySelected: (c: AppCategory | null) => void;
  onResetFilters: () => void;
  onSelectApp: (app: MarketplaceApp) => void;
  onDownloadApp: (app: MarketplaceApp) => void;
}

export const CatalogPage: React.FC<CatalogPageProps> = ({
  gamesOnly,
  apps,
  categories = APP_CATEGORIES,
  searchQuery,
  selectedCategory,
  onSearchQueryChange,
  onCategorySelected,
  onResetFilters,
  onSelectApp,
  onDownloadApp,
}) => {
  return (
    <div className="space-y-6">
      <SectionHeader
        title={gamesOnly ? 'Popular Games' : 'All Android Apps'}
        subtitle={
          gamesOnly
            ? `High-FPS action, racing, and strategy APK catalog • ${apps.length} titles`
            : `Browse every app across all ${categories.length} TIBRO TECH ZONE categories • ${apps.length} items`
        }
      />

      <SearchFilterBar
        searchQuery={searchQuery}
        onSearchQueryChange={onSearchQueryChange}
        selectedCategory={selectedCategory}
        onCategorySelected={onCategorySelected}
        categories={categories}
        showCategoryChips={!gamesOnly}
        totalMatchingCount={apps.length}
      />

      {apps.length === 0 ? (
        <EmptyResultsCard onReset={onResetFilters} />
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          {apps.map((app) => (
            <AppCard
              key={app.id}
              app={app}
              onSelectApp={onSelectApp}
              onDownloadApp={onDownloadApp}
            />
          ))}
        </div>
      )}
    </div>
  );
};

interface CategoriesPageProps {
  allApps: MarketplaceApp[];
  categories?: CategoryMeta[];
  onPickCategory: (category: AppCategory) => void;
  onNavigate: (page: PageRoute) => void;
}

export const CategoriesPage: React.FC<CategoriesPageProps> = ({
  allApps,
  categories = APP_CATEGORIES,
  onPickCategory,
  onNavigate,
}) => {
  return (
    <div className="space-y-6">
      <SectionHeader
        title="Categories"
        subtitle={`Explore all ${categories.length} Android marketplace categories`}
      />

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {categories.map((category) => {
          const count = allApps.filter((a) => a.category === category.name).length;
          return (
            <button
              key={category.name}
              type="button"
              onClick={() => {
                onPickCategory(category.name);
                onNavigate('apps');
              }}
              className="p-5 rounded-3xl bg-forest-surface border border-forest-border hover:border-neon-green/60 text-left flex items-center gap-4 transition-all shadow-card"
            >
              <div
                className="w-14 h-14 shrink-0 rounded-2xl flex items-center justify-center border"
                style={{
                  backgroundColor: `${category.accentColor}22`,
                  borderColor: `${category.accentColor}66`,
                  color: category.accentColor,
                }}
              >
                {getCategoryIcon(category.name, 'w-7 h-7')}
              </div>
              <div className="min-w-0 flex-1">
                <div className="flex items-center justify-between gap-2">
                  <h3 className="font-display text-lg font-bold text-white">
                    {category.name}
                  </h3>
                  <span className="px-2.5 py-1 rounded-lg bg-forest-elevated border border-forest-border font-mono text-xs font-bold text-neon-green">
                    {count} APKs
                  </span>
                </div>
                <p className="mt-1 text-sm text-sage-soft/80">{category.tagline}</p>
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
};
