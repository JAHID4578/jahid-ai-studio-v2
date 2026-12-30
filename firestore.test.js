const { describe, it, before, after, beforeEach } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0855796872';
const DATABASE_ID = 'ai-studio-android-jahidais-887ce2d4-e27b-4f09-9cf4-6b699767905e';
const ADMIN_EMAIL = 'mdjahid866372@gmail.com';
const RULES = fs.readFileSync('firestore.rules', 'utf8');

let testEnv;

function nowDate() {
  return new Date(Date.now() - 1000);
}

function validPrompt(overrides = {}) {
  const ts = nowDate();
  return {
    title: 'Midnight Rim Portrait',
    promptText: 'Keep the exact facial identity and apply violet studio rim lighting.',
    audience: 'boys',
    categoryId: 'cinematic_portrait',
    categoryLabel: 'Cinematic Portrait',
    language: 'bn',
    aspectRatio: '3:4',
    recommendedTool: 'portrait_relight',
    imageUrl: 'https://example.com/prompt.jpg',
    accentStyleIndex: 0,
    keywords: ['boy', 'portrait', 'violet'],
    sortOrder: 1,
    published: true,
    featured: false,
    popular: true,
    createdBy: 'admin-uid',
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validSocialLink(overrides = {}) {
  const ts = nowDate();
  return {
    platform: 'youtube',
    label: 'YouTube Channel',
    url: 'https://youtube.com/@jahideditor',
    enabled: true,
    sortOrder: 1,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validDeveloperProfile(overrides = {}) {
  return {
    name: 'JAHID EDITOR',
    title: 'App Developer & AI Creator',
    photoUrl: 'https://example.com/dev.jpg',
    bio: 'Creator of Jahid AI Studio.',
    appDescription: 'Futuristic Black & Purple AI photo studio.',
    updatedBy: 'admin-uid',
    updatedAt: nowDate(),
    ...overrides,
  };
}

function validSettings(overrides = {}) {
  return {
    appName: 'Jahid AI Studio',
    appLogoUrl: '',
    appVersionDisplay: 'v1.0',
    appTagline: 'AI PHOTO STUDIO',
    defaultLanguage: 'bn',
    allowUserLanguageSwitch: true,
    fontStyle: 'hind_siliguri',
    fontScale: 1.05,
    homeHeading: 'Featured Edits',
    homeSubtitle: 'Studio tools',
    promptsHubTitle: 'Prompt Library',
    promptsHubSubtitle: 'EN + BN',
    boysSectionTitle: 'BOYS PROMPTS',
    girlsSectionTitle: 'GIRLS PROMPTS',
    maintenanceMode: false,
    maintenanceMessage: '',
    announcementEnabled: false,
    announcementText: '',
    featuredSectionEnabled: true,
    supportInfo: '@jahidsupport',
    privacyPolicyUrl: 'https://example.com/privacy',
    privacyPolicyText: 'Your preferences stay private.',
    aboutAppText: 'Built for mobile AI creators.',
    toolBgRemoverEnabled: true,
    toolPhotoEnhancerEnabled: true,
    toolBgChangerEnabled: true,
    toolStyleEditorEnabled: true,
    updatedBy: 'admin-uid',
    updatedAt: nowDate(),
    ...overrides,
  };
}

function validAdConfig(overrides = {}) {
  return {
    liveAdsEnabled: false,
    adsMasterEnabled: true,
    adsInMaintenanceMode: false,
    bannerEnabled: true,
    nativeEnabled: true,
    interstitialEnabled: true,
    rewardedEnabled: true,
    bannerOnHome: true,
    bannerOnPrompts: true,
    nativeOnHome: true,
    nativeInPromptsGallery: true,
    interstitialOnGalleryOpen: true,
    interstitialOnProjectSave: true,
    interstitialCooldownSeconds: 90,
    interstitialMaxPerSession: 4,
    interstitialEveryNActions: 3,
    nativeEveryNItems: 6,
    admobAppId: '',
    bannerAdUnitId: 'ca-app-pub-3940256099942544/9214589741',
    nativeAdUnitId: '',
    interstitialAdUnitId: '',
    rewardedAdUnitId: '',
    updatedBy: 'admin-uid',
    updatedAt: nowDate(),
    ...overrides,
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: RULES,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

describe('JAHID AI STUDIO Firestore Security Rules', () => {
  it('denies unauthenticated reads and writes across all collections', async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    await assertFails(anonDb.collection('prompts').doc('p1').get());
    await assertFails(anonDb.collection('categories').doc('c1').get());
    await assertFails(anonDb.collection('socialLinks').doc('s1').get());
    await assertFails(anonDb.collection('developerProfile').doc('main').get());
    await assertFails(anonDb.collection('appSettings').doc('main').get());
    await assertFails(anonDb.collection('admin_activity_logs').doc('l1').get());
    await assertFails(anonDb.collection('prompts').doc('p1').set(validPrompt()));
  });

  it('allows active users to read published prompts/enabled links/settings only', async () => {
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore(DATABASE_ID);
      await db.collection('prompts').doc('pub_1').set(validPrompt({ published: true }));
      await db.collection('prompts').doc('draft_1').set(validPrompt({ published: false }));
      await db.collection('socialLinks').doc('yt_on').set(validSocialLink({ enabled: true }));
      await db.collection('socialLinks').doc('yt_off').set(validSocialLink({ enabled: false }));
      await db.collection('developerProfile').doc('main').set(validDeveloperProfile());
      await db.collection('appSettings').doc('main').set(validSettings());
    });

    const userDb = testEnv
      .authenticatedContext('user-1', { email: 'user1@example.com', email_verified: true })
      .firestore(DATABASE_ID);

    await assertSucceeds(userDb.collection('prompts').doc('pub_1').get());
    await assertSucceeds(userDb.collection('prompts').where('published', '==', true).get());
    await assertFails(userDb.collection('prompts').doc('draft_1').get());
    await assertFails(userDb.collection('prompts').get());
    await assertFails(userDb.collection('prompts').doc('new_1').set(validPrompt()));

    await assertSucceeds(userDb.collection('socialLinks').where('enabled', '==', true).get());
    await assertFails(userDb.collection('socialLinks').doc('yt_off').get());
    await assertFails(userDb.collection('socialLinks').doc('yt_on').delete());

    await assertSucceeds(userDb.collection('developerProfile').doc('main').get());
    await assertFails(userDb.collection('developerProfile').doc('main').update({ name: 'hacked' }));

    await assertSucceeds(userDb.collection('appSettings').doc('main').get());
    await assertFails(userDb.collection('appSettings').doc('main').set(validSettings()));
  });

  it('denies BLOCKED users from protected collections at backend while letting them read own status', async () => {
    const ts = nowDate();
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore(DATABASE_ID);
      await db.collection('users').doc('blocked-u').set({
        uid: 'blocked-u',
        email: 'blocked@example.com',
        displayName: 'Blocked User',
        photoUrl: '',
        role: 'user',
        active: false,
        blocked: true,
        blockReason: 'Policy violation',
        createdAt: ts,
        lastSeenAt: ts,
        updatedAt: ts,
      });
      await db.collection('prompts').doc('pub_1').set(validPrompt({ published: true }));
      await db.collection('categories').doc('cat_1').set({
        label: 'Cinematic',
        audience: 'both',
        sortOrder: 1,
        enabled: true,
        createdAt: ts,
        updatedAt: ts,
      });
      await db.collection('socialLinks').doc('yt').set(validSocialLink({ enabled: true }));
      await db.collection('developerProfile').doc('main').set(validDeveloperProfile());
      await db.collection('appSettings').doc('main').set(validSettings());
      await db.collection('banners').doc('b1').set({
        title: 'Banner',
        imageUrl: '',
        sortOrder: 0,
        active: true,
        createdAt: ts,
        updatedAt: ts,
      });
      await db.collection('announcements').doc('a1').set({
        title: 'Notice',
        message: 'Hello',
        severity: 'info',
        active: true,
        createdAt: ts,
        updatedAt: ts,
      });
    });

    const blockedDb = testEnv
      .authenticatedContext('blocked-u', { email: 'blocked@example.com', email_verified: true })
      .firestore(DATABASE_ID);

    // Can still read own user status so the Android app locks UI with reason
    await assertSucceeds(blockedDb.collection('users').doc('blocked-u').get());

    // Cannot self-unblock or update own profile
    await assertFails(
      blockedDb.collection('users').doc('blocked-u').update({
        blocked: false,
        active: true,
        updatedAt: nowDate(),
      })
    );
    await assertFails(
      blockedDb.collection('users').doc('blocked-u').update({
        displayName: 'Trying',
        updatedAt: nowDate(),
      })
    );

    // DENIED on every protected collection
    await assertFails(blockedDb.collection('prompts').doc('pub_1').get());
    await assertFails(blockedDb.collection('prompts').where('published', '==', true).get());
    await assertFails(blockedDb.collection('categories').where('enabled', '==', true).get());
    await assertFails(blockedDb.collection('socialLinks').where('enabled', '==', true).get());
    await assertFails(blockedDb.collection('developerProfile').doc('main').get());
    await assertFails(blockedDb.collection('appSettings').doc('main').get());
    await assertFails(blockedDb.collection('banners').where('active', '==', true).get());
    await assertFails(blockedDb.collection('announcements').where('active', '==', true).get());

    // Admin unblocks user -> access restored immediately
    const adminDb = testEnv
      .authenticatedContext('admin-uid', { email: ADMIN_EMAIL, email_verified: true })
      .firestore(DATABASE_ID);
    await assertSucceeds(
      adminDb.collection('users').doc('blocked-u').update({
        blocked: false,
        active: true,
        blockReason: '',
        updatedAt: nowDate(),
      })
    );
    await assertSucceeds(blockedDb.collection('prompts').doc('pub_1').get());
    await assertSucceeds(blockedDb.collection('appSettings').doc('main').get());
  });

  it('prevents spoofed unverified admin email from gaining admin rights', async () => {
    const spoofedDb = testEnv
      .authenticatedContext('spoof-uid', { email: ADMIN_EMAIL, email_verified: false })
      .firestore(DATABASE_ID);

    await assertFails(spoofedDb.collection('prompts').doc('p_spoof').set(validPrompt()));
    await assertFails(spoofedDb.collection('appSettings').doc('main').set(validSettings()));
    await assertFails(spoofedDb.collection('socialLinks').doc('s1').set(validSocialLink()));
    await assertFails(spoofedDb.collection('developerProfile').doc('main').set(validDeveloperProfile()));
    await assertFails(spoofedDb.collection('admin_activity_logs').get());
  });

  it('allows verified bootstrap admin full CRUD and rejects invalid schemas', async () => {
    const adminDb = testEnv
      .authenticatedContext('admin-uid', { email: ADMIN_EMAIL, email_verified: true })
      .firestore(DATABASE_ID);

    await assertSucceeds(adminDb.collection('prompts').doc('p_valid').set(validPrompt()));
    await assertSucceeds(adminDb.collection('socialLinks').doc('s_valid').set(validSocialLink()));
    await assertSucceeds(adminDb.collection('developerProfile').doc('main').set(validDeveloperProfile()));
    await assertSucceeds(adminDb.collection('appSettings').doc('main').set(validSettings()));

    // Reject javascript: URL
    await assertFails(
      adminDb.collection('prompts').doc('p_bad_url').set(validPrompt({ imageUrl: 'javascript:alert(1)' }))
    );

    // Reject invalid font enum
    await assertFails(
      adminDb.collection('appSettings').doc('main').set(validSettings({ fontStyle: 'comic_sans' }))
    );

    // Reject out-of-range fontScale
    await assertFails(
      adminDb.collection('appSettings').doc('main').set(validSettings({ fontScale: 2.5 }))
    );

    // Reject invalid language enum
    await assertFails(
      adminDb.collection('appSettings').doc('main').set(validSettings({ defaultLanguage: 'fr' }))
    );
  });

  it('protects admins collection and supports active admin document RBAC', async () => {
    const bootDb = testEnv
      .authenticatedContext('boot-admin', { email: ADMIN_EMAIL, email_verified: true })
      .firestore(DATABASE_ID);

    const ts = nowDate();
    await assertSucceeds(
      bootDb.collection('admins').doc('delegate-admin').set({
        uid: 'delegate-admin',
        email: 'delegate@example.com',
        displayName: 'Delegate Admin',
        role: 'admin',
        active: true,
        createdAt: ts,
        updatedAt: ts,
      })
    );

    const delegateDb = testEnv
      .authenticatedContext('delegate-admin', { email: 'delegate@example.com', email_verified: true })
      .firestore(DATABASE_ID);

    await assertSucceeds(delegateDb.collection('appSettings').doc('main').set(validSettings()));
    await assertSucceeds(delegateDb.collection('socialLinks').doc('fb').set(validSocialLink({ platform: 'facebook', label: 'Facebook' })));

    // Admin cannot delete own admin doc
    await assertFails(delegateDb.collection('admins').doc('delegate-admin').delete());
  });

  it('prevents users from self-escalating role or self-blocking on create', async () => {
    const userDb = testEnv
      .authenticatedContext('u1', { email: 'u1@example.com', email_verified: true })
      .firestore(DATABASE_ID);
    const ts = nowDate();

    await assertFails(
      userDb.collection('users').doc('u1').set({
        uid: 'u1',
        email: 'u1@example.com',
        displayName: 'User One',
        photoUrl: '',
        role: 'admin',
        active: true,
        blocked: false,
        createdAt: ts,
        updatedAt: ts,
      })
    );

    await assertSucceeds(
      userDb.collection('users').doc('u1').set({
        uid: 'u1',
        email: 'u1@example.com',
        displayName: 'User One',
        photoUrl: '',
        role: 'user',
        active: true,
        blocked: false,
        blockReason: '',
        createdAt: ts,
        lastSeenAt: ts,
        updatedAt: ts,
      })
    );

    await assertSucceeds(
      userDb.collection('users').doc('u1').update({
        displayName: 'User One Updated',
        updatedAt: nowDate(),
      })
    );

    await assertFails(
      userDb.collection('users').doc('u1').update({
        blocked: true,
        updatedAt: nowDate(),
      })
    );
  });

  it('enforces immutable append-only admin_activity_logs', async () => {
    const adminDb = testEnv
      .authenticatedContext('admin-uid', { email: ADMIN_EMAIL, email_verified: true })
      .firestore(DATABASE_ID);
    const ts = nowDate();

    await assertSucceeds(
      adminDb.collection('admin_activity_logs').doc('log_1').set({
        actorUid: 'admin-uid',
        actorEmail: ADMIN_EMAIL,
        action: 'prompt_created',
        targetType: 'prompt',
        targetId: 'p1',
        summary: 'Created Midnight Rim Portrait',
        createdAt: ts,
      })
    );

    await assertFails(
      adminDb.collection('admin_activity_logs').doc('log_1').update({ summary: 'tampered' })
    );
    await assertFails(adminDb.collection('admin_activity_logs').doc('log_1').delete());
  });

  it('enforces RBAC, blocked-user denial, regex, and range limits on adConfig/main', async () => {
    const ts = nowDate();
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      const db = ctx.firestore(DATABASE_ID);
      await db.collection('adConfig').doc('main').set(validAdConfig());
      await db.collection('users').doc('blocked-ad-u').set({
        uid: 'blocked-ad-u',
        email: 'blocked-ad@example.com',
        role: 'user',
        active: false,
        blocked: true,
        blockReason: 'Blocked',
        createdAt: ts,
        updatedAt: ts,
      });
    });

    const anonDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
    const userDb = testEnv
      .authenticatedContext('active-u', { email: 'active@example.com', email_verified: true })
      .firestore(DATABASE_ID);
    const blockedDb = testEnv
      .authenticatedContext('blocked-ad-u', { email: 'blocked-ad@example.com', email_verified: true })
      .firestore(DATABASE_ID);
    const adminDb = testEnv
      .authenticatedContext('admin-uid', { email: ADMIN_EMAIL, email_verified: true })
      .firestore(DATABASE_ID);

    // Unauth & blocked denied; active user read-only on main
    await assertFails(anonDb.collection('adConfig').doc('main').get());
    await assertFails(blockedDb.collection('adConfig').doc('main').get());
    await assertSucceeds(userDb.collection('adConfig').doc('main').get());
    await assertFails(userDb.collection('adConfig').get());
    await assertFails(userDb.collection('adConfig').doc('main').set(validAdConfig()));

    // Admin valid write succeeds
    await assertSucceeds(adminDb.collection('adConfig').doc('main').set(validAdConfig({ interstitialCooldownSeconds: 120 })));

    // Admin invalid Ad Unit ID regex & out-of-range caps rejected
    await assertFails(
      adminDb.collection('adConfig').doc('main').set(validAdConfig({ bannerAdUnitId: 'not-a-valid-id' }))
    );
    await assertFails(
      adminDb.collection('adConfig').doc('main').set(validAdConfig({ admobAppId: 'ca-app-pub-123~456' }))
    );
    await assertFails(
      adminDb.collection('adConfig').doc('main').set(validAdConfig({ interstitialCooldownSeconds: 5 }))
    );
    await assertFails(
      adminDb.collection('adConfig').doc('main').set(validAdConfig({ interstitialMaxPerSession: 50 }))
    );
    await assertFails(adminDb.collection('adConfig').doc('main').delete());
  });
});
