import React, { useEffect, useMemo, useState } from 'react';
import { User, onAuthStateChanged } from 'firebase/auth';
import {
  CheckCircle2,
  Eye,
  EyeOff,
  FolderKanban,
  KeyRound,
  LayoutDashboard,
  Link2,
  Lock,
  LogOut,
  Mail,
  Pencil,
  Plus,
  RefreshCw,
  RotateCcw,
  Search,
  ShieldCheck,
  Trash2,
} from 'lucide-react';
import { firebaseAuth, isFirebaseConfigured } from '../config/firebase';
import {
  checkIsAdmin,
  deleteAllDemoAppsFromFirestore,
  deleteAppFromFirestore,
  deleteCategoryFromFirestore,
  ensureDemoCatalogSeeded,
  formatFirebaseAuthError,
  reloadAdminUser,
  restoreDemoCatalog,
  saveAppToFirestore,
  saveCategoryToFirestore,
  sendAdminPasswordReset,
  sendAdminVerificationEmail,
  signInAdminWithEmail,
  signOutAdmin,
} from '../services/firestoreMarketplace';
import { CategoryMeta, MarketplaceApp } from '../types/marketplace';
import { AppEditorModal, CategoryEditorModal } from '../components/AdminModals';
import { AppIconBadge, getCategoryIcon } from '../components/AppIcon';

interface AdminPageProps {
  allApps: MarketplaceApp[];
  categories: CategoryMeta[];
  isSynced: boolean;
  isCatalogSeeded: boolean;
}

