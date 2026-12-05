import {
  User,
  sendEmailVerification,
  sendPasswordResetEmail,
  signInWithEmailAndPassword,
  signOut,
} from 'firebase/auth';
import {
  DocumentData,
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  onSnapshot,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import { APP_CATEGORIES, APPS_CATALOG, DEFAULT_APK_INSTALL_STEPS } from '../data/appsCatalog';
import { firebaseAuth, firestoreDb, isFirebaseConfigured } from '../config/firebase';
import {
  CategoryMeta,
  IconGlyph,
  MarketplaceApp,
  MarketplaceSection,
} from '../types/marketplace';

export const BOOTSTRAPPED_ADMIN_EMAIL = 'ariyanrakibtibro@gmail.com';
const CATALOG_STATE_DOC_ID = 'catalog_state';

const WEB_TO_ENUM_GLYPH: Record<IconGlyph, string> = {
  'pulse-chat': 'PULSE_CHAT',
  'circle-sync': 'LINGUA_FLOW',
  'forest-stream': 'FOREST_STREAM',
  'sound-wave': 'SOUND_WAVE',
  'shutter-pro': 'SHUTTER_PRO',
  'lens-lab': 'LENS_LAB',
  'reel-forge': 'REEL_FORGE',
  'motion-cut': 'MOTION_CUT',
  'cyber-drift': 'CYBER_DRIFT',
  'shadow-arena': 'SHADOW_ARENA',
  'orbit-raid': 'ORBIT_RAID',
  'zen-notes': 'ZEN_NOTES',
  'task-matrix': 'TASK_MATRIX',
  'sys-pulse': 'TURBO_CLEAN',
  'net-pulse': 'NET_GUARD',
  'code-spark': 'CODE_SPARK',
};

const ENUM_TO_WEB_GLYPH: Record<string, IconGlyph> = Object.entries(WEB_TO_ENUM_GLYPH).reduce(
  (acc, [webKey, enumKey]) => {
    acc[enumKey] = webKey as IconGlyph;
    acc[webKey.toUpperCase()] = webKey as IconGlyph;
    acc[webKey] = webKey as IconGlyph;
    return acc;
  },
  {} as Record<string, IconGlyph>
);

function normalizeSectionFromFirestore(raw: string): MarketplaceSection | null {
  const key = raw.trim().toLowerCase();
  if (key === 'featured') return 'featured';
  if (key === 'popular') return 'popular';
  if (key === 'latest') return 'latest';
  if (key === 'popular_games' || key === 'popular games') return 'popular_games';
  return null;
}

function serializeSectionForFirestore(sec: MarketplaceSection): string {
  return sec.toUpperCase();
}

export function sanitizeFirestoreId(raw: string, prefix = 'item'): string {
  const clean = raw
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9_-]+/g, '_')
    .replace(/^[_-]+|[_-]+$/g, '')
    .slice(0, 120);
  return clean || `${prefix}_${Date.now()}`;
}

export function isValidOptionalHttpUrl(url?: string | null): boolean {
  if (!url || !url.trim()) return true;
  const trimmed = url.trim();
  return trimmed.length <= 600 && /^https?:\/\/.+/i.test(trimmed);
}

