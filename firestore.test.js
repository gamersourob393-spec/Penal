const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "gamersourob393@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function sampleGamePayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    title: "Sky: Children of the Light",
    developer: "thatgamecompany",
    categoryId: "adventure",
    categoryName: "ADVENTURE",
    platform: "ANDROID",
    status: "LIVE",
    featuredBadge: "HOT",
    rating: 4.7,
    downloadsLabel: "50M+",
    summary: "Soar across luminous kingdoms in a peaceful social adventure.",
    highlights: ["Co-op exploration", "Official Google Play release"],
    officialUrl: "https://play.google.com/store/apps/details?id=com.tgc.sky.android",
    artworkKey: "sky",
    accentIndex: 1,
    screenshotKeys: ["sky", "banner_arena"],
    visibility: "PUBLIC",
    createdBy: uid,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

test("Unauthenticated users are blocked from all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("games").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("categories").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("banners").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("announcements").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
});

test("User profile isolation and schema enforcement", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "AlicePlayer",
      email: "alice@example.com",
      avatarKey: "bolt",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Ghost field / role self-assignment must fail
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid partial update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "AlicePro",
      bio: "Loves indie RPGs",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or modify Alice's PII profile
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: new Date(Date.now() - 500) }));
});

test("Favorites subcollection is isolated per owner", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("favorites").doc("game_sky").set({
      gameId: "game_sky",
      title: "Sky: Children of the Light",
      categoryId: "adventure",
      artworkKey: "sky",
      createdAt: past,
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("favorites").doc("game_sky").delete());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("favorites").doc("game_sky").delete());
});

test("Only verified admin can create/update/delete games; spoofed email is rejected", async () => {
  const verifiedAdmin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofedAdmin = testEnv.authenticatedContext("spoof_99", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const regularUser = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();

  await assertFails(spoofedAdmin.collection("games").doc("sky_1").set(sampleGamePayload("spoof_99")));
  await assertFails(regularUser.collection("games").doc("sky_1").set(sampleGamePayload(ALICE_UID)));

  // Reject non-HTTPS download URL even for admin
  await assertFails(
    verifiedAdmin.collection("games").doc("sky_bad").set(sampleGamePayload(ADMIN_UID, { officialUrl: "http://example.com/apk" }))
  );

  await assertSucceeds(verifiedAdmin.collection("games").doc("sky_1").set(sampleGamePayload(ADMIN_UID)));

  // Public filtered list succeeds for regular user; unfiltered fails
  await assertSucceeds(regularUser.collection("games").where("visibility", "==", "PUBLIC").get());
  await assertFails(regularUser.collection("games").get());

  // Regular user cannot edit or delete
  await assertFails(regularUser.collection("games").doc("sky_1").update({ title: "Edited", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(regularUser.collection("games").doc("sky_1").delete());

  // Admin can update mutable fields preserving createdAt & createdBy
  await assertSucceeds(
    verifiedAdmin.collection("games").doc("sky_1").update({
      title: "Sky: Updated Edition",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Categories, banners, and announcements enforce admin writes and filtered reads", async () => {
  const admin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const user = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    admin.collection("categories").doc("action").set({
      name: "ACTION",
      accentKey: "emerald",
      sortOrder: 1,
      visibility: "PUBLIC",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("banners").doc("hero_1").set({
      title: "Summer Esports Hub",
      subtitle: "Verified Android releases & live events",
      badgeText: "FEATURED",
      ctaLabel: "EXPLORE",
      artworkKey: "banner_arena",
      sortOrder: 0,
      visibility: "PUBLIC",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("announcements").doc("ann_1").set({
      title: "Welcome to VoltHub",
      body: "Official games directory is live with real-time updates.",
      tag: "INFO",
      visibility: "PUBLIC",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(user.collection("categories").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(user.collection("banners").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(user.collection("announcements").where("visibility", "==", "PUBLIC").get());
  await assertFails(user.collection("announcements").doc("ann_1").delete());

  // User read receipts
  await assertSucceeds(
    user.collection("users").doc(ALICE_UID).collection("readNotifications").doc("ann_1").set({
      announcementId: "ann_1",
      readAt: past,
    })
  );
});
