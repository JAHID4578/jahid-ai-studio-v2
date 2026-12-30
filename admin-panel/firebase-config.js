export const FIREBASE_CONFIG = {
  apiKey: "AIzaSyB8W8q_0z5_OGuzMm-J7VqewgekPngmTuo",
  authDomain: "gen-lang-client-0855796872.firebaseapp.com",
  projectId: "gen-lang-client-0855796872",
  storageBucket: "gen-lang-client-0855796872.firebasestorage.app",
  messagingSenderId: "699561986587",
  appId: "1:699561986587:android:dc3f1682ed725f2f1046be",
};

export const FIRESTORE_DATABASE_ID =
  "ai-studio-android-jahidais-887ce2d4-e27b-4f09-9cf4-6b699767905e";

// Verified bootstrap administrator email (must also have emailVerified === true in Firebase Auth)
export const BOOTSTRAP_ADMIN_EMAIL = "mdjahid866372@gmail.com";

export const DEFAULT_APP_SETTINGS = {
  appName: "Jahid AI Studio",
  appLogoUrl: "",
  appVersionDisplay: "v1.0",
  appTagline: "AI PHOTO STUDIO",
  defaultLanguage: "en",
  allowUserLanguageSwitch: true,
  fontStyle: "space_grotesk",
  fontScale: 1.0,
  homeHeading: "",
  homeSubtitle: "",
  promptsHubTitle: "",
  promptsHubSubtitle: "",
  boysSectionTitle: "",
  girlsSectionTitle: "",
  maintenanceMode: false,
  maintenanceMessage: "",
  announcementEnabled: false,
  announcementText: "",
  featuredSectionEnabled: true,
  supportInfo: "",
  privacyPolicyUrl: "",
  privacyPolicyText: "",
  aboutAppText: "",
  toolBgRemoverEnabled: true,
  toolPhotoEnhancerEnabled: true,
  toolBgChangerEnabled: true,
  toolStyleEditorEnabled: true,
};

export const DEFAULT_DEVELOPER_PROFILE = {
  name: "JAHID EDITOR",
  title: "App Developer & AI Creator",
  photoUrl: "",
  bio: "JAHID EDITOR builds modern AI photo editing experiences and curated prompt libraries designed for creators who want studio-quality portraits on mobile.",
  appDescription:
    "JAHID AI STUDIO brings together a refined Black & Purple creative workspace, Boys & Girls prompt galleries with full-screen previews, quick ChatGPT / Gemini / Download actions, and real-time cloud updates.",
};

export const DEFAULT_SOCIAL_LINKS = [
  { id: "youtube", platform: "youtube", label: "YouTube Channel", url: "", enabled: true, sortOrder: 1 },
  { id: "facebook", platform: "facebook", label: "Facebook", url: "", enabled: true, sortOrder: 2 },
  { id: "tiktok", platform: "tiktok", label: "TikTok", url: "", enabled: true, sortOrder: 3 },
  { id: "telegram_channel", platform: "telegram_channel", label: "Telegram Channel", url: "", enabled: true, sortOrder: 4 },
  { id: "telegram_support", platform: "telegram_support", label: "Telegram Support", url: "", enabled: true, sortOrder: 5 },
];

export const FONT_OPTIONS = [
  { value: "space_grotesk", label: "Space Grotesk (Studio Default)", css: '"Space Grotesk", sans-serif' },
  { value: "outfit", label: "Outfit (Modern Geometric)", css: '"Outfit", sans-serif' },
  { value: "plus_jakarta_sans", label: "Plus Jakarta Sans (Clean UI)", css: '"Plus Jakarta Sans", sans-serif' },
  { value: "hind_siliguri", label: "Hind Siliguri (বাংলা + English)", css: '"Hind Siliguri", sans-serif' },
  { value: "noto_sans_bengali", label: "Noto Sans Bengali (বাংলা Crisp)", css: '"Noto Sans Bengali", sans-serif' },
];

export const DEFAULT_AD_CONFIG = {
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
  admobAppId: "",
  bannerAdUnitId: "",
  nativeAdUnitId: "",
  interstitialAdUnitId: "",
  rewardedAdUnitId: "",
};