function isValidHex(hex?: string): boolean {
  return Boolean(hex && /^#[0-9a-fA-F]{3,8}$/.test(hex.trim()));
}

function mapFirestoreDocToApp(id: string, data: DocumentData): MarketplaceApp {
  const name = typeof data.name === 'string' && data.name.trim() ? data.name.trim() : 'Untitled App';
  const accentColor = isValidHex(data.accentColorHex) ? data.accentColorHex : '#22FF66';
  const gradientStart = isValidHex(data.gradientStartHex) ? data.gradientStartHex : '#0A3D22';
  const gradientEnd = isValidHex(data.gradientEndHex) ? data.gradientEndHex : '#05180E';
  const rawGlyph = typeof data.iconGlyph === 'string' ? data.iconGlyph.trim() : 'PULSE_CHAT';
  const glyph: IconGlyph =
    ENUM_TO_WEB_GLYPH[rawGlyph] || ENUM_TO_WEB_GLYPH[rawGlyph.toUpperCase()] || 'pulse-chat';

  const sections: MarketplaceSection[] = Array.isArray(data.sections)
    ? data.sections
        .map((s) => (typeof s === 'string' ? normalizeSectionFromFirestore(s) : null))
        .filter((s): s is MarketplaceSection => s !== null)
    : [];

  const highlights = Array.isArray(data.highlights)
    ? data.highlights.filter((h): h is string => typeof h === 'string' && h.trim().length > 0)
    : [];

  const installSteps = Array.isArray(data.installSteps)
    ? data.installSteps.filter((h): h is string => typeof h === 'string' && h.trim().length > 0)
    : [];

  const version = typeof data.version === 'string' && data.version ? data.version : 'v1.0.0';
  const fileSize = typeof data.fileSize === 'string' && data.fileSize ? data.fileSize : '15.0 MB';
  const minAndroid =
    typeof data.minAndroidVersion === 'string' && data.minAndroidVersion
      ? data.minAndroidVersion
      : 'Android 8.0+';
  const ratingNum = typeof data.rating === 'number' ? Math.min(5, Math.max(0, data.rating)) : 4.7;
  const shortDescription =
    typeof data.shortDescription === 'string' ? data.shortDescription : '';
  const isDemo = Boolean(data.demoEntry);

  const staticTemplate = APPS_CATALOG.find((a) => a.id === id);

  return {
    id,
    name,
    developer: typeof data.developer === 'string' && data.developer ? data.developer : 'Tibro Partner',
    packageName:
      typeof data.packageName === 'string' && data.packageName
        ? data.packageName
        : 'com.tibrotech.app',
    category: typeof data.category === 'string' && data.category ? data.category : 'Tools',
    shortDescription,
    fullDescription:
      typeof data.fullDescription === 'string' && data.fullDescription
        ? data.fullDescription
        : shortDescription,
    highlights: highlights.length > 0 ? highlights : ['Optimized Android APK package'],
    version,
    fileSize,
    rating: ratingNum,
    downloadCountLabel:
      typeof data.downloadCountLabel === 'string' && data.downloadCountLabel
        ? data.downloadCountLabel
        : isDemo
          ? 'Demo Listing'
          : 'Live Release',
    updatedDate:
      typeof data.updatedDate === 'string' && data.updatedDate ? data.updatedDate : 'Dec 05, 2026',
    minAndroidVersion: minAndroid,
    logoUrl: typeof data.logoUrl === 'string' && data.logoUrl.trim() ? data.logoUrl.trim() : null,
    apkDownloadUrl:
      typeof data.apkDownloadUrl === 'string' && data.apkDownloadUrl.trim()
        ? data.apkDownloadUrl.trim()
        : null,
    isDemo,
    sections,
    iconStyle: {
      gradientStart,
      gradientEnd,
      accentColor,
      glyph,
    },
    screenshots:
      staticTemplate?.screenshots ?? [
        {
          title: `${name} Overview`,
          caption: shortDescription.slice(0, 48) || 'Clean dark-mode interface',
          primaryColor: gradientStart,
          accentColor,
          highlightMetric: version,
        },
        {
          title: 'Optimized Build',
          caption: `${minAndroid} • ${fileSize}`,
          primaryColor: gradientEnd,
          accentColor,
          highlightMetric: `${ratingNum.toFixed(1)}★`,
        },
      ],
    installSteps: installSteps.length > 0 ? installSteps : DEFAULT_APK_INSTALL_STEPS,
    relatedAppIds: staticTemplate?.relatedAppIds ?? [],
  };
}

function mapFirestoreDocToCategory(id: string, data: DocumentData): CategoryMeta {
  return {
    id,
    name: typeof data.name === 'string' && data.name.trim() ? data.name.trim() : 'Category',
    tagline:
      typeof data.tagline === 'string' && data.tagline.trim()
        ? data.tagline.trim()
        : 'Curated Android apps and tools',
    accentColor: isValidHex(data.accentColorHex) ? data.accentColorHex : '#22FF66',
    sortOrder: typeof data.sortOrder === 'number' ? data.sortOrder : 0,
  };
}

export function subscribeToMarketplaceCatalog(callbacks: {
  onData: (payload: {
    apps: MarketplaceApp[];
    categories: CategoryMeta[];
    seeded: boolean;
    synced: boolean;
  }) => void;
  onError: (message: string) => void;
}): () => void {
  if (!isFirebaseConfigured || !firestoreDb) {
    callbacks.onData({
      apps: APPS_CATALOG,
      categories: APP_CATEGORIES.map((c, idx) => ({
        ...c,
        id: sanitizeFirestoreId(c.name, 'cat'),
        sortOrder: idx,
      })),
      seeded: false,
      synced: false,
    });
    return () => {};
  }

  let remoteApps: MarketplaceApp[] = [];
  let remoteCategories: CategoryMeta[] = [];
  let seeded = false;
  let appsLoaded = false;
  let catsLoaded = false;
  let stateLoaded = false;

  const emitCombined = () => {
    if (!appsLoaded && !catsLoaded && !stateLoaded) return;
    const effectiveApps = seeded || remoteApps.length > 0 ? remoteApps : APPS_CATALOG;
    const effectiveCategories =
      seeded || remoteCategories.length > 0
        ? remoteCategories
        : APP_CATEGORIES.map((c, idx) => ({
            ...c,
            id: sanitizeFirestoreId(c.name, 'cat'),
            sortOrder: idx,
          }));

    callbacks.onData({
      apps: effectiveApps,
      categories: effectiveCategories,
      seeded,
      synced: true,
    });
  };

  const unsubApps = onSnapshot(
    collection(firestoreDb, 'apps'),
    (snap) => {
      remoteApps = snap.docs
        .map((d) => mapFirestoreDocToApp(d.id, d.data()))
        .sort((a, b) => a.name.localeCompare(b.name));
      appsLoaded = true;
      emitCombined();
    },
    (err) => {
      callbacks.onError(err.message || 'Failed to sync apps.');
    }
  );

  const unsubCategories = onSnapshot(
    collection(firestoreDb, 'categories'),
    (snap) => {
      remoteCategories = snap.docs
        .map((d) => mapFirestoreDocToCategory(d.id, d.data()))
        .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0) || a.name.localeCompare(b.name));
      catsLoaded = true;
      emitCombined();
    },
    (err) => {
      callbacks.onError(err.message || 'Failed to sync categories.');
    }
  );

  const unsubState = onSnapshot(
    doc(firestoreDb, 'metadata', CATALOG_STATE_DOC_ID),
    (snap) => {
      seeded = snap.exists() && Boolean(snap.data()?.seeded);
      stateLoaded = true;
      emitCombined();
    },
    (err) => {
      callbacks.onError(err.message || 'Failed to sync catalog state.');
    }
  );

  return () => {
    unsubApps();
    unsubCategories();
    unsubState();
  };
}

