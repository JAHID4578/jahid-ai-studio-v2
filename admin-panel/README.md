# JAHID AI STUDIO — Web Admin Panel

Responsive Dark Navy, Black & Purple SaaS Admin Dashboard synced in real time with the **JAHID AI STUDIO** Android application via Firebase Authentication, Cloud Firestore, and Firebase Storage.

## Connected Firebase Project
- **Project ID:** `gen-lang-client-0855796872`
- **Named Firestore Database:** `ai-studio-android-jahidais-887ce2d4-e27b-4f09-9cf4-6b699767905e`
- **Storage Bucket:** `gen-lang-client-0855796872.firebasestorage.app`
- **Bootstrap Admin Email:** `mdjahid866372@gmail.com` (`email_verified == true` required)

## Firestore Collections
- `users` — Registered Google Sign-In users (`active`, `blocked`, `blockReason`, `createdAt`, `lastSeenAt`)
- `admins` — Authorized admin roster (`role: "owner" | "admin"`, `active: true`)
- `prompts` — Boys & Girls AI photo prompts (`language: "en" | "bn" | "both"`, `popular`, `featured`, `published`, `sortOrder`, `imageUrl`)
- `categories` — Dynamic prompt categories (`audience: "boys" | "girls" | "both"`, `sortOrder`, `enabled`)
- `socialLinks` — Social & support buttons synced to Developer Profile (`youtube`, `facebook`, `tiktok`, `telegram_channel`, `telegram_support`, `custom`)
- `developerProfile/main` — Developer name, title, photo URL, biography, and app description
- `appSettings/main` — Default language (`en` / `bn`), user language toggle, font style & scale, customizable headings, maintenance mode, announcements, support info, Privacy Policy URL/text, About App text, and AI tool toggles
- `banners` — Home hero banners
- `announcements` — Home announcement cards
- `adConfig/main` — Google AdMob remote controls (`liveAdsEnabled` defaults to `false`, per-format/placement toggles, frequency limits, validated Ad Unit IDs)
- `admin_activity_logs` — Immutable append-only audit trail

## Features Included
- **Dashboard Home:** Total users, active users, blocked users, total prompts, boys/girls counts, active AI tools, live SVG distribution chart, recent prompts, recent activity.
- **Prompt Management:** Add, edit, delete, publish/unpublish, feature, popular flag, reorder (`↑`/`↓`), Bengali & English prompt text, category filters, search (without losing input focus), Firebase Storage (`prompts/`) or HTTPS image URL.
- **Social Links & Developer Profile:** Manage links (enable/disable/edit/delete) and developer avatar (`developer/` Storage upload or HTTPS URL), bio, and app description.
- **User Management:** Search users (focus-safe), filter All/Active/Blocked, view individual user details modal, block/unblock (with optional reason enforced by backend Firestore & Storage rules), activate/deactivate.
- **Language & Typography:** Default language (`en` / `bn`), allow user switch toggle, 5 bundled fonts (`space_grotesk`, `outfit`, `plus_jakarta_sans`, `hind_siliguri`, `noto_sans_bengali`), font scale slider, live EN + বাংলা preview, customizable headings.
- **AdMob & Ads Controls:** Safe Test Ads mode by default (`liveAdsEnabled: false`), master & maintenance-mode ad switches, format/placement toggles (Banner, Native, Interstitial, Rewarded), frequency caps, and regex-validated configurable AdMob IDs.
- **App Content & Settings:** Tagline, logo URL, version display, maintenance mode, announcement strip, support info, Privacy Policy URL & full text, About App text.

## Required Firebase Console Setup
1. **Authentication → Sign-in method:** Enable **Google** provider and add your Hosting domain / `localhost` to **Authorized domains**.
2. **Firebase Storage:** Enable Storage (for uploading prompt previews under `prompts/`, banners under `banners/`, and developer avatars under `developer/`). Alternatively, HTTPS image URLs work without Storage enabled.
3. **Deploy Hosting & Storage Rules (optional CLI):**
   ```bash
   firebase deploy --only storage,hosting --project gen-lang-client-0855796872
   ```
   (Firestore rules are deployed directly via `firestore.rules`.)
4. **Adding Another Admin:** Create a document at `/admins/{uid}` with `uid`, `email`, `role: "admin"`, `active: true`, `createdAt`, `updatedAt`.
