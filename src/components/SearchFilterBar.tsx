import React from 'react';
import { Search, SearchX, X } from 'lucide-react';
import { APP_CATEGORIES } from '../data/appsCatalog';
import { AppCategory, CategoryMeta } from '../types/marketplace';
import { getCategoryIcon } from './AppIcon';

interface SearchFilterBarProps {
  searchQuery: string;
  onSearchQueryChange: (value: string) => void;
  selectedCategory: AppCategory | null;
  onCategorySelected: (category: AppCategory | null) => void;
  categories?: CategoryMeta[];
  showCategoryChips?: boolean;
  totalMatchingCount?: number;
}

export const SearchFilterBar: React.FC<SearchFilterBarProps> = ({
  searchQuery,
  onSearchQueryChange,
  selectedCategory,
  onCategorySelected,
  categories = APP_CATEGORIES,
  showCategoryChips = true,
  totalMatchingCount,
}) => {
  return (
    <div className="space-y-3" id="marketplace-search">
      <div className="relative flex items-center">
        <Search className="w-5 h-5 text-neon-green absolute left-4 pointer-events-none" />
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => onSearchQueryChange(e.target.value)}
          placeholder="Search apps, games, or tools..."
          aria-label="Search Android apps"
          className="w-full h-12 pl-12 pr-28 rounded-2xl bg-forest-surface border border-forest-border text-sm sm:text-base text-white placeholder:text-sage-muted focus:outline-none focus:border-neon-green transition-colors"
        />
        <div className="absolute right-3 flex items-center gap-2">
          {searchQuery && (
            <button
              type="button"
              onClick={() => onSearchQueryChange('')}
              className="p-1.5 rounded-lg text-sage-muted hover:text-white hover:bg-forest-elevated"
              aria-label="Clear search"
            >
              <X className="w-4 h-4" />
            </button>
          )}
          {typeof totalMatchingCount === 'number' && (
            <span className="hidden sm:inline-flex px-2.5 py-1 rounded-lg bg-forest-elevated font-mono text-[11px] font-bold text-neon-green">
              {totalMatchingCount} APPS
            </span>
          )}
        </div>
      </div>

      {showCategoryChips && (
        <div className="flex items-center gap-2 overflow-x-auto pb-1">
          <button
            type="button"
            onClick={() => onCategorySelected(null)}
            className={`shrink-0 px-4 py-2 rounded-xl text-xs sm:text-sm font-display font-bold transition-all ${
              selectedCategory === null
                ? 'bg-neon-green text-forest-void shadow-neon'
                : 'bg-forest-surface border border-forest-border text-sage-soft hover:border-neon-green/60'
            }`}
          >
            All
          </button>

          {categories.map((category) => {
            const active = selectedCategory === category.name;
            return (
              <button
                key={category.name}
                type="button"
                onClick={() => onCategorySelected(active ? null : category.name)}
                className={`shrink-0 inline-flex items-center gap-2 px-3.5 py-2 rounded-xl text-xs sm:text-sm font-display font-semibold transition-all ${
                  active
                    ? 'bg-neon-green text-forest-void shadow-neon'
                    : 'bg-forest-surface border border-forest-border text-sage-soft hover:border-neon-green/60'
                }`}
              >
                <span style={{ color: active ? '#030B06' : category.accentColor }}>
                  {getCategoryIcon(category.name, 'w-4 h-4')}
                </span>
                {category.name}
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
};

interface EmptyResultsCardProps {
  onReset: () => void;
}

export const EmptyResultsCard: React.FC<EmptyResultsCardProps> = ({ onReset }) => (
  <div className="rounded-3xl bg-forest-surface border border-forest-border p-10 text-center flex flex-col items-center">
    <div className="w-16 h-16 rounded-2xl bg-forest-elevated border border-forest-border flex items-center justify-center text-neon-green mb-4">
      <SearchX className="w-8 h-8" />
    </div>
    <h3 className="font-display text-xl font-bold text-white">No matching apps found</h3>
    <p className="mt-2 max-w-md text-sm text-sage-muted">
      Try another keyword or switch category filters to discover more Android apps.
    </p>
    <button
      type="button"
      onClick={onReset}
      className="mt-5 px-5 py-2.5 rounded-xl bg-neon-green text-forest-void font-display font-bold text-sm hover:brightness-110 transition-all"
    >
      Reset Filters
    </button>
  </div>
);