export function formatFirebaseAuthError(error: unknown): string {
  const code =
    typeof error === 'object' && error !== null && 'code' in error
      ? String((error as { code?: unknown }).code || '')
      : '';

  switch (code) {
    case 'auth/invalid-email':
      return 'Please enter a valid email address.';
    case 'auth/invalid-credential':
    case 'auth/wrong-password':
    case 'auth/user-not-found':
      return 'Invalid admin email or password. Please check your credentials and try again.';
    case 'auth/user-disabled':
      return 'This admin account has been disabled in Firebase Authentication.';
    case 'auth/too-many-requests':
      return 'Too many failed login attempts. Please wait a moment and try again.';
    case 'auth/operation-not-allowed':
      return 'Email/Password sign-in is not enabled in Firebase Authentication.';
    case 'auth/network-request-failed':
      return 'Network error while connecting to Firebase Authentication.';
    default:
      return error instanceof Error ? error.message : 'Authentication failed. Please try again.';
  }
}

export async function signInAdminWithEmail(email: string, password: string): Promise<User> {
  if (!firebaseAuth) {
    throw new Error('Firebase Auth is not configured for this build.');
  }
  const cleanEmail = email.trim();
  if (!cleanEmail || !password) {
    throw new Error('Please enter both your admin email and password.');
  }
  const result = await signInWithEmailAndPassword(firebaseAuth, cleanEmail, password);
  return result.user;
}

