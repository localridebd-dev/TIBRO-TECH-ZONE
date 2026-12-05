import { createRequire } from "node:module";
import { test, before, after, beforeEach } from "node:test";
import fs from "node:fs";

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_tibro_001";
const PROMOTED_ADMIN_UID = "admin_promoted_002";
const USER_UID = "regular_user_003";
const ADMIN_EMAIL = "ariyanrakibtibro@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validAppPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    name: "Tibro Speed Booster",
    developer: "Tibro Studio",
    packageName: "com.tibrotech.booster",
    category: "Tools",
    shortDescription: "Optimize RAM, storage, and background battery usage.",
    fullDescription: "A fast, clean Android utility built for everyday speed optimization.",
    logoUrl: "https://cdn.example.com/icons/booster.png",
    iconGlyph: "speed",
    accentColorHex: "#22FF66",
    gradientStartHex: "#0B3B1E",
    gradientEndHex: "#17472C",
    version: "v2.4.0",
    fileSize: "18.5 MB",
    rating: 4.8,
    downloadCountLabel: "120K+",
    updatedDate: "Dec 5, 2026",
    minAndroidVersion: "Android 8.0+",
    apkDownloadUrl: "https://downloads.example.com/apk/tibro-booster-v2.4.0.apk",
    demoEntry: false,
    sections: ["Featured", "Latest"],
    highlights: ["Zero background bloat", "One-tap cache cleanup"],
    installSteps: [
      "Download the APK file using the button above.",
      "Allow Install from Unknown Sources if prompted.",
      "Tap Install and launch the app.",
    ],
    createdByUid: uid,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validCategoryPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    name: "Utilities",
    tagline: "Essential Android tools and system helpers.",
    accentColorHex: "#22FF66",
    sortOrder: 1,
    createdByUid: uid,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Public storefront: unauthenticated visitors can read apps, categories, and catalog_state get only", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("apps").doc("tibro_sample").set(validAppPayload(ADMIN_UID));
    await db.collection("categories").doc("tools").set(validCategoryPayload(ADMIN_UID));
    await db.collection("metadata").doc("catalog_state").set({
      seeded: true,
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() - 2000),
    });
    await db.collection("admins").doc(PROMOTED_ADMIN_UID).set({
      email: "team@tibrotech.com",
      displayName: "Team Admin",
      addedByUid: ADMIN_UID,
      createdAt: new Date(Date.now() - 2000),
    });
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(unauthDb.collection("apps").get());
  await assertSucceeds(unauthDb.collection("apps").doc("tibro_sample").get());
  await assertSucceeds(unauthDb.collection("categories").get());
  await assertSucceeds(unauthDb.collection("categories").doc("tools").get());
  await assertSucceeds(unauthDb.collection("metadata").doc("catalog_state").get());

  // Unauthenticated users cannot list metadata, read admins, or write anything
  await assertFails(unauthDb.collection("metadata").get());
  await assertFails(unauthDb.collection("admins").get());
  await assertFails(unauthDb.collection("admins").doc(PROMOTED_ADMIN_UID).get());
  await assertFails(
    unauthDb.collection("apps").doc("unauth_app").set(validAppPayload(USER_UID))
  );
  await assertFails(unauthDb.collection("apps").doc("tibro_sample").delete());
  await assertFails(
    unauthDb.collection("categories").doc("hacked").set(validCategoryPayload(USER_UID))
  );
  await assertFails(
    unauthDb.collection("metadata").doc("catalog_state").set({
      seeded: true,
      updatedByUid: USER_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Non-admin & unverified-email users cannot write apps, categories, metadata, or admins", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("apps").doc("existing_app").set(validAppPayload(ADMIN_UID));
  });

  const otherUserDb = testEnv
    .authenticatedContext(USER_UID, { email: "user@example.com", email_verified: true })
    .firestore();

  await assertFails(
    otherUserDb.collection("apps").doc("user_app").set(validAppPayload(USER_UID))
  );
  await assertFails(
    otherUserDb.collection("apps").doc("existing_app").update({
      name: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(otherUserDb.collection("apps").doc("existing_app").delete());
  await assertFails(
    otherUserDb.collection("categories").doc("cat_bad").set(validCategoryPayload(USER_UID))
  );
  await assertFails(
    otherUserDb.collection("admins").doc(USER_UID).set({
      email: "user@example.com",
      addedByUid: USER_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Unverified email matching admin email must ALSO be denied
  const unverifiedSpoofDb = testEnv
    .authenticatedContext(USER_UID, { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  await assertFails(
    unverifiedSpoofDb.collection("apps").doc("spoof_app").set(validAppPayload(USER_UID))
  );
});

test("Verified bootstrapped admin can create, partially update, and delete apps, categories, metadata, and promoted admins", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Create app with full fields
  await assertSucceeds(
    adminDb.collection("apps").doc("tibro_cam_pro").set(validAppPayload(ADMIN_UID))
  );

  // Create app omitting optional logoUrl & apkDownloadUrl (mirrors Kotlin .filterValues { it != null })
  const minimalApp = validAppPayload(ADMIN_UID, { demoEntry: true });
  delete minimalApp.logoUrl;
  delete minimalApp.apkDownloadUrl;
  await assertSucceeds(adminDb.collection("apps").doc("tibro_demo_app").set(minimalApp));

  // Partial update on app (only mutable fields + updatedAt)
  await assertSucceeds(
    adminDb.collection("apps").doc("tibro_cam_pro").update({
      version: "v2.5.0",
      apkDownloadUrl: "https://downloads.example.com/apk/tibro-cam-v2.5.0.apk",
      demoEntry: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Category CRUD
  await assertSucceeds(
    adminDb.collection("categories").doc("tools").set(validCategoryPayload(ADMIN_UID))
  );
  await assertSucceeds(
    adminDb.collection("categories").doc("tools").update({
      tagline: "Updated utilities description.",
      sortOrder: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Catalog state update
  await assertSucceeds(
    adminDb.collection("metadata").doc("catalog_state").set({
      seeded: true,
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Promote another admin and verify promoted admin has write permissions
  await assertSucceeds(
    adminDb.collection("admins").doc(PROMOTED_ADMIN_UID).set({
      email: "co.admin@tibrotech.com",
      displayName: "Co Admin",
      addedByUid: ADMIN_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );

  const promotedDb = testEnv
    .authenticatedContext(PROMOTED_ADMIN_UID, {
      email: "co.admin@tibrotech.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(
    promotedDb.collection("apps").doc("promoted_app").set(validAppPayload(PROMOTED_ADMIN_UID))
  );

  // Delete demo app and category
  await assertSucceeds(adminDb.collection("apps").doc("tibro_demo_app").delete());
  await assertSucceeds(adminDb.collection("categories").doc("tools").delete());
});

test("Validation guards reject invalid IDs, @DocumentId injection, bad URLs, immutable changes, and future timestamps", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    adminDb.collection("apps").doc("valid_app").set(validAppPayload(ADMIN_UID))
  );

  // @DocumentId `id` inside payload must be rejected
  await assertFails(
    adminDb.collection("apps").doc("bad_id_field").set(
      validAppPayload(ADMIN_UID, { id: "bad_id_field" })
    )
  );

  // Invalid doc ID characters
  await assertFails(
    adminDb.collection("apps").doc("invalid id!").set(validAppPayload(ADMIN_UID))
  );

  // Dangerous javascript: URL in apkDownloadUrl or logoUrl must be rejected
  await assertFails(
    adminDb.collection("apps").doc("xss_apk").set(
      validAppPayload(ADMIN_UID, { apkDownloadUrl: "javascript:alert(1)" })
    )
  );
  await assertFails(
    adminDb.collection("apps").doc("xss_logo").set(
      validAppPayload(ADMIN_UID, { logoUrl: "data:text/html,<script>alert(1)</script>" })
    )
  );

  // Invalid hex color
  await assertFails(
    adminDb.collection("apps").doc("bad_color").set(
      validAppPayload(ADMIN_UID, { accentColorHex: "neon-green" })
    )
  );

  // Future timestamp (> request.time)
  await assertFails(
    adminDb.collection("apps").doc("future_app").set(
      validAppPayload(ADMIN_UID, {
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
    )
  );

  // Mutating immutable createdAt or createdByUid on update
  await assertFails(
    adminDb.collection("apps").doc("valid_app").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    adminDb.collection("apps").doc("valid_app").update({
      createdByUid: "other_uid",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Rating out of bounds
  await assertFails(
    adminDb.collection("apps").doc("bad_rating").set(
      validAppPayload(ADMIN_UID, { rating: 5.5 })
    )
  );
});
