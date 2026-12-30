import { initializeApp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signOut,
} from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import {
  deleteDoc,
  doc,
  getDoc,
  getFirestore,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  updateDoc,
  collection,
} from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";
import {
  getDownloadURL,
  getStorage,
  ref as storageRef,
  uploadBytes,
} from "https://www.gstatic.com/firebasejs/11.1.0/firebase-storage.js";
import {
  BOOTSTRAP_ADMIN_EMAIL,
  DEFAULT_AD_CONFIG,
  DEFAULT_APP_SETTINGS,
  DEFAULT_DEVELOPER_PROFILE,
  DEFAULT_SOCIAL_LINKS,
  FIREBASE_CONFIG,
  FIRESTORE_DATABASE_ID,
  FONT_OPTIONS,
} from "./firebase-config.js";
import {
  buildBarChartSvg,
  clear,
  createSvgIcon,
  el,
  formatTimestamp,
  openModal,
  requireSafeUrlOrEmpty,
  showToast,
  slugifyId,
} from "./utils.js";

const app = initializeApp(FIREBASE_CONFIG);
const auth = getAuth(app);
const db = getFirestore(app, FIRESTORE_DATABASE_ID);
const storage = getStorage(app);

const MENU_ITEMS = [
  { id: "dashboard", label: "Dashboard", icon: "M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z" },
  { id: "prompts", label: "Prompt Management", icon: "M4 6h16M4 12h16M4 18h10" },
  { id: "boys", label: "Boys Prompts", icon: "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zm-7 9a7 7 0 0 1 14 0" },
  { id: "girls", label: "Girls Prompts", icon: "M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zm-6 9c0-4 2.5-7 6-7s6 3 6 7" },
  { id: "categories", label: "Categories", icon: "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z" },
  { id: "users", label: "Users", icon: "M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2M9 7a4 4 0 1 0 0 8 4 4 0 0 0 0-8zM23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" },
  { id: "social_links", label: "Social Links", icon: "M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71" },
  { id: "developer", label: "Developer Profile", icon: "M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z" },
  { id: "language_fonts", label: "Language & Fonts", icon: "M5 8l6 6M4 14l6-6 2-3M2 5h12M7 2h1M22 22l-5-10-5 10M14 18h6" },
  { id: "ai_tools", label: "AI Tools", icon: "M12 2l2.4 7.4H22l-6.2 4.5 2.4 7.4L12 16.8 5.8 21.3l2.4-7.4L2 9.4h7.6z" },
  { id: "home_page", label: "Home Page", icon: "M3 9.5L12 3l9 6.5V20a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1z" },
  { id: "admob", label: "AdMob & Ads", icon: "M4 5h16v14H4zM8 9h8M8 13h5M8 16h3" },
  { id: "settings", label: "App Settings", icon: "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zm7.4-3a7.4 7.4 0 0 0-.1-1l2-1.6-2-3.4-2.4 1a7.3 7.3 0 0 0-1.7-1L15 2h-6l-.2 2.4a7.3 7.3 0 0 0-1.7 1l-2.4-1-2 3.4 2 1.6a7.4 7.4 0 0 0 0 2l-2 1.6 2 3.4 2.4-1a7.3 7.3 0 0 0 1.7 1L9 22h6l.2-2.4a7.3 7.3 0 0 0 1.7-1l2.4 1 2-3.4-2-1.6c.1-.3.1-.7.1-1z" },
  { id: "activity", label: "Admin Activity", icon: "M12 8v4l3 3M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z" },
];

const DEFAULT_CATEGORIES = [
  { id: "cinematic_portrait", label: "Cinematic Portrait", audience: "both", sortOrder: 1 },
  { id: "traditional_look", label: "Traditional Look", audience: "both", sortOrder: 2 },
  { id: "casual_style", label: "Casual Style", audience: "both", sortOrder: 3 },
  { id: "wedding", label: "Wedding", audience: "both", sortOrder: 4 },
  { id: "nature", label: "Nature", audience: "both", sortOrder: 5 },
  { id: "dslr_photography", label: "DSLR Photography", audience: "both", sortOrder: 6 },
  { id: "couple_portrait", label: "Couple Portrait", audience: "both", sortOrder: 7 },
  { id: "festival_look", label: "Festival Look", audience: "both", sortOrder: 8 },
];

const PLATFORM_LABELS = {
  youtube: "YouTube Channel",
  facebook: "Facebook",
  tiktok: "TikTok",
  telegram_channel: "Telegram Channel",
  telegram_support: "Telegram Support",
  custom: "Custom Link",
};

const state = {
  user: null,
  activeRoute: "dashboard",
  prompts: [],
  categories: [],
  socialLinks: [],
  developerProfile: { ...DEFAULT_DEVELOPER_PROFILE },
  users: [],
  banners: [],
  announcements: [],
  logs: [],
  settings: { ...DEFAULT_APP_SETTINGS },
  adConfig: { ...DEFAULT_AD_CONFIG },
  promptSearch: "",
  promptCategoryFilter: "all",
  promptStatusFilter: "all",
  userSearch: "",
  userStatusFilter: "all", // "all" | "active" | "blocked"
  unsubs: [],
};

const loginScreen = document.getElementById("login-screen");
const deniedScreen = document.getElementById("denied-screen");
const appShell = document.getElementById("app-shell");
const loginError = document.getElementById("login-error");
const sidebar = document.getElementById("sidebar");
const sidebarOverlay = document.getElementById("sidebar-overlay");
const sidebarNav = document.getElementById("sidebar-nav");
const content = document.getElementById("content");
const pageTitle = document.getElementById("page-title");
const appStatusPill = document.getElementById("app-status-pill");
const adminAvatar = document.getElementById("admin-avatar");
const adminEmailText = document.getElementById("admin-email-text");

function toggleSidebar(force) {
  const open = typeof force === "boolean" ? force : !sidebar.classList.contains("open");
  sidebar.classList.toggle("open", open);
  sidebarOverlay.classList.toggle("open", open);
}

function stopListeners() {
  state.unsubs.forEach((fn) => fn());
  state.unsubs = [];
}

function isUserBlocked(u) {
  return u.blocked === true || u.active === false;
}

function sortPromptsList(list) {
  return [...list].sort((a, b) => {
    const orderA = Number.isFinite(a.sortOrder) ? a.sortOrder : 0;
    const orderB = Number.isFinite(b.sortOrder) ? b.sortOrder : 0;
    if (orderA !== orderB) return orderA - orderB;
    const secA = a.updatedAt?.seconds ?? Number.MAX_SAFE_INTEGER;
    const secB = b.updatedAt?.seconds ?? Number.MAX_SAFE_INTEGER;
    return secB - secA;
  });
}

async function isAuthorizedAdmin(user) {
  if (!user) return false;
  if (
    user.email &&
    user.email.toLowerCase() === BOOTSTRAP_ADMIN_EMAIL.toLowerCase() &&
    user.emailVerified
  ) {
    return true;
  }
  try {
    const snap = await getDoc(doc(db, "admins", user.uid));
    return snap.exists() && snap.data().active === true;
  } catch {
    return false;
  }
}

async function logActivity(action, targetType, targetId, summary) {
  if (!state.user) return;
  try {
    const logId = slugifyId(action, "log");
    await setDoc(doc(db, "admin_activity_logs", logId), {
      actorUid: state.user.uid,
      actorEmail: state.user.email || "admin",
      action: action.slice(0, 80),
      targetType: targetType.slice(0, 60),
      targetId: String(targetId || "").slice(0, 128),
      summary: summary.slice(0, 500),
      createdAt: serverTimestamp(),
    });
  } catch (err) {
    console.error("Failed to record activity log:", err);
  }
}

function safeReRenderFromListener() {
  // Never destroy focus while the admin is actively typing in a form/search field
  const active = document.activeElement;
  if (active && content.contains(active) && ["INPUT", "TEXTAREA", "SELECT"].includes(active.tagName)) {
    const tableSlot = document.getElementById("prompts-table-slot");
    if (tableSlot && ["prompts", "boys", "girls"].includes(state.activeRoute)) {
      const forced = state.activeRoute === "boys" ? "boys" : state.activeRoute === "girls" ? "girls" : null;
      clear(tableSlot);
      tableSlot.appendChild(buildPromptsTable(forced));
      return;
    }
    const usersSlot = document.getElementById("users-table-slot");
    if (usersSlot && state.activeRoute === "users") {
      clear(usersSlot);
      usersSlot.appendChild(buildUsersTable());
      return;
    }
    return;
  }
  render();
}