export async function sendAdminVerificationEmail(user: User): Promise<void> {
  await sendEmailVerification(user);
}

export async function reloadAdminUser(user: User): Promise<User> {
  await user.reload();
  await user.getIdToken(true);
  return firebaseAuth?.currentUser ?? user;
}

export async function sendAdminPasswordReset(email: string): Promise<void> {
  if (!firebaseAuth) {
    throw new Error('Firebase Auth is not configured for this build.');
  }
  const cleanEmail = email.trim();
  if (!cleanEmail) {
    throw new Error('Enter your admin email address above to receive a password reset link.');
  }
  await sendPasswordResetEmail(firebaseAuth, cleanEmail);
}

export async function signOutAdmin(): Promise<void> {
  if (!firebaseAuth) return;
  await signOut(firebaseAuth);
}

export async function checkIsAdmin(user: User | null): Promise<boolean> {
  if (!user) return false;
  const email = (user.email || '').trim().toLowerCase();
  if (email === BOOTSTRAPPED_ADMIN_EMAIL && user.emailVerified) {
    return true;
  }
  if (!firestoreDb) return false;
  try {
    const adminSnap = await getDoc(doc(firestoreDb, 'admins', user.uid));
    return adminSnap.exists();
  } catch {
    return false;
  }
}

async function seedDemoEntitiesInternal(uid: string, overwriteExisting: boolean): Promise<void> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');

  const existingAppsSnap = await getDocs(collection(firestoreDb, 'apps'));
  const existingAppIds = new Set(existingAppsSnap.docs.map((d) => d.id));
  const existingCatsSnap = await getDocs(collection(firestoreDb, 'categories'));
  const existingCatIds = new Set(existingCatsSnap.docs.map((d) => d.id));

  const batch = writeBatch(firestoreDb);

  APP_CATEGORIES.forEach((cat, idx) => {
    const catId = sanitizeFirestoreId(cat.name, 'cat');
    if (overwriteExisting || !existingCatIds.has(catId)) {
      batch.set(doc(firestoreDb!, 'categories', catId), {
        name: cat.name,
        tagline: cat.tagline,
        accentColorHex: cat.accentColor,
        sortOrder: idx,
        createdByUid: uid,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    }
  });

  APPS_CATALOG.forEach((app) => {
    const appId = sanitizeFirestoreId(app.id, 'app');
    if (overwriteExisting || !existingAppIds.has(appId)) {
      const payload = buildAppCreatePayload(app, uid);
      batch.set(doc(firestoreDb!, 'apps', appId), payload);
    }
  });

  batch.set(doc(firestoreDb, 'metadata', CATALOG_STATE_DOC_ID), {
    seeded: true,
    updatedByUid: uid,
    updatedAt: serverTimestamp(),
  });

  await batch.commit();
}

export async function ensureDemoCatalogSeeded(uid: string): Promise<void> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');
  const stateSnap = await getDoc(doc(firestoreDb, 'metadata', CATALOG_STATE_DOC_ID));
  const alreadySeeded = stateSnap.exists() && Boolean(stateSnap.data()?.seeded);
  if (!alreadySeeded) {
    await seedDemoEntitiesInternal(uid, false);
  }
}

export async function restoreDemoCatalog(uid: string): Promise<void> {
  await seedDemoEntitiesInternal(uid, true);
}