export const AdminPage: React.FC<AdminPageProps> = ({
  allApps,
  categories,
  isSynced,
  isCatalogSeeded,
}) => {
  const [user, setUser] = useState<User | null>(firebaseAuth?.currentUser ?? null);
  const [isAdminVerified, setIsAdminVerified] = useState(false);
  const [isCheckingAuth, setIsCheckingAuth] = useState(true);
  const [isBusy, setIsBusy] = useState(false);

  const [activeTab, setActiveTab] = useState<'apps' | 'categories'>('apps');
  const [searchQuery, setSearchQuery] = useState('');
  const [categoryFilter, setCategoryFilter] = useState<string>('ALL');

  const [loginEmail, setLoginEmail] = useState('');
  const [loginPassword, setLoginPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [authNotice, setAuthNotice] = useState<string | null>(null);

  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const [editingApp, setEditingApp] = useState<MarketplaceApp | null | undefined>(undefined);
  const [editingCategory, setEditingCategory] = useState<CategoryMeta | null | undefined>(undefined);
  const [confirmDeleteApp, setConfirmDeleteApp] = useState<MarketplaceApp | null>(null);
  const [confirmDeleteDemoAll, setConfirmDeleteDemoAll] = useState(false);
  const [confirmDeleteCategory, setConfirmDeleteCategory] = useState<CategoryMeta | null>(null);

  useEffect(() => {
    if (!firebaseAuth) {
      setIsCheckingAuth(false);
      return;
    }
    const unsub = onAuthStateChanged(firebaseAuth, async (nextUser) => {
      setUser(nextUser);
      if (!nextUser) {
        setIsAdminVerified(false);
        setIsCheckingAuth(false);
        return;
      }
      setIsCheckingAuth(true);
      const allowed = await checkIsAdmin(nextUser);
      setIsAdminVerified(allowed);
      setIsCheckingAuth(false);
      if (allowed && !isCatalogSeeded) {
        try {
          await ensureDemoCatalogSeeded(nextUser.uid);
        } catch {
          // Handled via UI actions if needed
        }
      }
    });
    return () => unsub();
  }, [isCatalogSeeded]);

  const demoCount = useMemo(() => allApps.filter((a) => a.isDemo).length, [allApps]);
  const liveApkCount = useMemo(
    () => allApps.filter((a) => Boolean(a.apkDownloadUrl)).length,
    [allApps]
  );

  const filteredApps = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return allApps.filter((app) => {
      const matchesCat = categoryFilter === 'ALL' || app.category === categoryFilter;
      const matchesQ =
        !q ||
        app.name.toLowerCase().includes(q) ||
        app.packageName.toLowerCase().includes(q) ||
        app.developer.toLowerCase().includes(q);
      return matchesCat && matchesQ;
    });
  }, [allApps, searchQuery, categoryFilter]);

  const handleEmailLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);
    setAuthNotice(null);
    setStatusMessage(null);
    setIsBusy(true);
    try {
      await signInAdminWithEmail(loginEmail, loginPassword);
      setLoginPassword('');
    } catch (err) {
      setErrorMessage(formatFirebaseAuthError(err));
    } finally {
      setIsBusy(false);
    }
  };

  const handlePasswordReset = async () => {
    setErrorMessage(null);
    setAuthNotice(null);
    setIsBusy(true);
    try {
      await sendAdminPasswordReset(loginEmail);
      setAuthNotice(
        `Password reset email sent to ${loginEmail.trim()}. Check your inbox and spam folder.`
      );
    } catch (err) {
      setErrorMessage(formatFirebaseAuthError(err));
    } finally {
      setIsBusy(false);
    }
  };

  const handleSendVerification = async () => {
    if (!user) return;
    setErrorMessage(null);
    setAuthNotice(null);
    setIsBusy(true);
    try {
      await sendAdminVerificationEmail(user);
      setAuthNotice(
        `Verification link sent to ${user.email}. Click the link in your email, then tap "Refresh Status" below.`
      );
    } catch (err) {
      setErrorMessage(formatFirebaseAuthError(err));
    } finally {
      setIsBusy(false);
    }
  };

  const handleRefreshVerification = async () => {
    if (!user) return;
    setErrorMessage(null);
    setAuthNotice(null);
    setIsBusy(true);
    try {
      const refreshed = await reloadAdminUser(user);
      setUser(refreshed);
      const allowed = await checkIsAdmin(refreshed);
      setIsAdminVerified(allowed);
      if (!allowed) {
        setErrorMessage(
          refreshed.emailVerified
            ? 'Email is verified, but this UID is not authorized in Firestore admins registry.'
            : 'Email is still not verified yet. Please click the verification link in your inbox first.'
        );
      } else if (!isCatalogSeeded) {
        try {
          await ensureDemoCatalogSeeded(refreshed.uid);
        } catch {
          // Handled via UI actions if needed
        }
      }
    } catch (err) {
      setErrorMessage(formatFirebaseAuthError(err));
    } finally {
      setIsBusy(false);
    }
  };

  const handleSignOut = async () => {
    setErrorMessage(null);
    setAuthNotice(null);
    setStatusMessage(null);
    await signOutAdmin();
  };

  const handleSaveApp = async (app: MarketplaceApp, isNew: boolean) => {
    if (!user) return;
    setIsBusy(true);
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await saveAppToFirestore(app, isNew, user.uid);
      setStatusMessage(
        isNew
          ? `"${app.name}" added to the live App Catalogue.`
          : `"${app.name}" updated successfully.`
      );
      setEditingApp(undefined);
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to save app.');
      throw err;
    } finally {
      setIsBusy(false);
    }
  };

  const handleDeleteApp = async (app: MarketplaceApp) => {
    if (!user) return;
    setIsBusy(true);
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await deleteAppFromFirestore(app.id, user.uid);
      setStatusMessage(`"${app.name}" deleted from the catalog.`);
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to delete app.');
    } finally {
      setIsBusy(false);
      setConfirmDeleteApp(null);
    }
  };

  const handleDeleteAllDemoApps = async () => {
    if (!user) return;
    setIsBusy(true);
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      const removed = await deleteAllDemoAppsFromFirestore(user.uid);
      setStatusMessage(
        removed > 0
          ? `Removed ${removed} demo apps from the live catalog.`
          : 'No demo apps remain in the catalog.'
      );
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to delete demo apps.');
    } finally {
      setIsBusy(false);
      setConfirmDeleteDemoAll(false);
    }
  };

  const handleRestoreDemoData = async () => {
    if (!user) return;
    setIsBusy(true);
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await restoreDemoCatalog(user.uid);
      setStatusMessage('Demo catalog restored to Firestore.');
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to restore demo catalog.');
    } finally {
      setIsBusy(false);
    }
  };

  const handleSaveCategory = async (category: CategoryMeta, isNew: boolean) => {
    if (!user) return;
    setIsBusy(true);
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await saveCategoryToFirestore(category, isNew, user.uid);
      setStatusMessage(
        isNew ? `Category "${category.name}" added.` : `Category "${category.name}" updated.`
      );
      setEditingCategory(undefined);
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to save category.');
      throw err;
    } finally {
      setIsBusy(false);
    }
  };

  const handleDeleteCategory = async (category: CategoryMeta) => {
    if (!user) return;
    setIsBusy(true);
    setErrorMessage(null);
    setStatusMessage(null);
    try {
      await deleteCategoryFromFirestore(category.id || category.name, user.uid);
      setStatusMessage(`Category "${category.name}" deleted.`);
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : 'Failed to delete category.');
    } finally {
      setIsBusy(false);
      setConfirmDeleteCategory(null);
    }
  };

  if (!isFirebaseConfigured) {
    return (
      <div className="max-w-xl mx-auto rounded-3xl bg-forest-surface border border-forest-border p-8 text-center space-y-4">
        <Lock className="w-12 h-12 text-amber-400 mx-auto" />
        <h1 className="font-display text-2xl font-bold text-white">
          Firebase Configuration Needed
        </h1>
        <p className="text-sm text-sage-soft">
          Configure your <code>VITE_FIREBASE_*</code> environment variables in <code>.env</code>{' '}
          to activate Admin authentication and cloud persistence.
        </p>
      </div>
    );
  }

  if (isCheckingAuth) {
    return (
      <div className="max-w-xl mx-auto rounded-3xl bg-forest-surface border border-forest-border p-10 text-center space-y-3">
        <div className="w-8 h-8 border-2 border-neon-green border-t-transparent rounded-full animate-spin mx-auto" />
        <p className="text-sm text-sage-soft">Verifying TIBRO TECH ZONE Admin session...</p>
      </div>
    );
  }

  if (!user) {
    return (
      <div className="max-w-md mx-auto rounded-3xl bg-forest-surface border border-forest-border p-6 sm:p-8 space-y-5 shadow-card">
        <div className="text-center space-y-3">
          <div className="w-16 h-16 rounded-2xl bg-neon-green/15 border border-neon-green/40 flex items-center justify-center text-neon-green mx-auto">
            <ShieldCheck className="w-8 h-8" />
          </div>
          <span className="inline-block px-3 py-1 rounded-full bg-forest-elevated border border-forest-border font-mono text-[11px] font-bold text-neon-green">
            EMAIL & PASSWORD ADMIN LOGIN
          </span>
          <h1 className="font-display text-2xl font-bold text-white">
            TIBRO TECH ZONE Admin Panel
          </h1>
          <p className="text-sm text-sage-muted leading-relaxed">
            Sign in with your Firebase Admin email and password to manage apps, categories, and
            official APK download links.
          </p>
        </div>

        {authNotice && (
          <div className="p-3 rounded-xl bg-neon-green/15 border border-neon-green/40 text-xs text-white text-left">
            {authNotice}
          </div>
        )}

        {errorMessage && (
          <div className="p-3 rounded-xl bg-red-500/15 border border-red-500/40 text-xs text-red-200 text-left">
            {errorMessage}
          </div>
        )}

        <form onSubmit={handleEmailLogin} className="space-y-4">
          <div className="space-y-1.5">
            <label htmlFor="admin-email" className="block text-xs font-semibold text-sage-soft">
              Admin Email
            </label>
            <div className="relative">
              <Mail className="w-4 h-4 text-neon-green absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="admin-email"
                type="email"
                required
                autoComplete="email"
                value={loginEmail}
                onChange={(e) => setLoginEmail(e.target.value)}
                placeholder="admin@tibrotech.com"
                className="w-full h-11 pl-10 pr-4 rounded-xl bg-forest-elevated border border-forest-border text-sm text-white placeholder:text-sage-dim focus:outline-none focus:border-neon-green"
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <div className="flex items-center justify-between">
              <label htmlFor="admin-password" className="block text-xs font-semibold text-sage-soft">
                Password
              </label>
              <button
                type="button"
                onClick={handlePasswordReset}
                disabled={isBusy}
                className="text-xs font-semibold text-neon-green hover:underline disabled:opacity-50"
              >
                Forgot password?
              </button>
            </div>
            <div className="relative">
              <KeyRound className="w-4 h-4 text-neon-green absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="admin-password"
                type={showPassword ? 'text' : 'password'}
                required
                autoComplete="current-password"
                value={loginPassword}
                onChange={(e) => setLoginPassword(e.target.value)}
                placeholder="Enter your password"
                className="w-full h-11 pl-10 pr-11 rounded-xl bg-forest-elevated border border-forest-border text-sm text-white placeholder:text-sage-dim focus:outline-none focus:border-neon-green"
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
                className="absolute right-2.5 top-1/2 -translate-y-1/2 p-1.5 rounded-lg text-sage-muted hover:text-white"
              >
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
          </div>

          <button
            type="submit"
            disabled={isBusy}
            className="w-full h-12 rounded-2xl bg-neon-green text-forest-void font-display font-bold text-sm hover:brightness-110 transition-all disabled:opacity-60"
          >
            {isBusy ? 'Signing in...' : 'Sign In to Admin Panel'}
          </button>
        </form>
      </div>
    );
  }

  if (!isAdminVerified) {
    return (
      <div className="max-w-lg mx-auto rounded-3xl bg-forest-surface border border-red-500/40 p-6 sm:p-8 text-center space-y-4">
        <Lock className="w-12 h-12 text-red-400 mx-auto" />
        <h1 className="font-display text-xl font-bold text-white">
          {user.emailVerified ? 'Admin Access Restricted' : 'Email Verification Required'}
        </h1>
        <p className="text-sm text-sage-soft leading-relaxed">
          Signed in as <span className="text-white font-semibold">{user.email}</span>.
          {!user.emailVerified
            ? ' For Firestore security, your email address must be verified (or your UID must be registered in the /admins collection) before Admin writes are permitted.'
            : ' This account does not yet have Admin privileges in the TIBRO TECH ZONE Firestore /admins registry.'}
        </p>

        <div className="rounded-xl bg-forest-elevated border border-forest-border p-3 text-left text-xs text-sage-muted space-y-1">
          <p className="font-semibold text-sage-soft">Account UID:</p>
          <p className="font-mono text-neon-green break-all select-all">{user.uid}</p>
        </div>

        {authNotice && (
          <div className="p-3 rounded-xl bg-neon-green/15 border border-neon-green/40 text-xs text-white text-left">
            {authNotice}
          </div>
        )}
        {errorMessage && (
          <div className="p-3 rounded-xl bg-red-500/15 border border-red-500/40 text-xs text-red-200 text-left">
            {errorMessage}
          </div>
        )}

        <div className="flex flex-col sm:flex-row gap-2.5 justify-center pt-1">
          {!user.emailVerified && (
            <button
              type="button"
              onClick={handleSendVerification}
              disabled={isBusy}
              className="px-4 py-2.5 rounded-xl bg-neon-green text-forest-void text-sm font-display font-bold hover:brightness-110 disabled:opacity-60"
            >
              Send Verification Email
            </button>
          )}
          <button
            type="button"
            onClick={handleRefreshVerification}
            disabled={isBusy}
            className="px-4 py-2.5 rounded-xl bg-forest-elevated border border-forest-border text-sm font-semibold text-white hover:border-neon-green inline-flex items-center justify-center gap-1.5 disabled:opacity-60"
          >
            <RefreshCw className={`w-4 h-4 text-neon-green ${isBusy ? 'animate-spin' : ''}`} />
            Refresh Status
          </button>
          <button
            type="button"
            onClick={handleSignOut}
            className="px-4 py-2.5 rounded-xl bg-forest-elevated border border-forest-border text-sm font-semibold text-sage-soft hover:text-white hover:border-neon-green"
          >
            Sign Out
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Admin Header Banner */}
      <section className="rounded-3xl bg-forest-surface border border-forest-border p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 shadow-card">
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-2xl bg-neon-green/15 border border-neon-green/40 flex items-center justify-center text-neon-green shrink-0">
            <LayoutDashboard className="w-6 h-6" />
          </div>
          <div>
            <div className="flex flex-wrap items-center gap-2">
              <h1 className="font-display text-xl sm:text-2xl font-bold text-white">
                Admin Dashboard
              </h1>
              <span className="px-2.5 py-0.5 rounded-full bg-neon-green/15 border border-neon-green/40 font-mono text-[11px] font-bold text-neon-green">
                {isSynced ? 'LIVE FIRESTORE SYNC' : 'CONNECTING'}
              </span>
            </div>
            <p className="text-xs sm:text-sm text-sage-muted mt-0.5">
              Signed in as <span className="text-sage-soft">{user.email}</span>
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={handleSignOut}
          className="h-10 px-4 rounded-xl bg-forest-elevated border border-forest-border text-xs font-semibold text-sage-soft hover:text-white hover:border-neon-green inline-flex items-center justify-center gap-2 self-start sm:self-auto"
        >
          <LogOut className="w-4 h-4" />
          Sign Out
        </button>
      </section>

      {/* Feedback Banner */}
      {(statusMessage || errorMessage) && (
        <div
          className={`rounded-2xl p-4 border flex items-center justify-between gap-3 text-sm ${
            errorMessage
              ? 'bg-red-500/15 border-red-500/40 text-red-100'
              : 'bg-neon-green/15 border-neon-green/40 text-white'
          }`}
        >
          <span>{errorMessage || statusMessage}</span>
          <button
            type="button"
            onClick={() => {
              setStatusMessage(null);
              setErrorMessage(null);
            }}
            className="text-xs font-semibold underline shrink-0"
          >
            Dismiss
          </button>
        </div>
      )}

      {/* KPI Metrics */}
      <section className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
        <div className="rounded-2xl bg-forest-surface border border-forest-border p-4">
          <p className="font-display text-2xl sm:text-3xl font-bold text-neon-green">
            {allApps.length}
          </p>
          <p className="text-xs text-sage-muted mt-1">Total Catalog Apps</p>
        </div>
        <div className="rounded-2xl bg-forest-surface border border-forest-border p-4">
          <p className="font-display text-2xl sm:text-3xl font-bold text-cyan-400">
            {liveApkCount}
          </p>
          <p className="text-xs text-sage-muted mt-1">Live APK Download Links</p>
        </div>
        <div className="rounded-2xl bg-forest-surface border border-forest-border p-4">
          <p className="font-display text-2xl sm:text-3xl font-bold text-amber-400">
            {demoCount}
          </p>
          <p className="text-xs text-sage-muted mt-1">Demo Apps</p>
        </div>
        <div className="rounded-2xl bg-forest-surface border border-forest-border p-4">
          <p className="font-display text-2xl sm:text-3xl font-bold text-purple-400">
            {categories.length}
          </p>
          <p className="text-xs text-sage-muted mt-1">Active Categories</p>
        </div>
      </section>

      {/* Primary Action Toolbar + Tabs */}
      <section className="flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => setActiveTab('apps')}
            className={`h-10 px-4 rounded-xl text-xs sm:text-sm font-display font-bold inline-flex items-center gap-2 transition-colors ${
              activeTab === 'apps'
                ? 'bg-neon-green text-forest-void'
                : 'bg-forest-surface border border-forest-border text-sage-soft hover:text-white'
            }`}
          >
            <LayoutDashboard className="w-4 h-4" />
            Apps ({allApps.length})
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('categories')}
            className={`h-10 px-4 rounded-xl text-xs sm:text-sm font-display font-bold inline-flex items-center gap-2 transition-colors ${
              activeTab === 'categories'
                ? 'bg-neon-green text-forest-void'
                : 'bg-forest-surface border border-forest-border text-sage-soft hover:text-white'
            }`}
          >
            <FolderKanban className="w-4 h-4" />
            Categories ({categories.length})
          </button>
        </div>

        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => setEditingApp(null)}
            disabled={isBusy}
            className="h-10 px-4 rounded-xl bg-neon-green text-forest-void text-xs sm:text-sm font-display font-bold inline-flex items-center gap-1.5 hover:brightness-110"
          >
            <Plus className="w-4 h-4" />
            Add New App
          </button>

          <button
            type="button"
            onClick={() => setConfirmDeleteDemoAll(true)}
            disabled={isBusy || demoCount === 0}
            className="h-10 px-4 rounded-xl bg-forest-surface border border-red-500/45 text-xs sm:text-sm font-semibold text-red-300 hover:bg-red-500/10 inline-flex items-center gap-1.5 disabled:opacity-40"
          >
            <Trash2 className="w-4 h-4" />
            Delete All Demo Apps
          </button>

          <button
            type="button"
            onClick={handleRestoreDemoData}
            disabled={isBusy}
            className="h-10 px-4 rounded-xl bg-forest-surface border border-forest-border text-xs sm:text-sm font-semibold text-sage-soft hover:border-neon-green hover:text-white inline-flex items-center gap-1.5"
          >
            <RotateCcw className="w-4 h-4" />
            Restore Demo Data
          </button>
        </div>
      </section>

      {/* Apps Catalog Management Tab */}
      {activeTab === 'apps' && (
        <section className="space-y-4">
          <div className="flex flex-col sm:flex-row gap-3">
            <div className="relative flex-1">
              <Search className="w-4 h-4 text-neon-green absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search apps by name, package ID, or developer..."
                className="w-full h-11 pl-10 pr-4 rounded-xl bg-forest-surface border border-forest-border text-sm text-white placeholder:text-sage-muted focus:outline-none focus:border-neon-green"
              />
            </div>
            <select
              value={categoryFilter}
              onChange={(e) => setCategoryFilter(e.target.value)}
              className="h-11 px-3.5 rounded-xl bg-forest-surface border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            >
              <option value="ALL">All Categories</option>
              {categories.map((cat) => (
                <option key={cat.name} value={cat.name}>
                  {cat.name}
                </option>
              ))}
            </select>
          </div>

          {filteredApps.length === 0 ? (
            <div className="rounded-3xl bg-forest-surface border border-forest-border p-10 text-center space-y-3">
              <p className="font-display text-lg font-bold text-white">No apps match this filter</p>
              <p className="text-sm text-sage-muted">
                Click "Add New App" to publish an Android APK listing, or clear your search filter.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {filteredApps.map((app) => (
                <div
                  key={app.id}
                  className="rounded-2xl bg-forest-surface border border-forest-border p-4 flex flex-col justify-between gap-4"
                >
                  <div className="flex items-start gap-3">
                    <AppIconBadge
                      iconStyle={app.iconStyle}
                      logoUrl={app.logoUrl}
                      alt={`${app.name} logo`}
                      size="md"
                    />
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="font-sans font-bold text-base text-white truncate">
                          {app.name}
                        </h3>
                        <span
                          className={`shrink-0 px-2 py-0.5 rounded-md font-mono text-[10px] font-bold border ${
                            app.isDemo
                              ? 'bg-amber-400/15 border-amber-400/40 text-amber-300'
                              : 'bg-neon-green/15 border-neon-green/40 text-neon-green'
                          }`}
                        >
                          {app.isDemo ? 'DEMO' : 'LIVE'}
                        </span>
                      </div>
                      <p className="text-xs text-sage-muted truncate mt-0.5">
                        {app.category} • {app.version} • {app.updatedDate}
                      </p>
                      <div className="mt-1.5 flex items-center gap-1.5 text-xs">
                        {app.apkDownloadUrl ? (
                          <>
                            <CheckCircle2 className="w-3.5 h-3.5 text-neon-green shrink-0" />
                            <span className="text-neon-green truncate">{app.apkDownloadUrl}</span>
                          </>
                        ) : (
                          <>
                            <Link2 className="w-3.5 h-3.5 text-sage-dim shrink-0" />
                            <span className="text-sage-dim truncate">No live APK URL set yet</span>
                          </>
                        )}
                      </div>
                    </div>
                  </div>

                  <div className="flex gap-2 pt-2 border-t border-forest-border">
                    <button
                      type="button"
                      onClick={() => setEditingApp(app)}
                      className="flex-1 h-9 rounded-xl bg-forest-elevated border border-forest-border text-xs font-semibold text-white hover:border-neon-green inline-flex items-center justify-center gap-1.5"
                    >
                      <Pencil className="w-3.5 h-3.5 text-neon-green" />
                      Edit
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmDeleteApp(app)}
                      className="flex-1 h-9 rounded-xl bg-forest-elevated border border-red-500/35 text-xs font-semibold text-red-300 hover:bg-red-500/10 inline-flex items-center justify-center gap-1.5"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      )}

      {/* Categories Management Tab */}
      {activeTab === 'categories' && (
        <section className="space-y-4">
          <div className="flex justify-end">
            <button
              type="button"
              onClick={() => setEditingCategory(null)}
              className="h-10 px-4 rounded-xl bg-neon-green text-forest-void text-xs sm:text-sm font-display font-bold inline-flex items-center gap-1.5 hover:brightness-110"
            >
              <Plus className="w-4 h-4" />
              Add Category
            </button>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {categories.map((cat) => {
              const count = allApps.filter((a) => a.category === cat.name).length;
              return (
                <div
                  key={cat.id || cat.name}
                  className="rounded-2xl bg-forest-surface border border-forest-border p-4 flex items-center justify-between gap-3"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    <div
                      className="w-11 h-11 shrink-0 rounded-xl flex items-center justify-center border"
                      style={{
                        backgroundColor: `${cat.accentColor}22`,
                        borderColor: `${cat.accentColor}55`,
                        color: cat.accentColor,
                      }}
                    >
                      {getCategoryIcon(cat.name, 'w-5 h-5')}
                    </div>
                    <div className="min-w-0">
                      <h3 className="font-display font-bold text-white truncate">
                        {cat.name}{' '}
                        <span className="font-mono text-xs text-neon-green">({count} apps)</span>
                      </h3>
                      <p className="text-xs text-sage-muted truncate">{cat.tagline}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      onClick={() => setEditingCategory(cat)}
                      className="p-2 rounded-xl bg-forest-elevated border border-forest-border text-neon-green hover:border-neon-green"
                      aria-label={`Edit ${cat.name}`}
                    >
                      <Pencil className="w-4 h-4" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setConfirmDeleteCategory(cat)}
                      className="p-2 rounded-xl bg-forest-elevated border border-red-500/35 text-red-300 hover:bg-red-500/10"
                      aria-label={`Delete ${cat.name}`}
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </section>
      )}

      {/* App Editor Modal */}
      {editingApp !== undefined && (
        <AppEditorModal
          initialApp={editingApp}
          categories={categories}
          isBusy={isBusy}
          onClose={() => setEditingApp(undefined)}
          onSave={handleSaveApp}
        />
      )}

      {/* Category Editor Modal */}
      {editingCategory !== undefined && (
        <CategoryEditorModal
          initialCategory={editingCategory}
          isBusy={isBusy}
          onClose={() => setEditingCategory(undefined)}
          onSave={handleSaveCategory}
        />
      )}

      {/* Confirm Delete Single App */}
      {confirmDeleteApp && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-4"
          onClick={() => setConfirmDeleteApp(null)}
        >
          <div
            className="w-full max-w-sm rounded-3xl bg-forest-surface border border-forest-border p-6 space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="font-display text-lg font-bold text-white">
              Delete "{confirmDeleteApp.name}"?
            </h3>
            <p className="text-sm text-sage-soft">
              This permanently removes this app from the main TIBRO TECH ZONE catalogue.
            </p>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={() => setConfirmDeleteApp(null)}
                className="flex-1 h-10 rounded-xl border border-forest-border text-sm font-semibold text-sage-soft"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => handleDeleteApp(confirmDeleteApp)}
                disabled={isBusy}
                className="flex-1 h-10 rounded-xl bg-red-500 text-white text-sm font-bold"
              >
                {isBusy ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Confirm Delete All Demo Apps */}
      {confirmDeleteDemoAll && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-4"
          onClick={() => setConfirmDeleteDemoAll(false)}
        >
          <div
            className="w-full max-w-sm rounded-3xl bg-forest-surface border border-forest-border p-6 space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="font-display text-lg font-bold text-white">Delete All Demo Apps?</h3>
            <p className="text-sm text-sage-soft">
              All {demoCount} demo listings will be permanently removed while keeping your live apps.
            </p>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={() => setConfirmDeleteDemoAll(false)}
                className="flex-1 h-10 rounded-xl border border-forest-border text-sm font-semibold text-sage-soft"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={handleDeleteAllDemoApps}
                disabled={isBusy}
                className="flex-1 h-10 rounded-xl bg-red-500 text-white text-sm font-bold"
              >
                {isBusy ? 'Deleting...' : 'Delete All Demo'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Confirm Delete Category */}
      {confirmDeleteCategory && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 p-4"
          onClick={() => setConfirmDeleteCategory(null)}
        >
          <div
            className="w-full max-w-sm rounded-3xl bg-forest-surface border border-forest-border p-6 space-y-4"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="font-display text-lg font-bold text-white">
              Delete "{confirmDeleteCategory.name}"?
            </h3>
            <p className="text-sm text-sage-soft">
              This removes the category from filters and the Categories directory.
            </p>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={() => setConfirmDeleteCategory(null)}
                className="flex-1 h-10 rounded-xl border border-forest-border text-sm font-semibold text-sage-soft"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => handleDeleteCategory(confirmDeleteCategory)}
                disabled={isBusy}
                className="flex-1 h-10 rounded-xl bg-red-500 text-white text-sm font-bold"
              >
                {isBusy ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