function startListeners() {
  stopListeners();

  state.unsubs.push(
    onSnapshot(
      collection(db, "prompts"),
      (snap) => {
        state.prompts = sortPromptsList(snap.docs.map((d) => ({ id: d.id, ...d.data() })));
        safeReRenderFromListener();
      },
      (err) => showToast(`Prompts listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "categories"),
      (snap) => {
        state.categories = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
        safeReRenderFromListener();
      },
      (err) => showToast(`Categories listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "socialLinks"),
      (snap) => {
        state.socialLinks = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
        safeReRenderFromListener();
      },
      (err) => showToast(`Social links listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      doc(db, "developerProfile", "main"),
      (snap) => {
        state.developerProfile = snap.exists()
          ? { ...DEFAULT_DEVELOPER_PROFILE, ...snap.data() }
          : { ...DEFAULT_DEVELOPER_PROFILE };
        safeReRenderFromListener();
      },
      (err) => showToast(`Developer profile listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "users"),
      (snap) => {
        state.users = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (b.lastSeenAt?.seconds || 0) - (a.lastSeenAt?.seconds || 0));
        safeReRenderFromListener();
      },
      (err) => showToast(`Users listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "banners"),
      (snap) => {
        state.banners = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
        safeReRenderFromListener();
      },
      (err) => showToast(`Banners listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      collection(db, "announcements"),
      (snap) => {
        state.announcements = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => (b.updatedAt?.seconds || 0) - (a.updatedAt?.seconds || 0));
        safeReRenderFromListener();
      },
      (err) => showToast(`Announcements listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      query(collection(db, "admin_activity_logs"), orderBy("createdAt", "desc")),
      (snap) => {
        state.logs = snap.docs.map((d) => ({ id: d.id, ...d.data() })).slice(0, 100);
        if (state.activeRoute === "dashboard" || state.activeRoute === "activity") {
          safeReRenderFromListener();
        }
      },
      (err) => console.warn("Activity log listener warning:", err.message)
    )
  );

  state.unsubs.push(
    onSnapshot(
      doc(db, "appSettings", "main"),
      (snap) => {
        state.settings = snap.exists()
          ? { ...DEFAULT_APP_SETTINGS, ...snap.data() }
          : { ...DEFAULT_APP_SETTINGS };
        updateStatusPill();
        safeReRenderFromListener();
      },
      (err) => showToast(`Settings listener error: ${err.message}`, "error")
    )
  );

  state.unsubs.push(
    onSnapshot(
      doc(db, "adConfig", "main"),
      (snap) => {
        state.adConfig = snap.exists()
          ? { ...DEFAULT_AD_CONFIG, ...snap.data() }
          : { ...DEFAULT_AD_CONFIG };
        safeReRenderFromListener();
      },
      (err) => showToast(`AdMob config listener error: ${err.message}`, "error")
    )
  );
}

function updateStatusPill() {
  if (state.settings.maintenanceMode) {
    appStatusPill.textContent = "Maintenance";
    appStatusPill.classList.add("offline");
  } else {
    appStatusPill.textContent = "App Online";
    appStatusPill.classList.remove("offline");
  }
}

function buildSidebar() {
  clear(sidebarNav);
  MENU_ITEMS.forEach((item) => {
    const btn = el(
      "button",
      {
        type: "button",
        class: `nav-item${state.activeRoute === item.id ? " active" : ""}`,
        onClick: () => {
          state.activeRoute = item.id;
          state.promptSearch = "";
          state.promptCategoryFilter = "all";
          state.promptStatusFilter = "all";
          toggleSidebar(false);
          buildSidebar();
          render();
        },
      },
      [createSvgIcon(item.icon, 18), el("span", { text: item.label })]
    );
    sidebarNav.appendChild(btn);
  });
}

function activeToolsCount() {
  return [
    state.settings.toolBgRemoverEnabled,
    state.settings.toolPhotoEnhancerEnabled,
    state.settings.toolBgChangerEnabled,
    state.settings.toolStyleEditorEnabled,
  ].filter(Boolean).length;
}

function sanitizeSettingsPayload(merged) {
  return {
    appName: String(merged.appName || "Jahid AI Studio").trim().slice(0, 80),
    appLogoUrl: String(merged.appLogoUrl || "").trim().slice(0, 1000),
    appVersionDisplay: String(merged.appVersionDisplay || "v1.0").trim().slice(0, 32),
    appTagline: String(merged.appTagline || "").trim().slice(0, 120),
    defaultLanguage: merged.defaultLanguage === "bn" ? "bn" : "en",
    allowUserLanguageSwitch: merged.allowUserLanguageSwitch !== false,
    fontStyle: FONT_OPTIONS.some((f) => f.value === merged.fontStyle) ? merged.fontStyle : "space_grotesk",
    fontScale: Math.max(0.8, Math.min(1.35, Number(merged.fontScale) || 1.0)),
    homeHeading: String(merged.homeHeading || "").trim().slice(0, 160),
    homeSubtitle: String(merged.homeSubtitle || "").trim().slice(0, 240),
    promptsHubTitle: String(merged.promptsHubTitle || "").trim().slice(0, 120),
    promptsHubSubtitle: String(merged.promptsHubSubtitle || "").trim().slice(0, 240),
    boysSectionTitle: String(merged.boysSectionTitle || "").trim().slice(0, 80),
    girlsSectionTitle: String(merged.girlsSectionTitle || "").trim().slice(0, 80),
    maintenanceMode: merged.maintenanceMode === true,
    maintenanceMessage: String(merged.maintenanceMessage || "").trim().slice(0, 600),
    announcementEnabled: merged.announcementEnabled === true,
    announcementText: String(merged.announcementText || "").trim().slice(0, 600),
    featuredSectionEnabled: merged.featuredSectionEnabled !== false,
    supportInfo: String(merged.supportInfo || "").trim().slice(0, 800),
    privacyPolicyUrl: String(merged.privacyPolicyUrl || "").trim().slice(0, 1000),
    privacyPolicyText: String(merged.privacyPolicyText || "").trim().slice(0, 4000),
    aboutAppText: String(merged.aboutAppText || "").trim().slice(0, 2000),
    toolBgRemoverEnabled: merged.toolBgRemoverEnabled !== false,
    toolPhotoEnhancerEnabled: merged.toolPhotoEnhancerEnabled !== false,
    toolBgChangerEnabled: merged.toolBgChangerEnabled !== false,
    toolStyleEditorEnabled: merged.toolStyleEditorEnabled !== false,
    updatedBy: state.user?.uid || "",
    updatedAt: serverTimestamp(),
  };
}

async function saveSettingsPatch(patch, summaryText) {
  const payload = sanitizeSettingsPayload({
    ...DEFAULT_APP_SETTINGS,
    ...state.settings,
    ...patch,
  });
  await setDoc(doc(db, "appSettings", "main"), payload, { merge: false });
  await logActivity("settings_updated", "appSettings", "main", summaryText);
  showToast(summaryText, "success");
}

async function uploadImageToStorage(folder, file) {
  const cleanName = file.name.replace(/[^a-zA-Z0-9._-]+/g, "_");
  const path = `${folder}/${Date.now()}_${cleanName}`;
  const ref = storageRef(storage, path);
  await uploadBytes(ref, file);
  return getDownloadURL(ref);
}

/* =========================== DASHBOARD =========================== */

function renderDashboard() {
  const boysCount = state.prompts.filter((p) => p.audience === "boys").length;
  const girlsCount = state.prompts.filter((p) => p.audience === "girls").length;
  const publishedCount = state.prompts.filter((p) => p.published === true).length;
  const blockedUsersCount = state.users.filter(isUserBlocked).length;
  const activeUsersCount = state.users.length - blockedUsersCount;
  const toolsCount = activeToolsCount();

  const hero = el("div", { class: "hero-welcome" }, [
    el("div", {}, [
      el("h1", { text: "Welcome to JAHID AI STUDIO Admin Panel." }),
      el("p", {
        text: "Real-time cloud dashboard connected to your Android User App via Firebase Firestore.",
      }),
    ]),
    el("div", { class: "action-row" }, [
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: "+ Add Prompt",
        onClick: () => openPromptModal(null, "boys"),
      }),
      el("button", {
        type: "button",
        class: "btn btn-secondary",
        text: "Users",
        onClick: () => navigate("users"),
      }),
      el("button", {
        type: "button",
        class: "btn btn-secondary",
        text: "Language & Fonts",
        onClick: () => navigate("language_fonts"),
      }),
    ]),
  ]);

  const stats = el("div", { class: "stats-grid" }, [
    statCard("Total Users", state.users.length, `${activeUsersCount} active registered`),
    statCard("Active Users", activeUsersCount, "Allowed to access app"),
    statCard("Blocked Users", blockedUsersCount, "Denied by security rules"),
    statCard("Total Prompts", state.prompts.length, `${publishedCount} published live`),
    statCard("Boys Prompts", boysCount, "Synced gallery"),
    statCard("Girls Prompts", girlsCount, "Synced gallery"),
    statCard("Active AI Tools", `${toolsCount}/4`, state.settings.maintenanceMode ? "Maintenance ON" : "Online"),
  ]);

  const categoryCounts = new Map();
  state.prompts.forEach((p) => {
    const label = p.categoryLabel || "Other";
    categoryCounts.set(label, (categoryCounts.get(label) || 0) + 1);
  });
  const chartSeries = categoryCounts.size
    ? Array.from(categoryCounts.entries())
        .slice(0, 6)
        .map(([label, value]) => ({ label, value }))
    : [
        { label: "Boys", value: boysCount, color: "#8B5CF6" },
        { label: "Girls", value: girlsCount, color: "#3B82F6" },
        { label: "Active U", value: activeUsersCount, color: "#10B981" },
        { label: "Blocked", value: blockedUsersCount, color: "#EF4444" },
        { label: "Tools", value: toolsCount, color: "#6366F1" },
      ];

  const chartCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "Live Content Distribution" }),
      el("span", { class: "badge badge-purple", text: "Real Firestore Data" }),
    ]),
    buildBarChartSvg(chartSeries),
  ]);

  const statusCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [el("h3", { text: "Studio Status & Quick Actions" })]),
    el("div", { class: "toggle-row" }, [
      el("div", {}, [
        el("strong", { text: "Language & Typography" }),
        el("div", {
          style: "font-size:12px;color:var(--text-muted)",
          text: `${state.settings.defaultLanguage === "bn" ? "বাংলা (BN)" : "English (EN)"} · ${state.settings.fontStyle} · ${Math.round((state.settings.fontScale || 1) * 100)}%`,
        }),
      ]),
      el("span", { class: "badge badge-blue", text: "Synced" }),
    ]),
    el("div", { class: "toggle-row" }, [
      el("div", {}, [
        el("strong", { text: "Social Links" }),
        el("div", {
          style: "font-size:12px;color:var(--text-muted)",
          text: `${state.socialLinks.filter((s) => s.enabled && s.url).length} active links configured`,
        }),
      ]),
      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Manage", onClick: () => navigate("social_links") }),
    ]),
    el("div", { class: "action-row", style: "margin-top:12px" }, [
      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Developer Profile", onClick: () => navigate("developer") }),
      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Add Category", onClick: () => openCategoryModal(null) }),
      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "App Settings", onClick: () => navigate("settings") }),
    ]),
  ]);

  const recentPromptsCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "Recent Prompts" }),
      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "View All", onClick: () => navigate("prompts") }),
    ]),
    state.prompts.length
      ? el("div", { class: "table-wrap" }, [
          el("table", {}, [
            el("thead", {}, [
              el("tr", {}, [
                el("th", { text: "Order" }),
                el("th", { text: "Title" }),
                el("th", { text: "Lang" }),
                el("th", { text: "Audience" }),
                el("th", { text: "Status" }),
              ]),
            ]),
            el(
              "tbody",
              {},
              state.prompts.slice(0, 6).map((p) =>
                el("tr", {}, [
                  el("td", { text: String(p.sortOrder ?? 0) }),
                  el("td", { text: p.title }),
                  el("td", {}, [el("span", { class: "badge badge-blue", text: (p.language || "en").toUpperCase() })]),
                  el("td", {}, [el("span", { class: `badge ${p.audience === "boys" ? "badge-purple" : "badge-blue"}`, text: p.audience })]),
                  el("td", {}, [
                    el("span", { class: `badge ${p.published ? "badge-green" : "badge-amber"}`, text: p.published ? "Published" : "Draft" }),
                  ]),
                ])
              )
            ),
          ]),
        ])
      : el("div", { class: "empty-state", text: "No prompts in Firestore yet. Click '+ Add Prompt' to publish your first prompt live to the Android app." }),
  ]);

  const recentActivityCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "Recent Activity" }),
      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Audit Log", onClick: () => navigate("activity") }),
    ]),
    state.logs.length
      ? el(
          "div",
          {},
          state.logs.slice(0, 6).map((log) =>
            el("div", { class: "toggle-row" }, [
              el("div", {}, [
                el("div", { style: "font-size:13px;font-weight:600", text: log.summary }),
                el("div", { style: "font-size:11px;color:var(--text-muted)", text: `${log.actorEmail} · ${formatTimestamp(log.createdAt)}` }),
              ]),
              el("span", { class: "badge badge-purple", text: log.action }),
            ])
          )
        )
      : el("div", { class: "empty-state", text: "Admin actions will appear here automatically." }),
  ]);

  return el("div", {}, [
    hero,
    stats,
    el("div", { class: "two-col-grid" }, [chartCard, statusCard]),
    el("div", { class: "two-col-grid" }, [recentPromptsCard, recentActivityCard]),
  ]);
}

function statCard(label, value, meta) {
  return el("div", { class: "stat-card" }, [
    el("div", { class: "stat-label", text: label }),
    el("div", { class: "stat-value", text: String(value) }),
    el("div", { class: "stat-meta", text: meta }),
  ]);
}

/* =========================== PROMPTS =========================== */

function getFilteredPrompts(forcedAudience = null) {
  const q = state.promptSearch.trim().toLowerCase();
  return state.prompts.filter((p) => {
    const matchAud = !forcedAudience || p.audience === forcedAudience;
    const matchCat = state.promptCategoryFilter === "all" || p.categoryId === state.promptCategoryFilter;
    const matchStatus =
      state.promptStatusFilter === "all" ||
      (state.promptStatusFilter === "published" && p.published) ||
      (state.promptStatusFilter === "draft" && !p.published) ||
      (state.promptStatusFilter === "featured" && p.featured) ||
      (state.promptStatusFilter === "popular" && p.popular);
    const matchQuery =
      !q ||
      (p.title || "").toLowerCase().includes(q) ||
      (p.promptText || "").toLowerCase().includes(q) ||
      (p.categoryLabel || "").toLowerCase().includes(q);
    return matchAud && matchCat && matchStatus && matchQuery;
  });
}

function buildPromptsTable(forcedAudience = null) {
  const filtered = getFilteredPrompts(forcedAudience);
  if (!filtered.length) {
    return el("div", { class: "empty-state", text: "No prompts match your current filter." });
  }

  return el("div", { class: "table-wrap" }, [
    el("table", {}, [
      el("thead", {}, [
        el("tr", {}, [
          el("th", { text: "Order" }),
          el("th", { text: "Preview" }),
          el("th", { text: "Title & Prompt" }),
          el("th", { text: "Audience" }),
          el("th", { text: "Category" }),
          el("th", { text: "Flags" }),
          el("th", { text: "Actions" }),
        ]),
      ]),
      el(
        "tbody",
        {},
        filtered.map((p, idx) =>
          el("tr", {}, [
            el("td", {}, [
              el("div", { class: "row-inline", style: "gap:4px" }, [
                el("span", { style: "min-width:22px;font-weight:700", text: String(p.sortOrder ?? idx) }),
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-xs",
                  title: "Move Up",
                  text: "↑",
                  disabled: idx === 0,
                  onClick: () => movePromptOrder(filtered, idx, -1),
                }),
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-xs",
                  title: "Move Down",
                  text: "↓",
                  disabled: idx === filtered.length - 1,
                  onClick: () => movePromptOrder(filtered, idx, 1),
                }),
              ]),
            ]),
            el("td", {}, [
              p.imageUrl && /^https?:\/\//.test(p.imageUrl)
                ? el("img", { src: p.imageUrl, alt: p.title, class: "thumb" })
                : el("div", { class: "thumb", style: "display:grid;place-items:center;font-size:10px;color:var(--text-muted)", text: "NO IMG" }),
            ]),
            el("td", { style: "max-width:300px" }, [
              el("div", { style: "font-weight:600;margin-bottom:3px", text: p.title }),
              el("div", {
                style: "font-size:12px;color:var(--text-muted);display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden",
                text: p.promptText,
              }),
            ]),
            el("td", {}, [
              el("div", { class: "action-row" }, [
                el("span", { class: `badge ${p.audience === "boys" ? "badge-purple" : "badge-blue"}`, text: p.audience }),
                el("span", { class: "badge badge-blue", text: (p.language || "en").toUpperCase() }),
              ]),
            ]),
            el("td", { text: p.categoryLabel }),
            el("td", {}, [
              el("div", { class: "action-row" }, [
                el("span", { class: `badge ${p.published ? "badge-green" : "badge-amber"}`, text: p.published ? "Published" : "Hidden" }),
                p.featured ? el("span", { class: "badge badge-purple", text: "Featured" }) : null,
                p.popular ? el("span", { class: "badge badge-blue", text: "Popular" }) : null,
              ]),
            ]),
            el("td", {}, [
              el("div", { class: "action-row" }, [
                el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Edit", onClick: () => openPromptModal(p, p.audience) }),
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-sm",
                  text: p.published ? "Unpublish" : "Publish",
                  onClick: () => togglePromptField(p, "published"),
                }),
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-sm",
                  text: p.featured ? "Unfeature" : "Feature",
                  onClick: () => togglePromptField(p, "featured"),
                }),
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-sm",
                  text: p.popular ? "Unpopular" : "Popular",
                  onClick: () => togglePromptField(p, "popular"),
                }),
                el("button", {
                  type: "button",
                  class: "btn btn-danger btn-sm",
                  text: "Delete",
                  onClick: () => deletePrompt(p),
                }),
              ]),
            ]),
          ])
        )
      ),
    ]),
  ]);
}

async function movePromptOrder(list, idx, delta) {
  const targetIdx = idx + delta;
  if (targetIdx < 0 || targetIdx >= list.length) return;
  const current = list[idx];
  const neighbor = list[targetIdx];
  const curOrder = Number.isFinite(current.sortOrder) ? current.sortOrder : idx;
  const neighOrder = Number.isFinite(neighbor.sortOrder) ? neighbor.sortOrder : targetIdx;
  const nextCur = neighOrder === curOrder ? targetIdx : neighOrder;
  const nextNeigh = neighOrder === curOrder ? idx : curOrder;
  try {
    await updateDoc(doc(db, "prompts", current.id), { sortOrder: nextCur, updatedAt: serverTimestamp() });
    await updateDoc(doc(db, "prompts", neighbor.id), { sortOrder: nextNeigh, updatedAt: serverTimestamp() });
    await logActivity("prompt_reordered", "prompt", current.id, `Reordered "${current.title}" (${curOrder} → ${nextCur})`);
    showToast("Prompt order updated", "success");
  } catch (err) {
    showToast(`Reorder failed: ${err.message}`, "error");
  }
}

function renderPromptsView(forcedAudience = null) {
  const countEl = el("h3", {
    text: `${forcedAudience === "boys" ? "Boys" : forcedAudience === "girls" ? "Girls" : "All"} Prompts (${getFilteredPrompts(forcedAudience).length})`,
  });
  const tableSlot = el("div", { id: "prompts-table-slot" }, [buildPromptsTable(forcedAudience)]);

  const refreshTable = () => {
    countEl.textContent = `${forcedAudience === "boys" ? "Boys" : forcedAudience === "girls" ? "Girls" : "All"} Prompts (${getFilteredPrompts(forcedAudience).length})`;
    clear(tableSlot);
    tableSlot.appendChild(buildPromptsTable(forcedAudience));
  };

  const searchInput = el("input", {
    class: "input",
    type: "search",
    placeholder: "Search prompts…",
    value: state.promptSearch,
    style: "flex:1;min-width:180px",
    onInput: (e) => {
      state.promptSearch = e.target.value;
      refreshTable();
    },
  });

  const catOptions = [
    el("option", { value: "all", text: "All Categories", selected: state.promptCategoryFilter === "all" }),
    ...(state.categories.length ? state.categories : DEFAULT_CATEGORIES).map((c) =>
      el("option", { value: c.id, text: c.label, selected: state.promptCategoryFilter === c.id })
    ),
  ];

  const catSelect = el(
    "select",
    {
      class: "select",
      onChange: (e) => {
        state.promptCategoryFilter = e.target.value;
        refreshTable();
      },
    },
    catOptions
  );

  const statusSelect = el(
    "select",
    {
      class: "select",
      onChange: (e) => {
        state.promptStatusFilter = e.target.value;
        refreshTable();
      },
    },
    [
      el("option", { value: "all", text: "All Status", selected: state.promptStatusFilter === "all" }),
      el("option", { value: "published", text: "Published", selected: state.promptStatusFilter === "published" }),
      el("option", { value: "draft", text: "Unpublished", selected: state.promptStatusFilter === "draft" }),
      el("option", { value: "featured", text: "Featured", selected: state.promptStatusFilter === "featured" }),
      el("option", { value: "popular", text: "Popular", selected: state.promptStatusFilter === "popular" }),
    ]
  );

  const toolbar = el("div", { class: "toolbar" }, [
    searchInput,
    catSelect,
    statusSelect,
    !state.categories.length
      ? el("button", {
          type: "button",
          class: "btn btn-secondary",
          text: "Seed 8 Default Categories",
          onClick: seedDefaultCategories,
        })
      : null,
    el("button", {
      type: "button",
      class: "btn btn-primary",
      text: `+ Add ${forcedAudience ? forcedAudience.toUpperCase() + " " : ""}Prompt`,
      onClick: () => openPromptModal(null, forcedAudience || "boys"),
    }),
  ]);

  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [countEl]),
    toolbar,
    tableSlot,
  ]);
}

async function seedDefaultCategories() {
  try {
    for (const c of DEFAULT_CATEGORIES) {
      await setDoc(doc(db, "categories", c.id), {
        label: c.label,
        audience: c.audience,
        sortOrder: c.sortOrder,
        enabled: true,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    }
    await logActivity("categories_seeded", "categories", "default_8", "Seeded 8 default Boys & Girls categories");
    showToast("8 default categories synced to Firestore", "success");
  } catch (err) {
    showToast(`Failed to seed categories: ${err.message}`, "error");
  }
}

async function togglePromptField(prompt, field) {
  try {
    const next = !prompt[field];
    await updateDoc(doc(db, "prompts", prompt.id), {
      [field]: next,
      updatedAt: serverTimestamp(),
    });
    await logActivity(`prompt_${field}_toggled`, "prompt", prompt.id, `Set ${field}=${next} on "${prompt.title}"`);
    showToast(`Updated "${prompt.title}"`, "success");
  } catch (err) {
    showToast(`Update failed: ${err.message}`, "error");
  }
}

async function deletePrompt(prompt) {
  openModal({
    title: "Delete Prompt",
    body: el("p", { text: `Permanently delete "${prompt.title}"? This removes it immediately from the Android app.` }),
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-danger",
          text: "Delete",
          onClick: async () => {
            try {
              await deleteDoc(doc(db, "prompts", prompt.id));
              await logActivity("prompt_deleted", "prompt", prompt.id, `Deleted prompt "${prompt.title}"`);
              showToast("Prompt deleted", "success");
              close();
            } catch (err) {
              showToast(`Delete failed: ${err.message}`, "error");
            }
          },
        }),
    ],
  });
}

function openPromptModal(existing = null, defaultAudience = "boys") {
  const cats = state.categories.length ? state.categories : DEFAULT_CATEGORIES;
  const titleInput = el("input", { class: "input", value: existing?.title || "", placeholder: "e.g., Midnight Rim Cinematic Boy" });
  const textInput = el("textarea", { class: "textarea", placeholder: "Complete English or Bengali (বাংলা) AI photo prompt…" });
  textInput.value = existing?.promptText || "";
  const audienceSelect = el("select", { class: "select" }, [
    el("option", { value: "boys", text: "Boys Prompts", selected: (existing?.audience || defaultAudience) === "boys" }),
    el("option", { value: "girls", text: "Girls Prompts", selected: (existing?.audience || defaultAudience) === "girls" }),
  ]);
  const languageSelect = el("select", { class: "select" }, [
    el("option", { value: "en", text: "English", selected: (existing?.language || "en") === "en" }),
    el("option", { value: "bn", text: "বাংলা (Bengali)", selected: existing?.language === "bn" }),
    el("option", { value: "both", text: "Bilingual (EN + বাংলা)", selected: existing?.language === "both" }),
  ]);
  const categorySelect = el(
    "select",
    { class: "select" },
    cats.map((c) => el("option", { value: c.id, text: c.label, selected: existing?.categoryId === c.id }))
  );
  const ratioSelect = el(
    "select",
    { class: "select" },
    ["3:4", "4:5", "1:1", "16:9", "9:16"].map((r) =>
      el("option", { value: r, text: r, selected: (existing?.aspectRatio || "3:4") === r })
    )
  );
  const toolSelect = el(
    "select",
    { class: "select" },
    [
      ["style_editor", "AI Style Editor"],
      ["photo_enhancer", "AI Photo Enhancer"],
      ["bg_remover", "Background Remover"],
      ["bg_changer", "Background Changer"],
      ["portrait_relight", "Portrait Relight"],
      ["color_grade", "Color Grade"],
    ].map(([val, label]) => el("option", { value: val, text: label, selected: (existing?.recommendedTool || "style_editor") === val }))
  );
  const orderInput = el("input", {
    class: "input",
    type: "number",
    min: "0",
    max: "100000",
    value: String(existing?.sortOrder ?? 0),
  });
  const urlInput = el("input", { class: "input", value: existing?.imageUrl || "", placeholder: "https://... (direct image URL or upload below)" });
  const fileInput = el("input", { class: "input", type: "file", accept: "image/jpeg,image/png,image/webp" });
  const keywordsInput = el("input", { class: "input", value: (existing?.keywords || []).join(", "), placeholder: "cinematic, violet, dslr" });
  const pubCheck = el("input", { type: "checkbox", checked: existing ? existing.published !== false : true });
  const featCheck = el("input", { type: "checkbox", checked: existing?.featured === true });
  const popCheck = el("input", { type: "checkbox", checked: existing?.popular === true });

  const form = el("div", { class: "form-grid" }, [
    field("Prompt Title *", titleInput, true),
    field("Complete Prompt Text (EN / বাংলা) *", textInput, true),
    field("Audience *", audienceSelect),
    field("Language", languageSelect),
    field("Category *", categorySelect),
    field("Sort Order (lower shows first)", orderInput),
    field("Aspect Ratio", ratioSelect),
    field("Recommended Tool", toolSelect),
    field("Image URL (HTTPS)", urlInput, true),
    field("Or Upload Preview Image (Firebase Storage)", fileInput, true),
    field("Keywords (comma-separated)", keywordsInput, true),
    el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px" }, [pubCheck, "Published (visible in app)"]),
    el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px" }, [featCheck, "Featured on Home"]),
    el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px" }, [popCheck, "Popular Prompt"]),
  ]);

  openModal({
    title: existing ? "Edit Prompt" : "Add New Prompt",
    body: form,
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: existing ? "Save Changes" : "Create Prompt",
          onClick: async (e) => {
            const btn = e.currentTarget;
            btn.disabled = true;
            try {
              const title = titleInput.value.trim();
              const promptText = textInput.value.trim();
              if (title.length < 2) throw new Error("Title must be at least 2 characters.");
              if (promptText.length < 6) throw new Error("Prompt text must be at least 6 characters.");

              let finalUrl = requireSafeUrlOrEmpty(urlInput.value, "Image URL");
              if (fileInput.files && fileInput.files[0]) {
                try {
                  showToast("Uploading preview image to Firebase Storage…");
                  finalUrl = await uploadImageToStorage("prompts", fileInput.files[0]);
                } catch (uploadErr) {
                  throw new Error(
                    `Storage upload failed (enable Firebase Storage in Console or paste an HTTPS URL): ${uploadErr.message}`
                  );
                }
              }

              const catId = categorySelect.value;
              const catObj = cats.find((c) => c.id === catId) || cats[0];
              const keywords = keywordsInput.value
                .split(",")
                .map((k) => k.trim().toLowerCase())
                .filter(Boolean)
                .slice(0, 30);

              const payload = {
                title: title.slice(0, 180),
                promptText: promptText.slice(0, 6000),
                audience: audienceSelect.value,
                language: languageSelect.value,
                categoryId: catId,
                categoryLabel: (catObj ? catObj.label : catId).slice(0, 80),
                aspectRatio: ratioSelect.value,
                recommendedTool: toolSelect.value,
                imageUrl: finalUrl,
                accentStyleIndex: existing?.accentStyleIndex ?? Math.floor(Math.random() * 4),
                keywords,
                sortOrder: Math.max(0, Math.min(100000, parseInt(orderInput.value, 10) || 0)),
                published: pubCheck.checked,
                featured: featCheck.checked,
                popular: popCheck.checked,
                createdBy: existing?.createdBy || state.user.uid,
                updatedAt: serverTimestamp(),
              };

              if (existing) {
                await updateDoc(doc(db, "prompts", existing.id), payload);
                await logActivity("prompt_edited", "prompt", existing.id, `Edited prompt "${title}"`);
                showToast("Prompt updated & synced", "success");
              } else {
                const newId = slugifyId(title, "prompt");
                await setDoc(doc(db, "prompts", newId), {
                  ...payload,
                  createdAt: serverTimestamp(),
                });
                await logActivity("prompt_created", "prompt", newId, `Created prompt "${title}"`);
                showToast("Prompt created & synced live", "success");
              }
              close();
            } catch (err) {
              showToast(err.message, "error");
            } finally {
              btn.disabled = false;
            }
          },
        }),
    ],
  });
}

/* =========================== CATEGORIES =========================== */

function renderCategoriesView() {
  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: `Prompt Categories (${state.categories.length})` }),
      el("div", { class: "action-row" }, [
        !state.categories.length
          ? el("button", { type: "button", class: "btn btn-secondary", text: "Seed Defaults", onClick: seedDefaultCategories })
          : null,
        el("button", { type: "button", class: "btn btn-primary", text: "+ Add Category", onClick: () => openCategoryModal(null) }),
      ]),
    ]),
    state.categories.length
      ? el("div", { class: "table-wrap" }, [
          el("table", {}, [
            el("thead", {}, [
              el("tr", {}, [
                el("th", { text: "Order" }),
                el("th", { text: "Label" }),
                el("th", { text: "Audience" }),
                el("th", { text: "Status" }),
                el("th", { text: "Actions" }),
              ]),
            ]),
            el(
              "tbody",
              {},
              state.categories.map((cat) =>
                el("tr", {}, [
                  el("td", { text: String(cat.sortOrder ?? 0) }),
                  el("td", { style: "font-weight:600", text: cat.label }),
                  el("td", {}, [el("span", { class: "badge badge-purple", text: cat.audience })]),
                  el("td", {}, [el("span", { class: `badge ${cat.enabled ? "badge-green" : "badge-amber"}`, text: cat.enabled ? "Enabled" : "Disabled" })]),
                  el("td", {}, [
                    el("div", { class: "action-row" }, [
                      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Edit", onClick: () => openCategoryModal(cat) }),
                      el("button", {
                        type: "button",
                        class: "btn btn-secondary btn-sm",
                        text: cat.enabled ? "Disable" : "Enable",
                        onClick: async () => {
                          await updateDoc(doc(db, "categories", cat.id), { enabled: !cat.enabled, updatedAt: serverTimestamp() });
                          await logActivity("category_updated", "category", cat.id, `${!cat.enabled ? "Enabled" : "Disabled"} category "${cat.label}"`);
                          showToast("Category updated", "success");
                        },
                      }),
                      el("button", {
                        type: "button",
                        class: "btn btn-danger btn-sm",
                        text: "Delete",
                        onClick: async () => {
                          await deleteDoc(doc(db, "categories", cat.id));
                          await logActivity("category_deleted", "category", cat.id, `Deleted category "${cat.label}"`);
                          showToast("Category deleted", "success");
                        },
                      }),
                    ]),
                  ]),
                ])
              )
            ),
          ]),
        ])
      : el("div", { class: "empty-state", text: "No custom categories in Firestore yet. Click 'Seed Defaults' or add one manually." }),
  ]);
}

function openCategoryModal(existing = null) {
  const labelInput = el("input", { class: "input", value: existing?.label || "", placeholder: "e.g., Street Fashion" });
  const audienceSelect = el(
    "select",
    { class: "select" },
    ["both", "boys", "girls"].map((a) =>
      el("option", { value: a, text: a.toUpperCase(), selected: (existing?.audience || "both") === a })
    )
  );
  const orderInput = el("input", { class: "input", type: "number", value: String(existing?.sortOrder ?? state.categories.length + 1) });
  const enabledCheck = el("input", { type: "checkbox", checked: existing ? existing.enabled !== false : true });

  openModal({
    title: existing ? "Edit Category" : "Add Category",
    body: el("div", { class: "form-grid" }, [
      field("Category Label *", labelInput, true),
      field("Audience", audienceSelect),
      field("Sort Order", orderInput),
      el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px;grid-column:1/-1" }, [enabledCheck, "Enabled in Android app"]),
    ]),
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: existing ? "Save Category" : "Create Category",
          onClick: async () => {
            try {
              const label = labelInput.value.trim();
              if (!label) throw new Error("Category label is required.");
              const payload = {
                label: label.slice(0, 80),
                audience: audienceSelect.value,
                sortOrder: Math.max(0, Math.min(1000, parseInt(orderInput.value, 10) || 0)),
                enabled: enabledCheck.checked,
                updatedAt: serverTimestamp(),
              };
              if (existing) {
                await updateDoc(doc(db, "categories", existing.id), payload);
                await logActivity("category_updated", "category", existing.id, `Updated category "${label}"`);
              } else {
                const id = slugifyId(label, "cat");
                await setDoc(doc(db, "categories", id), { ...payload, createdAt: serverTimestamp() });
                await logActivity("category_created", "category", id, `Created category "${label}"`);
              }
              showToast("Category saved", "success");
              close();
            } catch (err) {
              showToast(err.message, "error");
            }
          },
        }),
    ],
  });
}

/* =========================== USERS =========================== */

function getFilteredUsers() {
  const q = state.userSearch.trim().toLowerCase();
  return state.users.filter((u) => {
    const blocked = isUserBlocked(u);
    const matchStatus =
      state.userStatusFilter === "all" ||
      (state.userStatusFilter === "active" && !blocked) ||
      (state.userStatusFilter === "blocked" && blocked);
    const matchQuery =
      !q ||
      (u.email || "").toLowerCase().includes(q) ||
      (u.displayName || "").toLowerCase().includes(q);
    return matchStatus && matchQuery;
  });
}

function buildUsersTable() {
  const filtered = getFilteredUsers();
  if (!filtered.length) {
    return el("div", { class: "empty-state", text: "No users match the current filter." });
  }

  return el("div", { class: "table-wrap" }, [
    el("table", {}, [
      el("thead", {}, [
        el("tr", {}, [
          el("th", { text: "User" }),
          el("th", { text: "Email" }),
          el("th", { text: "Registered" }),
          el("th", { text: "Last Activity" }),
          el("th", { text: "Status" }),
          el("th", { text: "Actions" }),
        ]),
      ]),
      el(
        "tbody",
        {},
        filtered.map((u) => {
          const blocked = isUserBlocked(u);
          const initials = (u.displayName || u.email || "U").slice(0, 2).toUpperCase();
          return el("tr", {}, [
            el("td", {}, [
              el("div", { class: "row-inline" }, [
                u.photoUrl && /^https?:\/\//.test(u.photoUrl)
                  ? el("img", { src: u.photoUrl, alt: u.displayName || u.email, class: "avatar-circle" })
                  : el("div", { class: "avatar-circle", text: initials }),
                el("div", {}, [
                  el("div", { style: "font-weight:600", text: u.displayName || "—" }),
                  el("div", { style: "font-size:11px;color:var(--text-muted)", text: u.role || "user" }),
                ]),
              ]),
            ]),
            el("td", { text: u.email }),
            el("td", { text: formatTimestamp(u.createdAt) }),
            el("td", { text: formatTimestamp(u.lastSeenAt || u.updatedAt) }),
            el("td", {}, [
              el("span", {
                class: `badge ${blocked ? "badge-red" : "badge-green"}`,
                text: u.blocked ? "Blocked" : u.active === false ? "Deactivated" : "Active",
              }),
            ]),
            el("td", {}, [
              el("div", { class: "action-row" }, [
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-sm",
                  text: "Details",
                  onClick: () => openUserDetailsModal(u),
                }),
                el("button", {
                  type: "button",
                  class: `btn btn-sm ${u.blocked ? "btn-secondary" : "btn-danger"}`,
                  text: u.blocked ? "Unblock" : "Block",
                  onClick: () => (u.blocked ? setUserBlockedState(u, false, "") : openBlockUserModal(u)),
                }),
                el("button", {
                  type: "button",
                  class: "btn btn-secondary btn-sm",
                  text: u.active === false ? "Activate" : "Deactivate",
                  onClick: async () => {
                    const nextActive = u.active === false;
                    try {
                      await updateDoc(doc(db, "users", u.id), {
                        active: nextActive,
                        updatedAt: serverTimestamp(),
                      });
                      await logActivity("user_active_updated", "user", u.id, `${nextActive ? "Activated" : "Deactivated"} ${u.email}`);
                      showToast(`User ${nextActive ? "activated" : "deactivated"}`, "success");
                    } catch (err) {
                      showToast(err.message, "error");
                    }
                  },
                }),
              ]),
            ]),
          ]);
        })
      ),
    ]),
  ]);
}

async function setUserBlockedState(u, blocked, reason) {
  try {
    await updateDoc(doc(db, "users", u.id), {
      blocked,
      active: !blocked,
      blockReason: blocked ? String(reason || "").trim().slice(0, 300) : "",
      updatedAt: serverTimestamp(),
    });
    await logActivity(
      blocked ? "user_blocked" : "user_unblocked",
      "user",
      u.id,
      `${blocked ? "Blocked" : "Unblocked"} ${u.email}${blocked && reason ? ` (${reason})` : ""}`
    );
    showToast(blocked ? `${u.email} blocked by backend rules` : `${u.email} unblocked`, "success");
  } catch (err) {
    showToast(err.message, "error");
  }
}

function openBlockUserModal(u) {
  const reasonInput = el("input", {
    class: "input",
    placeholder: "Optional reason displayed to the blocked user…",
    value: u.blockReason || "",
  });
  openModal({
    title: `Block User — ${u.displayName || u.email}`,
    body: el("div", { class: "form-grid" }, [
      el("p", {
        style: "grid-column:1/-1;margin:0;color:var(--text-muted);font-size:13px",
        text: "Blocking sets blocked=true and active=false on Firestore. Backend Security Rules immediately deny this user from reading prompts, categories, social links, settings, or Storage assets.",
      }),
      field("Block Reason (optional)", reasonInput, true),
    ]),
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-danger",
          text: "Confirm Block",
          onClick: async () => {
            await setUserBlockedState(u, true, reasonInput.value);
            close();
          },
        }),
    ],
  });
}

function openUserDetailsModal(u) {
  const blocked = isUserBlocked(u);
  const initials = (u.displayName || u.email || "U").slice(0, 2).toUpperCase();
  const body = el("div", {}, [
    el("div", { class: "row-inline", style: "margin-bottom:8px" }, [
      u.photoUrl && /^https?:\/\//.test(u.photoUrl)
        ? el("img", { src: u.photoUrl, alt: u.displayName || u.email, class: "dev-avatar-preview", style: "width:64px;height:64px;font-size:20px" })
        : el("div", { class: "dev-avatar-preview", style: "width:64px;height:64px;font-size:20px", text: initials }),
      el("div", {}, [
        el("div", { style: "font-size:17px;font-weight:700", text: u.displayName || "Unnamed User" }),
        el("div", { style: "font-size:13px;color:var(--text-muted)", text: u.email }),
        el("div", { style: "margin-top:6px" }, [
          el("span", {
            class: `badge ${blocked ? "badge-red" : "badge-green"}`,
            text: u.blocked ? "Blocked" : u.active === false ? "Deactivated" : "Active",
          }),
        ]),
      ]),
    ]),
    el("div", { class: "user-detail-grid" }, [
      detailTile("User UID", u.uid || u.id),
      detailTile("Role", u.role || "user"),
      detailTile("Registration Date", formatTimestamp(u.createdAt)),
      detailTile("Last Activity", formatTimestamp(u.lastSeenAt || u.updatedAt)),
      detailTile("Active Flag", u.active === false ? "false" : "true"),
      detailTile("Blocked Flag", u.blocked ? "true" : "false"),
    ]),
    u.blockReason
      ? el("div", { class: "detail-tile", style: "margin-top:12px" }, [
          el("div", { class: "detail-tile-label", text: "Block Reason" }),
          el("div", { class: "detail-tile-val", text: u.blockReason }),
        ])
      : null,
  ]);

  openModal({
    title: "User Details",
    body,
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Close", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: `btn ${u.blocked ? "btn-primary" : "btn-danger"}`,
          text: u.blocked ? "Unblock User" : "Block User",
          onClick: async () => {
            close();
            if (u.blocked) await setUserBlockedState(u, false, "");
            else openBlockUserModal(u);
          },
        }),
    ],
  });
}

function detailTile(label, value) {
  return el("div", { class: "detail-tile" }, [
    el("div", { class: "detail-tile-label", text: label }),
    el("div", { class: "detail-tile-val", text: String(value || "—") }),
  ]);
}

function renderUsersView() {
  const blockedCount = state.users.filter(isUserBlocked).length;
  const activeCount = state.users.length - blockedCount;
  const tableSlot = el("div", { id: "users-table-slot" }, [buildUsersTable()]);

  const refreshUsersTable = () => {
    clear(tableSlot);
    tableSlot.appendChild(buildUsersTable());
  };

  const makeFilterPill = (id, label) => {
    const btn = el("button", {
      type: "button",
      class: `filter-pill${state.userStatusFilter === id ? " active" : ""}`,
      text: label,
      onClick: () => {
        state.userStatusFilter = id;
        pills.querySelectorAll(".filter-pill").forEach((n) => n.classList.remove("active"));
        btn.classList.add("active");
        refreshUsersTable();
      },
    });
    return btn;
  };

  const pills = el("div", { class: "filter-pills" }, [
    makeFilterPill("all", `All (${state.users.length})`),
    makeFilterPill("active", `Active (${activeCount})`),
    makeFilterPill("blocked", `Blocked (${blockedCount})`),
  ]);

  const searchInput = el("input", {
    class: "input",
    type: "search",
    placeholder: "Search by name or email…",
    value: state.userSearch,
    style: "flex:1;min-width:220px;max-width:360px",
    onInput: (e) => {
      state.userSearch = e.target.value;
      refreshUsersTable();
    },
  });

  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: `User Management (${state.users.length} Total)` }),
      el("span", { class: "badge badge-purple", text: "Backend Rules Enforced" }),
    ]),
    el("div", { class: "toolbar" }, [searchInput, pills]),
    tableSlot,
  ]);
}

/* =========================== SOCIAL LINKS =========================== */

async function seedDefaultSocialLinks() {
  try {
    for (const s of DEFAULT_SOCIAL_LINKS) {
      await setDoc(doc(db, "socialLinks", s.id), {
        platform: s.platform,
        label: s.label,
        url: s.url,
        enabled: s.enabled,
        sortOrder: s.sortOrder,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    }
    await logActivity("social_seeded", "socialLinks", "default_5", "Seeded 5 default social links");
    showToast("5 default social links created", "success");
  } catch (err) {
    showToast(err.message, "error");
  }
}

function renderSocialLinksView() {
  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: `Social Links (${state.socialLinks.length})` }),
      el("div", { class: "action-row" }, [
        !state.socialLinks.length
          ? el("button", { type: "button", class: "btn btn-secondary", text: "Seed 5 Default Links", onClick: seedDefaultSocialLinks })
          : null,
        el("button", { type: "button", class: "btn btn-primary", text: "+ Add Social Link", onClick: () => openSocialLinkModal(null) }),
      ]),
    ]),
    el("p", {
      style: "font-size:13px;color:var(--text-muted);margin-top:0",
      text: "Changes automatically sync to the Developer Profile screen in the Android User App. Enabled links with blank URLs appear as 'Setup' placeholders.",
    }),
    state.socialLinks.length
      ? el("div", { class: "table-wrap" }, [
          el("table", {}, [
            el("thead", {}, [
              el("tr", {}, [
                el("th", { text: "Order" }),
                el("th", { text: "Platform" }),
                el("th", { text: "Label" }),
                el("th", { text: "URL" }),
                el("th", { text: "Status" }),
                el("th", { text: "Actions" }),
              ]),
            ]),
            el(
              "tbody",
              {},
              state.socialLinks.map((s) =>
                el("tr", {}, [
                  el("td", { text: String(s.sortOrder ?? 0) }),
                  el("td", {}, [el("span", { class: "badge badge-purple", text: PLATFORM_LABELS[s.platform] || s.platform })]),
                  el("td", { style: "font-weight:600", text: s.label }),
                  el("td", { style: "max-width:260px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap", text: s.url || "Not configured" }),
                  el("td", {}, [el("span", { class: `badge ${s.enabled ? "badge-green" : "badge-amber"}`, text: s.enabled ? "Enabled" : "Disabled" })]),
                  el("td", {}, [
                    el("div", { class: "action-row" }, [
                      el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Edit", onClick: () => openSocialLinkModal(s) }),
                      el("button", {
                        type: "button",
                        class: "btn btn-secondary btn-sm",
                        text: s.enabled ? "Disable" : "Enable",
                        onClick: async () => {
                          try {
                            await updateDoc(doc(db, "socialLinks", s.id), { enabled: !s.enabled, updatedAt: serverTimestamp() });
                            await logActivity("social_toggled", "socialLinks", s.id, `${!s.enabled ? "Enabled" : "Disabled"} ${s.label}`);
                            showToast("Social link updated", "success");
                          } catch (err) {
                            showToast(err.message, "error");
                          }
                        },
                      }),
                      el("button", {
                        type: "button",
                        class: "btn btn-danger btn-sm",
                        text: "Delete",
                        onClick: async () => {
                          try {
                            await deleteDoc(doc(db, "socialLinks", s.id));
                            await logActivity("social_deleted", "socialLinks", s.id, `Deleted social link "${s.label}"`);
                            showToast("Social link deleted", "success");
                          } catch (err) {
                            showToast(err.message, "error");
                          }
                        },
                      }),
                    ]),
                  ]),
                ])
              )
            ),
          ]),
        ])
      : el("div", { class: "empty-state", text: "No social links yet. Click 'Seed 5 Default Links' or add one manually." }),
  ]);
}

function openSocialLinkModal(existing = null) {
  const platformSelect = el(
    "select",
    { class: "select" },
    Object.entries(PLATFORM_LABELS).map(([val, label]) =>
      el("option", { value: val, text: label, selected: (existing?.platform || "youtube") === val })
    )
  );
  const labelInput = el("input", { class: "input", value: existing?.label || "", placeholder: "e.g., YouTube Channel" });
  const urlInput = el("input", { class: "input", value: existing?.url || "", placeholder: "https://..." });
  const orderInput = el("input", { class: "input", type: "number", value: String(existing?.sortOrder ?? state.socialLinks.length + 1) });
  const enabledCheck = el("input", { type: "checkbox", checked: existing ? existing.enabled !== false : true });

  platformSelect.addEventListener("change", () => {
    if (!existing && !labelInput.value.trim()) {
      labelInput.value = PLATFORM_LABELS[platformSelect.value] || "";
    }
  });

  openModal({
    title: existing ? "Edit Social Link" : "Add Social Link",
    body: el("div", { class: "form-grid" }, [
      field("Platform", platformSelect),
      field("Sort Order", orderInput),
      field("Button Label *", labelInput, true),
      field("HTTPS / HTTP URL", urlInput, true),
      el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px;grid-column:1/-1" }, [enabledCheck, "Enabled in Android app"]),
    ]),
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: existing ? "Save Changes" : "Add Link",
          onClick: async () => {
            try {
              const label = labelInput.value.trim();
              if (!label) throw new Error("Label is required.");
              const payload = {
                platform: platformSelect.value,
                label: label.slice(0, 80),
                url: requireSafeUrlOrEmpty(urlInput.value, "Social URL"),
                enabled: enabledCheck.checked,
                sortOrder: Math.max(0, Math.min(1000, parseInt(orderInput.value, 10) || 0)),
                updatedAt: serverTimestamp(),
              };
              if (existing) {
                await updateDoc(doc(db, "socialLinks", existing.id), payload);
                await logActivity("social_updated", "socialLinks", existing.id, `Updated social link "${label}"`);
              } else {
                const id = slugifyId(platformSelect.value + "_" + label, "social");
                await setDoc(doc(db, "socialLinks", id), { ...payload, createdAt: serverTimestamp() });
                await logActivity("social_created", "socialLinks", id, `Added social link "${label}"`);
              }
              showToast("Social link synced", "success");
              close();
            } catch (err) {
              showToast(err.message, "error");
            }
          },
        }),
    ],
  });
}

/* =========================== DEVELOPER PROFILE =========================== */

function renderDeveloperProfileView() {
  const dp = state.developerProfile;
  const initials = (dp.name || "JE")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((w) => w[0].toUpperCase())
    .join("");

  const avatarEl =
    dp.photoUrl && /^https?:\/\//.test(dp.photoUrl)
      ? el("img", { src: dp.photoUrl, alt: dp.name, class: "dev-avatar-preview" })
      : el("div", { class: "dev-avatar-preview", text: initials || "JE" });

  const nameInput = el("input", { class: "input", value: dp.name || "" });
  const titleInput = el("input", { class: "input", value: dp.title || "" });
  const photoUrlInput = el("input", { class: "input", value: dp.photoUrl || "", placeholder: "https://... (direct photo URL or upload below)" });
  const fileInput = el("input", { class: "input", type: "file", accept: "image/jpeg,image/png,image/webp" });
  const bioInput = el("textarea", { class: "textarea" });
  bioInput.value = dp.bio || "";
  const appDescInput = el("textarea", { class: "textarea" });
  appDescInput.value = dp.appDescription || "";

  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "Developer Profile Management" }),
      el("span", { class: "badge badge-green", text: "Syncs to Android App" }),
    ]),
    el("div", { class: "row-inline", style: "margin-bottom:18px" }, [
      avatarEl,
      el("div", {}, [
        el("div", { style: "font-size:18px;font-weight:700", text: dp.name || "JAHID EDITOR" }),
        el("div", { style: "font-size:13px;color:var(--purple-bright)", text: dp.title || "App Developer & AI Creator" }),
        el("button", {
          type: "button",
          class: "btn btn-secondary btn-sm",
          style: "margin-top:8px",
          text: "Manage Social Links →",
          onClick: () => navigate("social_links"),
        }),
      ]),
    ]),
    el("div", { class: "form-grid" }, [
      field("Developer Name *", nameInput),
      field("Title / Subtitle *", titleInput),
      field("Profile Photo URL (HTTPS)", photoUrlInput, true),
      field("Or Upload Profile Photo (Firebase Storage: developer/)", fileInput, true),
      field("About Developer / Biography", bioInput, true),
      field("About This App Description", appDescInput, true),
    ]),
    el("div", { class: "action-row", style: "margin-top:18px" }, [
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: "Save Developer Profile",
        onClick: async (e) => {
          const btn = e.currentTarget;
          btn.disabled = true;
          try {
            const name = nameInput.value.trim();
            const title = titleInput.value.trim();
            if (!name || !title) throw new Error("Developer name and title are required.");
            let photoUrl = requireSafeUrlOrEmpty(photoUrlInput.value, "Photo URL");
            if (fileInput.files && fileInput.files[0]) {
              try {
                showToast("Uploading developer photo…");
                photoUrl = await uploadImageToStorage("developer", fileInput.files[0]);
              } catch (uploadErr) {
                throw new Error(
                  `Storage upload failed (enable Firebase Storage in Console or paste an HTTPS URL): ${uploadErr.message}`
                );
              }
            }
            await setDoc(doc(db, "developerProfile", "main"), {
              name: name.slice(0, 100),
              title: title.slice(0, 120),
              photoUrl,
              bio: bioInput.value.trim().slice(0, 2000),
              appDescription: appDescInput.value.trim().slice(0, 2000),
              updatedBy: state.user?.uid || "",
              updatedAt: serverTimestamp(),
            });
            await logActivity("developer_profile_updated", "developerProfile", "main", `Updated developer profile (${name})`);
            showToast("Developer profile updated & synced", "success");
          } catch (err) {
            showToast(err.message, "error");
          } finally {
            btn.disabled = false;
          }
        },
      }),
    ]),
  ]);
}

/* =========================== LANGUAGE & FONTS =========================== */

function renderLanguageFontsView() {
  const s = state.settings;
  const langSelect = el("select", { class: "select" }, [
    el("option", { value: "en", text: "English (Default)", selected: s.defaultLanguage !== "bn" }),
    el("option", { value: "bn", text: "বাংলা (Bengali Default)", selected: s.defaultLanguage === "bn" }),
  ]);
  const allowSwitchCheck = el("input", { type: "checkbox", checked: s.allowUserLanguageSwitch !== false });
  const fontSelect = el(
    "select",
    { class: "select" },
    FONT_OPTIONS.map((f) => el("option", { value: f.value, text: f.label, selected: (s.fontStyle || "space_grotesk") === f.value }))
  );
  const scaleValLabel = el("strong", { text: `${Math.round((s.fontScale || 1) * 100)}%` });
  const scaleSlider = el("input", {
    type: "range",
    min: "0.85",
    max: "1.30",
    step: "0.05",
    value: String(s.fontScale || 1.0),
  });

  const previewHeading = el("div", {
    style: "font-weight:700;margin-bottom:6px",
    text: "JAHID AI STUDIO — প্রিমিয়াম এআই ফটো স্টুডিও",
  });
  const previewBody = el("div", {
    style: "color:var(--text-muted)",
    text: "Create crisp studio portraits in English or বাংলা. আপনার পছন্দের ফন্ট এবং সাইজ এখান থেকে লাইভ পরিবর্তন করুন।",
  });
  const previewCard = el("div", { class: "font-preview-card" }, [
    el("div", { class: "badge badge-purple", style: "margin-bottom:10px", text: "Live Typography Preview" }),
    previewHeading,
    previewBody,
  ]);

  const applyPreview = () => {
    const fObj = FONT_OPTIONS.find((f) => f.value === fontSelect.value) || FONT_OPTIONS[0];
    const scale = Number(scaleSlider.value) || 1;
    scaleValLabel.textContent = `${Math.round(scale * 100)}%`;
    previewCard.style.fontFamily = fObj.css;
    previewHeading.style.fontSize = `${Math.round(20 * scale)}px`;
    previewBody.style.fontSize = `${Math.round(14 * scale)}px`;
  };
  fontSelect.addEventListener("change", applyPreview);
  scaleSlider.addEventListener("input", applyPreview);
  applyPreview();

  const homeHeadingInput = el("input", { class: "input", value: s.homeHeading || "", placeholder: "Optional custom Home Featured heading" });
  const homeSubtitleInput = el("input", { class: "input", value: s.homeSubtitle || "", placeholder: "Optional short subtitle under heading" });
  const promptsHubTitleInput = el("input", { class: "input", value: s.promptsHubTitle || "", placeholder: "e.g., Choose Prompt Collection / প্রম্পট কালেকশন" });
  const promptsHubSubtitleInput = el("input", { class: "input", value: s.promptsHubSubtitle || "", placeholder: "Subtitle for prompt library" });
  const boysTitleInput = el("input", { class: "input", value: s.boysSectionTitle || "", placeholder: "e.g., BOYS PROMPTS / ছেলেদের প্রম্পট" });
  const girlsTitleInput = el("input", { class: "input", value: s.girlsSectionTitle || "", placeholder: "e.g., GIRLS PROMPTS / মেয়েদের প্রম্পট" });

  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "Language & Typography Settings" }),
      el("span", { class: "badge badge-green", text: "Live Synced to Android" }),
    ]),
    el("div", { class: "form-grid" }, [
      field("Default App Language", langSelect),
      field("Active Font Family (Bundled locally in Android)", fontSelect),
      field("Global Font Scale", el("div", { class: "slider-row" }, [scaleSlider, scaleValLabel]), true),
      el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px;grid-column:1/-1" }, [
        allowSwitchCheck,
        "Allow users to switch between English and বাংলা inside Profile screen",
      ]),
    ]),
    previewCard,
    el("h3", { style: "margin:24px 0 12px;font-size:15px", text: "Customizable Headings & Descriptions (Optional)" }),
    el("div", { class: "form-grid" }, [
      field("Home Featured Heading", homeHeadingInput),
      field("Home Subtitle", homeSubtitleInput),
      field("Prompts Hub Title", promptsHubTitleInput),
      field("Prompts Hub Subtitle", promptsHubSubtitleInput),
      field("Boys Section Title", boysTitleInput),
      field("Girls Section Title", girlsTitleInput),
    ]),
    el("div", { class: "action-row", style: "margin-top:18px" }, [
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: "Save Language & Font Settings",
        onClick: async () => {
          try {
            await saveSettingsPatch(
              {
                defaultLanguage: langSelect.value,
                allowUserLanguageSwitch: allowSwitchCheck.checked,
                fontStyle: fontSelect.value,
                fontScale: Number(scaleSlider.value) || 1.0,
                homeHeading: homeHeadingInput.value.trim(),
                homeSubtitle: homeSubtitleInput.value.trim(),
                promptsHubTitle: promptsHubTitleInput.value.trim(),
                promptsHubSubtitle: promptsHubSubtitleInput.value.trim(),
                boysSectionTitle: boysTitleInput.value.trim(),
                girlsSectionTitle: girlsTitleInput.value.trim(),
              },
              `Updated language (${langSelect.value}) & font (${fontSelect.value})`
            );
          } catch (err) {
            showToast(err.message, "error");
          }
        },
      }),
    ]),
  ]);
}

/* =========================== AI TOOLS & HOME =========================== */

function renderAiToolsView() {
  const tools = [
    ["toolBgRemoverEnabled", "Background Remover", "Subject isolation card on Home & Editor"],
    ["toolPhotoEnhancerEnabled", "AI Photo Enhancer", "Clarity & optical sharpening tool"],
    ["toolBgChangerEnabled", "Background Changer", "Backdrop lighting swap tool"],
    ["toolStyleEditorEnabled", "AI Style Editor", "Editorial violet & cinema color grader"],
  ];

  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "AI Tools Visibility & Controls" }),
      el("span", { class: "badge badge-blue", text: "Live Synced" }),
    ]),
    ...tools.map(([key, name, desc]) =>
      switchRow(name, desc, state.settings[key] !== false, async (checked) => {
        try {
          await saveSettingsPatch({ [key]: checked }, `${checked ? "Enabled" : "Disabled"} ${name}`);
        } catch (err) {
          showToast(err.message, "error");
        }
      })
    ),
  ]);
}

function renderHomePageView() {
  return el("div", {}, [
    el("div", { class: "panel-card" }, [
      el("div", { class: "panel-header" }, [el("h3", { text: "Home Controls" })]),
      switchRow("Featured AI Editing Section", "Show the 2x2 Featured AI Editing grid on Home", state.settings.featuredSectionEnabled !== false, async (checked) => {
        await saveSettingsPatch({ featuredSectionEnabled: checked }, `Featured section ${checked ? "enabled" : "hidden"}`);
      }),
      switchRow("Maintenance Mode", "Lock app workspace with a maintenance notice (updates live)", state.settings.maintenanceMode === true, async (checked) => {
        await saveSettingsPatch({ maintenanceMode: checked }, `Maintenance mode ${checked ? "enabled" : "disabled"}`);
      }),
    ]),
    el("div", { class: "panel-card" }, [
      el("div", { class: "panel-header" }, [
        el("h3", { text: `Hero Banners (${state.banners.length})` }),
        el("button", { type: "button", class: "btn btn-primary btn-sm", text: "+ Add Banner", onClick: () => openBannerModal(null) }),
      ]),
      state.banners.length
        ? el("div", { class: "table-wrap" }, [
            el("table", {}, [
              el("thead", {}, [el("tr", {}, [el("th", { text: "Title" }), el("th", { text: "Badge" }), el("th", { text: "Status" }), el("th", { text: "Actions" })])]),
              el(
                "tbody",
                {},
                state.banners.map((b) =>
                  el("tr", {}, [
                    el("td", { style: "font-weight:600", text: b.title }),
                    el("td", { text: b.badgeText || "—" }),
                    el("td", {}, [el("span", { class: `badge ${b.active ? "badge-green" : "badge-amber"}`, text: b.active ? "Active" : "Hidden" })]),
                    el("td", {}, [
                      el("div", { class: "action-row" }, [
                        el("button", { type: "button", class: "btn btn-secondary btn-sm", text: "Edit", onClick: () => openBannerModal(b) }),
                        el("button", {
                          type: "button",
                          class: "btn btn-danger btn-sm",
                          text: "Delete",
                          onClick: async () => {
                            await deleteDoc(doc(db, "banners", b.id));
                            await logActivity("banner_deleted", "banner", b.id, `Deleted banner "${b.title}"`);
                            showToast("Banner deleted", "success");
                          },
                        }),
                      ]),
                    ]),
                  ])
                )
              ),
            ]),
          ])
        : el("div", { class: "empty-state", text: "No custom banners yet. Android displays the default hero banner." }),
    ]),
    el("div", { class: "panel-card" }, [
      el("div", { class: "panel-header" }, [
        el("h3", { text: `Announcements (${state.announcements.length})` }),
        el("button", { type: "button", class: "btn btn-primary btn-sm", text: "+ Add Announcement", onClick: () => openAnnouncementModal() }),
      ]),
      state.announcements.length
        ? el(
            "div",
            {},
            state.announcements.map((a) =>
              el("div", { class: "toggle-row" }, [
                el("div", {}, [
                  el("strong", { text: a.title }),
                  el("div", { style: "font-size:12px;color:var(--text-muted)", text: a.message }),
                ]),
                el("div", { class: "action-row" }, [
                  el("span", { class: `badge ${a.active ? "badge-green" : "badge-amber"}`, text: a.active ? "Active" : "Paused" }),
                  el("button", {
                    type: "button",
                    class: "btn btn-danger btn-sm",
                    text: "Delete",
                    onClick: async () => {
                      await deleteDoc(doc(db, "announcements", a.id));
                      await logActivity("announcement_deleted", "announcement", a.id, `Deleted announcement "${a.title}"`);
                      showToast("Announcement deleted", "success");
                    },
                  }),
                ]),
              ])
            )
          )
        : el("div", { class: "empty-state", text: "No announcements published." }),
    ]),
  ]);
}

function openBannerModal(existing = null) {
  const titleInput = el("input", { class: "input", value: existing?.title || "", placeholder: "Craft Studio-Grade Visuals" });
  const badgeInput = el("input", { class: "input", value: existing?.badgeText || "STUDIO V1.0" });
  const ctaInput = el("input", { class: "input", value: existing?.ctaLabel || "Open AI Editor" });
  const urlInput = el("input", { class: "input", value: existing?.imageUrl || "", placeholder: "https://..." });
  const fileInput = el("input", { class: "input", type: "file", accept: "image/jpeg,image/png,image/webp" });
  const activeCheck = el("input", { type: "checkbox", checked: existing ? existing.active !== false : true });

  openModal({
    title: existing ? "Edit Hero Banner" : "Add Hero Banner",
    body: el("div", { class: "form-grid" }, [
      field("Banner Title *", titleInput, true),
      field("Badge Label", badgeInput),
      field("CTA Button Label", ctaInput),
      field("Banner Image URL (HTTPS)", urlInput, true),
      field("Or Upload Image (Firebase Storage)", fileInput, true),
      el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px" }, [activeCheck, "Active on Android Home"]),
    ]),
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: "Save Banner",
          onClick: async () => {
            try {
              const title = titleInput.value.trim();
              if (!title) throw new Error("Title is required.");
              let imageUrl = requireSafeUrlOrEmpty(urlInput.value, "Banner Image URL");
              if (fileInput.files && fileInput.files[0]) {
                imageUrl = await uploadImageToStorage("banners", fileInput.files[0]);
              }
              const payload = {
                title,
                subtitle: "",
                badgeText: badgeInput.value.trim(),
                imageUrl,
                ctaLabel: ctaInput.value.trim(),
                ctaTarget: "editor",
                sortOrder: existing?.sortOrder ?? state.banners.length,
                active: activeCheck.checked,
                updatedAt: serverTimestamp(),
              };
              if (existing) {
                await updateDoc(doc(db, "banners", existing.id), payload);
                await logActivity("banner_updated", "banner", existing.id, `Updated banner "${title}"`);
              } else {
                const id = slugifyId(title, "banner");
                await setDoc(doc(db, "banners", id), { ...payload, createdAt: serverTimestamp() });
                await logActivity("banner_created", "banner", id, `Created banner "${title}"`);
              }
              showToast("Banner saved", "success");
              close();
            } catch (err) {
              showToast(err.message, "error");
            }
          },
        }),
    ],
  });
}

function openAnnouncementModal() {
  const titleInput = el("input", { class: "input", placeholder: "e.g., New Eid Prompt Pack Live!" });
  const msgInput = el("textarea", { class: "textarea", placeholder: "Short announcement shown on Home screen…" });
  const severitySelect = el(
    "select",
    { class: "select" },
    ["info", "update", "warning"].map((s) => el("option", { value: s, text: s.toUpperCase() }))
  );

  openModal({
    title: "Create Announcement",
    body: el("div", { class: "form-grid" }, [
      field("Title *", titleInput, true),
      field("Message *", msgInput, true),
      field("Type", severitySelect),
    ]),
    actions: [
      (close) => el("button", { type: "button", class: "btn btn-secondary", text: "Cancel", onClick: close }),
      (close) =>
        el("button", {
          type: "button",
          class: "btn btn-primary",
          text: "Publish",
          onClick: async () => {
            try {
              const title = titleInput.value.trim();
              const message = msgInput.value.trim();
              if (!title || !message) throw new Error("Title and message are required.");
              const id = slugifyId(title, "ann");
              await setDoc(doc(db, "announcements", id), {
                title,
                message,
                severity: severitySelect.value,
                active: true,
                createdAt: serverTimestamp(),
                updatedAt: serverTimestamp(),
              });
              await logActivity("announcement_created", "announcement", id, `Published announcement "${title}"`);
              showToast("Announcement published", "success");
              close();
            } catch (err) {
              showToast(err.message, "error");
            }
          },
        }),
    ],
  });
}

/* =========================== APP SETTINGS =========================== */

function renderSettingsView() {
  const s = state.settings;
  const nameInput = el("input", { class: "input", value: s.appName || "Jahid AI Studio" });
  const taglineInput = el("input", { class: "input", value: s.appTagline || "", placeholder: "AI PHOTO STUDIO" });
  const logoInput = el("input", { class: "input", value: s.appLogoUrl || "", placeholder: "https://..." });
  const verInput = el("input", { class: "input", value: s.appVersionDisplay || "v1.0" });
  const maintCheck = el("input", { type: "checkbox", checked: s.maintenanceMode === true });
  const maintMsg = el("input", { class: "input", value: s.maintenanceMessage || "", placeholder: "Scheduled maintenance message…" });
  const annCheck = el("input", { type: "checkbox", checked: s.announcementEnabled === true });
  const annText = el("input", { class: "input", value: s.announcementText || "", placeholder: "Short home announcement bar text…" });
  const supportInfoInput = el("input", { class: "input", value: s.supportInfo || "", placeholder: "Telegram handle or support notice" });
  const privacyUrlInput = el("input", { class: "input", value: s.privacyPolicyUrl || "", placeholder: "https://..." });
  const privacyTextInput = el("textarea", { class: "textarea", placeholder: "Full Privacy Policy text shown in Android dialog…" });
  privacyTextInput.value = s.privacyPolicyText || "";
  const aboutTextInput = el("textarea", { class: "textarea", placeholder: "About App text shown in Android dialog…" });
  aboutTextInput.value = s.aboutAppText || "";

  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [el("h3", { text: "App Content & Global Settings" })]),
    el("div", { class: "form-grid" }, [
      field("App Name Display", nameInput),
      field("App Version Display", verInput),
      field("App Tagline (Home header)", taglineInput),
      field("Support Info", supportInfoInput),
      field("App Logo URL (HTTPS)", logoInput, true),
      el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px;grid-column:1/-1" }, [maintCheck, "Enable Maintenance Mode"]),
      field("Maintenance Message", maintMsg, true),
      el("label", { style: "display:flex;align-items:center;gap:8px;font-size:13px;grid-column:1/-1" }, [annCheck, "Show Home Announcement Strip"]),
      field("Announcement Text", annText, true),
      field("Privacy Policy URL (optional web link)", privacyUrlInput, true),
      field("Privacy Policy Text (in-app dialog)", privacyTextInput, true),
      field("About App Text (in-app dialog)", aboutTextInput, true),
    ]),
    el("div", { class: "action-row", style: "margin-top:18px" }, [
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: "Save App Settings",
        onClick: async () => {
          try {
            const appName = nameInput.value.trim();
            if (!appName) throw new Error("App name cannot be empty.");
            await saveSettingsPatch(
              {
                appName,
                appTagline: taglineInput.value.trim(),
                appLogoUrl: requireSafeUrlOrEmpty(logoInput.value, "App Logo URL"),
                appVersionDisplay: verInput.value.trim(),
                maintenanceMode: maintCheck.checked,
                maintenanceMessage: maintMsg.value.trim(),
                announcementEnabled: annCheck.checked,
                announcementText: annText.value.trim(),
                supportInfo: supportInfoInput.value.trim(),
                privacyPolicyUrl: requireSafeUrlOrEmpty(privacyUrlInput.value, "Privacy Policy URL"),
                privacyPolicyText: privacyTextInput.value.trim(),
                aboutAppText: aboutTextInput.value.trim(),
              },
              "Updated global app settings"
            );
          } catch (err) {
            showToast(err.message, "error");
          }
        },
      }),
    ]),
  ]);
}

/* =========================== AUDIT LOG =========================== */

function renderActivityView() {
  return el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: `Admin Activity Audit Log (${state.logs.length})` }),
      el("span", { class: "badge badge-purple", text: "Immutable" }),
    ]),
    state.logs.length
      ? el("div", { class: "table-wrap" }, [
          el("table", {}, [
            el("thead", {}, [
              el("tr", {}, [
                el("th", { text: "Timestamp" }),
                el("th", { text: "Admin" }),
                el("th", { text: "Action" }),
                el("th", { text: "Summary" }),
              ]),
            ]),
            el(
              "tbody",
              {},
              state.logs.map((l) =>
                el("tr", {}, [
                  el("td", { text: formatTimestamp(l.createdAt) }),
                  el("td", { text: l.actorEmail }),
                  el("td", {}, [el("span", { class: "badge badge-blue", text: l.action })]),
                  el("td", { text: l.summary }),
                ])
              )
            ),
          ]),
        ])
      : el("div", { class: "empty-state", text: "No admin activity logged yet." }),
  ]);
}

/* =========================== ADMOB & ADS =========================== */

const AD_APP_ID_REGEX = /^ca-app-pub-[0-9]{16}~[0-9]{10}$/;
const AD_UNIT_ID_REGEX = /^ca-app-pub-[0-9]{16}\/[0-9]{10}$/;

function validateOptionalAdId(value, regex, label) {
  const cleaned = String(value || "").trim();
  if (!cleaned) return "";
  if (!regex.test(cleaned)) {
    throw new Error(`${label} must match AdMob format or be left blank.`);
  }
  return cleaned;
}

function sanitizeAdConfigPayload(merged) {
  const clampInt = (v, min, max, fallback) => {
    const n = parseInt(v, 10);
    return Number.isFinite(n) ? Math.max(min, Math.min(max, n)) : fallback;
  };
  return {
    liveAdsEnabled: merged.liveAdsEnabled === true,
    adsMasterEnabled: merged.adsMasterEnabled !== false,
    adsInMaintenanceMode: merged.adsInMaintenanceMode === true,
    bannerEnabled: merged.bannerEnabled !== false,
    nativeEnabled: merged.nativeEnabled !== false,
    interstitialEnabled: merged.interstitialEnabled !== false,
    rewardedEnabled: merged.rewardedEnabled !== false,
    bannerOnHome: merged.bannerOnHome !== false,
    bannerOnPrompts: merged.bannerOnPrompts !== false,
    nativeOnHome: merged.nativeOnHome !== false,
    nativeInPromptsGallery: merged.nativeInPromptsGallery !== false,
    interstitialOnGalleryOpen: merged.interstitialOnGalleryOpen !== false,
    interstitialOnProjectSave: merged.interstitialOnProjectSave !== false,
    interstitialCooldownSeconds: clampInt(merged.interstitialCooldownSeconds, 30, 3600, 90),
    interstitialMaxPerSession: clampInt(merged.interstitialMaxPerSession, 1, 20, 4),
    interstitialEveryNActions: clampInt(merged.interstitialEveryNActions, 1, 20, 3),
    nativeEveryNItems: clampInt(merged.nativeEveryNItems, 2, 20, 6),
    admobAppId: validateOptionalAdId(merged.admobAppId, AD_APP_ID_REGEX, "AdMob App ID"),
    bannerAdUnitId: validateOptionalAdId(merged.bannerAdUnitId, AD_UNIT_ID_REGEX, "Banner Ad Unit ID"),
    nativeAdUnitId: validateOptionalAdId(merged.nativeAdUnitId, AD_UNIT_ID_REGEX, "Native Ad Unit ID"),
    interstitialAdUnitId: validateOptionalAdId(merged.interstitialAdUnitId, AD_UNIT_ID_REGEX, "Interstitial Ad Unit ID"),
    rewardedAdUnitId: validateOptionalAdId(merged.rewardedAdUnitId, AD_UNIT_ID_REGEX, "Rewarded Ad Unit ID"),
    updatedBy: state.user?.uid || "",
    updatedAt: serverTimestamp(),
  };
}

async function saveAdConfigPatch(patch, summaryText) {
  const payload = sanitizeAdConfigPayload({
    ...DEFAULT_AD_CONFIG,
    ...state.adConfig,
    ...patch,
  });
  await setDoc(doc(db, "adConfig", "main"), payload, { merge: false });
  await logActivity("ad_config_updated", "adConfig", "main", summaryText);
  showToast(summaryText, "success");
}

function renderAdMobView() {
  const cfg = state.adConfig || DEFAULT_AD_CONFIG;

  const statusCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [
      el("h3", { text: "AdMob Safety & Global Controls" }),
      el("span", {
        class: `badge ${cfg.liveAdsEnabled ? "badge-amber" : "badge-green"}`,
        text: cfg.liveAdsEnabled ? "LIVE ADS ENABLED" : "TEST ADS MODE (SAFE)",
      }),
    ]),
    el("p", {
      style: "font-size:12px;color:var(--text-muted);margin:0 0 12px",
      text: "During development, leave 'Live Production Ads' OFF so the Android app always uses Google's official TEST ad unit IDs. Replace @string/admob_app_id in Android strings.xml before Play Store release.",
    }),
    switchRow(
      "Master Ads Switch",
      "Enable or pause all ad formats across the Android app",
      cfg.adsMasterEnabled !== false,
      (val) => saveAdConfigPatch({ adsMasterEnabled: val }, `Master ads set to ${val ? "ON" : "OFF"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Show Ads During Maintenance Mode",
      "Default OFF — keeps ads hidden when app maintenance mode is active",
      cfg.adsInMaintenanceMode === true,
      (val) => saveAdConfigPatch({ adsInMaintenanceMode: val }, `Maintenance ads set to ${val ? "ON" : "OFF"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Live Production Ads (Keep OFF until approved)",
      "Only enable after replacing Test App ID, adding app-ads.txt, and entering real Ad Unit IDs",
      cfg.liveAdsEnabled === true,
      (val) => saveAdConfigPatch({ liveAdsEnabled: val }, `Live ads mode set to ${val ? "ENABLED" : "TEST MODE"}`).catch((e) => showToast(e.message, "error"))
    ),
  ]);

  const formatsCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [el("h3", { text: "Ad Formats & Placements" })]),
    switchRow(
      "Banner Ads",
      "Non-intrusive bottom scrolling banners",
      cfg.bannerEnabled !== false,
      (val) => saveAdConfigPatch({ bannerEnabled: val }, `Banner ads ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Banner on Home Screen",
      "Show banner below Home feed sections",
      cfg.bannerOnHome !== false,
      (val) => saveAdConfigPatch({ bannerOnHome: val }, `Home banner ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Banner on Prompts Hub & Galleries",
      "Show banner at the bottom of prompt screens",
      cfg.bannerOnPrompts !== false,
      (val) => saveAdConfigPatch({ bannerOnPrompts: val }, `Prompts banner ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Native Ads",
      "Clearly labeled 'AD' cards separated from prompt items",
      cfg.nativeEnabled !== false,
      (val) => saveAdConfigPatch({ nativeEnabled: val }, `Native ads ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Native Ad on Home Screen",
      "Show one clearly separated native card below Popular Tools",
      cfg.nativeOnHome !== false,
      (val) => saveAdConfigPatch({ nativeOnHome: val }, `Home native ad ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Native Ads in Boys & Girls Galleries",
      "Insert full-width separated native card between rows",
      cfg.nativeInPromptsGallery !== false,
      (val) => saveAdConfigPatch({ nativeInPromptsGallery: val }, `Gallery native ads ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Interstitial Ads",
      "Shown only at natural transitions with strict frequency limits",
      cfg.interstitialEnabled !== false,
      (val) => saveAdConfigPatch({ interstitialEnabled: val }, `Interstitial ads ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Interstitial on Gallery Open",
      "Eligible when opening Boys or Girls gallery from the Hub",
      cfg.interstitialOnGalleryOpen !== false,
      (val) => saveAdConfigPatch({ interstitialOnGalleryOpen: val }, `Gallery-open interstitial ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Interstitial on Project Save",
      "Eligible after saving an edited project",
      cfg.interstitialOnProjectSave !== false,
      (val) => saveAdConfigPatch({ interstitialOnProjectSave: val }, `Project-save interstitial ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
    switchRow(
      "Rewarded Ads (Optional Only)",
      "Allows users to opt in to unlock bonus Studio Pro presets for the session",
      cfg.rewardedEnabled !== false,
      (val) => saveAdConfigPatch({ rewardedEnabled: val }, `Rewarded ads ${val ? "enabled" : "disabled"}`).catch((e) => showToast(e.message, "error"))
    ),
  ]);

  const cooldownInput = el("input", { class: "input", type: "number", min: "30", max: "3600", value: String(cfg.interstitialCooldownSeconds ?? 90) });
  const maxSessionInput = el("input", { class: "input", type: "number", min: "1", max: "20", value: String(cfg.interstitialMaxPerSession ?? 4) });
  const everyActionsInput = el("input", { class: "input", type: "number", min: "1", max: "20", value: String(cfg.interstitialEveryNActions ?? 3) });
  const nativeEveryInput = el("input", { class: "input", type: "number", min: "2", max: "20", value: String(cfg.nativeEveryNItems ?? 6) });

  const appIdInput = el("input", { class: "input", value: cfg.admobAppId || "", placeholder: "Leave blank for Test App ID (ca-app-pub-XXXX~YYYY)" });
  const bannerIdInput = el("input", { class: "input", value: cfg.bannerAdUnitId || "", placeholder: "Leave blank for Test Banner ID (ca-app-pub-XXXX/YYYY)" });
  const nativeIdInput = el("input", { class: "input", value: cfg.nativeAdUnitId || "", placeholder: "Leave blank for Test Native ID (ca-app-pub-XXXX/YYYY)" });
  const interIdInput = el("input", { class: "input", value: cfg.interstitialAdUnitId || "", placeholder: "Leave blank for Test Interstitial ID (ca-app-pub-XXXX/YYYY)" });
  const rewardedIdInput = el("input", { class: "input", value: cfg.rewardedAdUnitId || "", placeholder: "Leave blank for Test Rewarded ID (ca-app-pub-XXXX/YYYY)" });

  const configFormCard = el("div", { class: "panel-card" }, [
    el("div", { class: "panel-header" }, [el("h3", { text: "Frequency Limits & Configurable AdMob IDs" })]),
    el("div", { class: "form-grid" }, [
      field("Interstitial Cooldown (30–3600 sec)", cooldownInput),
      field("Max Interstitials / Session (1–20)", maxSessionInput),
      field("Show Every N Transitions (1–20)", everyActionsInput),
      field("Native Ad Every N Prompts (2–20)", nativeEveryInput),
      field("AdMob App ID (optional production)", appIdInput, true),
      field("Banner Ad Unit ID", bannerIdInput, true),
      field("Native Ad Unit ID", nativeIdInput, true),
      field("Interstitial Ad Unit ID", interIdInput, true),
      field("Rewarded Ad Unit ID", rewardedIdInput, true),
    ]),
    el("div", { class: "action-row", style: "margin-top:14px" }, [
      el("button", {
        type: "button",
        class: "btn btn-primary",
        text: "Save AdMob Configuration",
        onClick: async (e) => {
          const btn = e.currentTarget;
          btn.disabled = true;
          try {
            await saveAdConfigPatch(
              {
                interstitialCooldownSeconds: cooldownInput.value,
                interstitialMaxPerSession: maxSessionInput.value,
                interstitialEveryNActions: everyActionsInput.value,
                nativeEveryNItems: nativeEveryInput.value,
                admobAppId: appIdInput.value,
                bannerAdUnitId: bannerIdInput.value,
                nativeAdUnitId: nativeIdInput.value,
                interstitialAdUnitId: interIdInput.value,
                rewardedAdUnitId: rewardedIdInput.value,
              },
              "Saved AdMob frequency limits & IDs"
            );
          } catch (err) {
            showToast(err.message, "error");
          } finally {
            btn.disabled = false;
          }
        },
      }),
    ]),
  ]);

  return el("div", {}, [statusCard, formatsCard, configFormCard]);
}

function field(label, inputEl, full = false) {
  return el("div", { class: `form-field${full ? " full" : ""}` }, [
    el("label", { text: label }),
    inputEl,
  ]);
}

function switchRow(title, subtitle, checked, onChange) {
  const input = el("input", {
    type: "checkbox",
    checked,
    onChange: (e) => onChange(e.target.checked),
  });
  return el("div", { class: "toggle-row" }, [
    el("div", {}, [
      el("strong", { text: title }),
      el("div", { style: "font-size:12px;color:var(--text-muted)", text: subtitle }),
    ]),
    el("label", { class: "switch" }, [input, el("span")]),
  ]);
}

function navigate(routeId) {
  state.activeRoute = routeId;
  buildSidebar();
  render();
}

function render() {
  if (!state.user) return;
  const activeItem = MENU_ITEMS.find((i) => i.id === state.activeRoute) || MENU_ITEMS[0];
  pageTitle.textContent = activeItem.label;
  clear(content);

  let view;
  switch (state.activeRoute) {
    case "dashboard":
      view = renderDashboard();
      break;
    case "prompts":
      view = renderPromptsView(null);
      break;
    case "boys":
      view = renderPromptsView("boys");
      break;
    case "girls":
      view = renderPromptsView("girls");
      break;
    case "categories":
      view = renderCategoriesView();
      break;
    case "users":
      view = renderUsersView();
      break;
    case "social_links":
      view = renderSocialLinksView();
      break;
    case "developer":
      view = renderDeveloperProfileView();
      break;
    case "language_fonts":
      view = renderLanguageFontsView();
      break;
    case "ai_tools":
      view = renderAiToolsView();
      break;
    case "home_page":
      view = renderHomePageView();
      break;
    case "admob":
      view = renderAdMobView();
      break;
    case "settings":
      view = renderSettingsView();
      break;
    case "activity":
      view = renderActivityView();
      break;
    default:
      view = renderDashboard();
  }
  content.appendChild(view);
}

/* =========================== AUTH EVENTS =========================== */

document.getElementById("google-login-btn").addEventListener("click", async () => {
  loginError.classList.add("hidden");
  try {
    const provider = new GoogleAuthProvider();
    await signInWithPopup(auth, provider);
  } catch (err) {
    loginError.textContent = err.message || "Google Sign-In failed.";
    loginError.classList.remove("hidden");
  }
});

async function handleSignOut() {
  stopListeners();
  await signOut(auth);
}

document.getElementById("sidebar-logout-btn").addEventListener("click", handleSignOut);
document.getElementById("denied-logout-btn").addEventListener("click", handleSignOut);
document.getElementById("menu-toggle").addEventListener("click", () => toggleSidebar());
sidebarOverlay.addEventListener("click", () => toggleSidebar(false));

onAuthStateChanged(auth, async (user) => {
  if (!user) {
    stopListeners();
    state.user = null;
    loginScreen.classList.remove("hidden");
    deniedScreen.classList.add("hidden");
    appShell.classList.add("hidden");
    return;
  }

  const allowed = await isAuthorizedAdmin(user);
  if (!allowed) {
    stopListeners();
    state.user = null;
    loginScreen.classList.add("hidden");
    appShell.classList.add("hidden");
    deniedScreen.classList.remove("hidden");
    document.getElementById("denied-message").textContent =
      `Signed in as ${user.email}, which is not authorized as an administrator.`;
    return;
  }

  state.user = user;
  adminEmailText.textContent = user.email || "Admin";
  adminAvatar.textContent = (user.displayName || user.email || "JE").slice(0, 2).toUpperCase();
  loginScreen.classList.add("hidden");
  deniedScreen.classList.add("hidden");
  appShell.classList.remove("hidden");
  buildSidebar();
  startListeners();
  render();
  await logActivity("admin_login", "auth", user.uid, `Admin logged in (${user.email})`);
});