function buildAppCreatePayload(app: MarketplaceApp, uid: string): Record<string, unknown> {
  const payload: Record<string, unknown> = {
    name: app.name.trim().slice(0, 80),
    developer: app.developer.trim().slice(0, 80),
    packageName: app.packageName.trim().slice(0, 150),
    category: app.category.trim().slice(0, 60),
    shortDescription: app.shortDescription.trim().slice(0, 240),
    fullDescription: app.fullDescription.trim().slice(0, 3000),
    iconGlyph: WEB_TO_ENUM_GLYPH[app.iconStyle.glyph] || 'PULSE_CHAT',
    accentColorHex: isValidHex(app.iconStyle.accentColor) ? app.iconStyle.accentColor : '#22FF66',
    gradientStartHex: isValidHex(app.iconStyle.gradientStart)
      ? app.iconStyle.gradientStart
      : '#0A3D22',
    gradientEndHex: isValidHex(app.iconStyle.gradientEnd) ? app.iconStyle.gradientEnd : '#05180E',
    version: app.version.trim().slice(0, 40),
    fileSize: app.fileSize.trim().slice(0, 30),
    rating: Number(Math.min(5, Math.max(0, app.rating)).toFixed(1)),
    downloadCountLabel: app.downloadCountLabel.trim().slice(0, 60),
    updatedDate: app.updatedDate.trim().slice(0, 40),
    minAndroidVersion: app.minAndroidVersion.trim().slice(0, 40),
    demoEntry: Boolean(app.isDemo),
    sections: app.sections.slice(0, 6).map(serializeSectionForFirestore),
    highlights: app.highlights
      .map((h) => h.trim().slice(0, 400))
      .filter(Boolean)
      .slice(0, 12),
    installSteps: (app.installSteps.length > 0 ? app.installSteps : DEFAULT_APK_INSTALL_STEPS)
      .map((s) => s.trim().slice(0, 400))
      .filter(Boolean)
      .slice(0, 10),
    createdByUid: uid,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };

  if (app.logoUrl && app.logoUrl.trim()) {
    payload.logoUrl = app.logoUrl.trim().slice(0, 600);
  }
  if (app.apkDownloadUrl && app.apkDownloadUrl.trim()) {
    payload.apkDownloadUrl = app.apkDownloadUrl.trim().slice(0, 600);
  }
  return payload;
}

function buildAppUpdatePayload(app: MarketplaceApp): Record<string, unknown> {
  return {
    name: app.name.trim().slice(0, 80),
    developer: app.developer.trim().slice(0, 80),
    packageName: app.packageName.trim().slice(0, 150),
    category: app.category.trim().slice(0, 60),
    shortDescription: app.shortDescription.trim().slice(0, 240),
    fullDescription: app.fullDescription.trim().slice(0, 3000),
    logoUrl: app.logoUrl?.trim().slice(0, 600) || '',
    iconGlyph: WEB_TO_ENUM_GLYPH[app.iconStyle.glyph] || 'PULSE_CHAT',
    accentColorHex: isValidHex(app.iconStyle.accentColor) ? app.iconStyle.accentColor : '#22FF66',
    gradientStartHex: isValidHex(app.iconStyle.gradientStart)
      ? app.iconStyle.gradientStart
      : '#0A3D22',
    gradientEndHex: isValidHex(app.iconStyle.gradientEnd) ? app.iconStyle.gradientEnd : '#05180E',
    version: app.version.trim().slice(0, 40),
    fileSize: app.fileSize.trim().slice(0, 30),
    rating: Number(Math.min(5, Math.max(0, app.rating)).toFixed(1)),
    downloadCountLabel: app.downloadCountLabel.trim().slice(0, 60),
    updatedDate: app.updatedDate.trim().slice(0, 40),
    minAndroidVersion: app.minAndroidVersion.trim().slice(0, 40),
    apkDownloadUrl: app.apkDownloadUrl?.trim().slice(0, 600) || '',
    demoEntry: Boolean(app.isDemo),
    sections: app.sections.slice(0, 6).map(serializeSectionForFirestore),
    highlights: app.highlights
      .map((h) => h.trim().slice(0, 400))
      .filter(Boolean)
      .slice(0, 12),
    installSteps: (app.installSteps.length > 0 ? app.installSteps : DEFAULT_APK_INSTALL_STEPS)
      .map((s) => s.trim().slice(0, 400))
      .filter(Boolean)
      .slice(0, 10),
    updatedAt: serverTimestamp(),
  };
}

