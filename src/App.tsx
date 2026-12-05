import { useEffect, useMemo, useState } from 'react';
import { APP_CATEGORIES, APPS_CATALOG } from './data/appsCatalog';
import { subscribeToMarketplaceCatalog } from './services/firestoreMarketplace';
import { AppCategory, CategoryMeta, MarketplaceApp, PageRoute } from './types/marketplace';
import { DownloadModal } from './components/DownloadModal';
import { Footer } from './components/Footer';
import { Header } from './components/Header';
import { AdminPage } from './pages/AdminPage';
import { AppDetailsPage } from './pages/AppDetailsPage';
import { CatalogPage, CategoriesPage } from './pages/CatalogPage';
import { HomePage } from './pages/HomePage';
import {
  AboutPage,
  ContactPage,
  DisclaimerPage,
  PrivacyPolicyPage,
} from './pages/InfoPages';

export function App() {
  const [currentPage, setCurrentPage] = useState<PageRoute>('home');
  const [selectedAppId, setSelectedAppId] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<AppCategory | null>(null);
  const [activeDownloadApp, setActiveDownloadApp] = useState<MarketplaceApp | null>(null);

  const [catalogApps, setCatalogApps] = useState<MarketplaceApp[]>(APPS_CATALOG);
  const [catalogCategories, setCatalogCategories] = useState<CategoryMeta[]>(APP_CATEGORIES);
  const [isSynced, setIsSynced] = useState(false);
  const [isCatalogSeeded, setIsCatalogSeeded] = useState(false);

  useEffect(() => {
    const unsubscribe = subscribeToMarketplaceCatalog({
      onData: ({ apps, categories, seeded, synced }) => {
        setCatalogApps(apps);
        setCatalogCategories(categories);
        setIsCatalogSeeded(seeded);
        setIsSynced(synced);
      },
      onError: () => {
        // Keep current catalog state cleanly if offline or temporarily unreachable
      },
    });
    return () => unsubscribe();
  }, []);

  const navigateTo = (page: PageRoute) => {
    setCurrentPage(page);
    if (page !== 'app-details') {
      setSelectedAppId(null);
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const openAppDetails = (app: MarketplaceApp) => {
    setSelectedAppId(app.id);
    setCurrentPage('app-details');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const resetFilters = () => {
    setSearchQuery('');
    setSelectedCategory(null);
  };

  const filteredApps = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return catalogApps.filter((app) => {
      const matchesCategory = selectedCategory === null || app.category === selectedCategory;
      const matchesQuery =
        q.length === 0 ||
        app.name.toLowerCase().includes(q) ||
        app.developer.toLowerCase().includes(q) ||
        app.shortDescription.toLowerCase().includes(q) ||
        app.category.toLowerCase().includes(q);
      return matchesCategory && matchesQuery;
    });
  }, [catalogApps, searchQuery, selectedCategory]);

  const filteredGames = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return catalogApps.filter((app) => {
      const isGame = app.category === 'Games' || app.sections.includes('popular_games');
      const matchesQuery =
        q.length === 0 ||
        app.name.toLowerCase().includes(q) ||
        app.developer.toLowerCase().includes(q) ||
        app.shortDescription.toLowerCase().includes(q);
      return isGame && matchesQuery;
    });
  }, [catalogApps, searchQuery]);

  const selectedApp = useMemo(
    () => catalogApps.find((a) => a.id === selectedAppId) ?? null,
    [catalogApps, selectedAppId]
  );

  const relatedApps = useMemo(() => {
    if (!selectedApp) return [];
    const explicit = selectedApp.relatedAppIds
      .map((id) => catalogApps.find((a) => a.id === id))
      .filter((a): a is MarketplaceApp => Boolean(a));
    if (explicit.length >= 4) return explicit.slice(0, 4);
    const sameCat = catalogApps.filter(
      (a) => a.id !== selectedApp.id && a.category === selectedApp.category
    );
    const merged = [
      ...explicit,
      ...sameCat,
      ...catalogApps.filter((a) => a.id !== selectedApp.id),
    ];
    const unique: MarketplaceApp[] = [];
    for (const item of merged) {
      if (!unique.some((u) => u.id === item.id)) unique.push(item);
      if (unique.length === 4) break;
    }
    return unique;
  }, [catalogApps, selectedApp]);

  const handleHeaderSearchClick = () => {
    if (currentPage !== 'home') {
      setCurrentPage('home');
    }
    setTimeout(() => {
      document.getElementById('marketplace-search')?.scrollIntoView({ behavior: 'smooth' });
    }, 60);
  };

  return (
    <div className="min-h-screen flex flex-col bg-forest-void text-white">
      <Header
        currentPage={currentPage}
        onNavigate={navigateTo}
        onSearchClick={handleHeaderSearchClick}
      />

      <main className="flex-1 w-full max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 sm:py-8">
        {currentPage === 'home' && (
          <HomePage
            allApps={catalogApps}
            filteredApps={filteredApps}
            categories={catalogCategories}
            searchQuery={searchQuery}
            selectedCategory={selectedCategory}
            onSearchQueryChange={setSearchQuery}
            onCategorySelected={setSelectedCategory}
            onResetFilters={resetFilters}
            onSelectApp={openAppDetails}
            onDownloadApp={setActiveDownloadApp}
            onNavigate={navigateTo}
          />
        )}

        {currentPage === 'apps' && (
          <CatalogPage
            gamesOnly={false}
            apps={filteredApps}
            categories={catalogCategories}
            searchQuery={searchQuery}
            selectedCategory={selectedCategory}
            onSearchQueryChange={setSearchQuery}
            onCategorySelected={setSelectedCategory}
            onResetFilters={resetFilters}
            onSelectApp={openAppDetails}
            onDownloadApp={setActiveDownloadApp}
          />
        )}

        {currentPage === 'games' && (
          <CatalogPage
            gamesOnly={true}
            apps={filteredGames}
            categories={catalogCategories}
            searchQuery={searchQuery}
            selectedCategory={null}
            onSearchQueryChange={setSearchQuery}
            onCategorySelected={setSelectedCategory}
            onResetFilters={resetFilters}
            onSelectApp={openAppDetails}
            onDownloadApp={setActiveDownloadApp}
          />
        )}

        {currentPage === 'categories' && (
          <CategoriesPage
            allApps={catalogApps}
            categories={catalogCategories}
            onPickCategory={setSelectedCategory}
            onNavigate={navigateTo}
          />
        )}

        {currentPage === 'app-details' && selectedApp && (
          <AppDetailsPage
            app={selectedApp}
            relatedApps={relatedApps}
            onBack={() => navigateTo('home')}
            onDownloadApp={setActiveDownloadApp}
            onSelectApp={openAppDetails}
          />
        )}

        {currentPage === 'admin' && (
          <AdminPage
            allApps={catalogApps}
            categories={catalogCategories}
            isSynced={isSynced}
            isCatalogSeeded={isCatalogSeeded}
          />
        )}

        {currentPage === 'about' && <AboutPage />}
        {currentPage === 'contact' && <ContactPage />}
        {currentPage === 'privacy' && <PrivacyPolicyPage />}
        {currentPage === 'disclaimer' && <DisclaimerPage />}

        <Footer onNavigate={navigateTo} />
      </main>

      <DownloadModal
        app={activeDownloadApp}
        onClose={() => setActiveDownloadApp(null)}
        onViewDetails={openAppDetails}
      />
    </div>
  );
}

export default App;