export async function saveAppToFirestore(
  app: MarketplaceApp,
  isNew: boolean,
  uid: string
): Promise<string> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');
  if (!isValidOptionalHttpUrl(app.logoUrl)) {
    throw new Error('Logo URL must start with https:// or http://.');
  }
  if (!isValidOptionalHttpUrl(app.apkDownloadUrl)) {
    throw new Error('APK Download Link must start with https:// or http://.');
  }

  await ensureDemoCatalogSeeded(uid);
  const cleanId = sanitizeFirestoreId(app.id || app.name, 'app');
  const appRef = doc(firestoreDb, 'apps', cleanId);
  const existing = await getDoc(appRef);

  if (isNew || !existing.exists()) {
    await setDoc(appRef, buildAppCreatePayload(app, uid));
  } else {
    await updateDoc(appRef, buildAppUpdatePayload(app));
  }
  return cleanId;
}

export async function deleteAppFromFirestore(appId: string, uid: string): Promise<void> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');
  await ensureDemoCatalogSeeded(uid);
  const cleanId = sanitizeFirestoreId(appId, 'app');
  await deleteDoc(doc(firestoreDb, 'apps', cleanId));
}

export async function deleteAllDemoAppsFromFirestore(uid: string): Promise<number> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');

  const stateRef = doc(firestoreDb, 'metadata', CATALOG_STATE_DOC_ID);
  const stateSnap = await getDoc(stateRef);
  if (!stateSnap.exists()) {
    const existingCatsSnap = await getDocs(collection(firestoreDb, 'categories'));
    const existingCatIds = new Set(existingCatsSnap.docs.map((d) => d.id));
    const initBatch = writeBatch(firestoreDb);
    APP_CATEGORIES.forEach((cat, idx) => {
      const catId = sanitizeFirestoreId(cat.name, 'cat');
      if (!existingCatIds.has(catId)) {
        initBatch.set(doc(firestoreDb!, 'categories', catId), {
          name: cat.name,
          tagline: cat.tagline,
          accentColorHex: cat.accentColor,
          sortOrder: idx,
          createdByUid: uid,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });
      }
    });
    initBatch.set(stateRef, {
      seeded: true,
      updatedByUid: uid,
      updatedAt: serverTimestamp(),
    });
    await initBatch.commit();
  }

  const demoQuery = query(collection(firestoreDb, 'apps'), where('demoEntry', '==', true));
  const demoSnap = await getDocs(demoQuery);
  if (demoSnap.empty) return 0;

  const batch = writeBatch(firestoreDb);
  demoSnap.docs.forEach((d) => batch.delete(d.ref));
  await batch.commit();
  return demoSnap.size;
}

export async function saveCategoryToFirestore(
  category: CategoryMeta,
  isNew: boolean,
  uid: string
): Promise<string> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');
  await ensureDemoCatalogSeeded(uid);

  const cleanId = sanitizeFirestoreId(category.id || category.name, 'cat');
  const catRef = doc(firestoreDb, 'categories', cleanId);
  const existing = await getDoc(catRef);
  const hex = isValidHex(category.accentColor) ? category.accentColor : '#22FF66';
  const order = Math.min(1000, Math.max(0, Math.round(category.sortOrder ?? 0)));

  if (isNew || !existing.exists()) {
    await setDoc(catRef, {
      name: category.name.trim().slice(0, 60),
      tagline: category.tagline.trim().slice(0, 160),
      accentColorHex: hex,
      sortOrder: order,
      createdByUid: uid,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  } else {
    await updateDoc(catRef, {
      name: category.name.trim().slice(0, 60),
      tagline: category.tagline.trim().slice(0, 160),
      accentColorHex: hex,
      sortOrder: order,
      updatedAt: serverTimestamp(),
    });
  }
  return cleanId;
}

export async function deleteCategoryFromFirestore(categoryId: string, uid: string): Promise<void> {
  if (!firestoreDb) throw new Error('Firestore is not configured.');
  await ensureDemoCatalogSeeded(uid);
  const cleanId = sanitizeFirestoreId(categoryId, 'cat');
  await deleteDoc(doc(firestoreDb, 'categories', cleanId));
}
