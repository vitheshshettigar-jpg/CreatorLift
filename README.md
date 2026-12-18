# CreatorLift — Pocket Creator Growth Assistant

**CreatorLift** is a modern Android application built with **Kotlin** and **Jetpack Compose (Material 3)** for beginner and small-city content creators in India. It brings content ideation, trend discovery, scheduling with local reminders, growth insights, subscription management, and brand collaboration tools into one offline-friendly mobile studio.

---

## Key App Features

### 1. Authentication & Security
- **Splash Screen:** Branded launch screen with automatic session & onboarding check.
- **Email/Password Auth:** Registration, Login, and Forgot Password powered by **Firebase Authentication**.
- **Permanent Account Deletion:** Re-authentication-safe account & user-data deletion inside Settings.
- **Owner-Only Security Rules:** Complete [`firestore.rules`](firestore.rules) isolating every user's private records by `request.auth.uid`.

### 2. Personalized Creator Onboarding
- 3-step onboarding flow capturing:
  - Creator / Channel Name
  - Primary Platform (`Instagram Reels`, `YouTube / Shorts`, `Instagram + YouTube`, `ShareChat / Moj / Josh`, `LinkedIn`)
  - Content Niche (`Tech & Gadgets`, `Education & Study Tips`, `Cooking & Street Food`, `Comedy & Daily Skits`, `Personal Finance`, etc.)
  - Preferred Language (**English**, **Hindi**, **Kannada**)
  - Target Audience, Current Follower Range, and Main Creator Goal
- Editable anytime from **Settings → Personal Details → Edit**.

### 3. Creator Dashboard (`Home`)
- Personalized welcome header with niche & platform pill.
- Glossy **Subscription & Daily AI Quota** hero card with live usage progress bar.
- **Bento Quick Access Grid** for AI Studio, Discover, Planner, Insights, Brand Collab, and Weekly AI Plan (with `PRO` / `ELITE` lock badges).
- Daily Idea Spark and clearly-labeled sample growth/trend preview.

### 4. AI Studio (`AI Studio`)
- **AI Content Idea Generator:** Generates tailored ideas with Title, Hook, Description, Suggested Format, and Call-to-Action based on niche, audience, platform, and language.
- **AI Caption & Hook Generator:** Generates Instagram captions, YouTube descriptions, Reels hooks, hashtag sets, and CTAs.
- **One-Tap Copy & Offline Save:** Copy any output to clipboard or save to the **Saved** tab backed by **Room Database** (`saved_ai_items`) + Firestore sync.
- **Secure Architecture:** Supports calling a Firebase Cloud Function proxy ([`functions/index.js`](functions/index.js)) so no Gemini API key is ever embedded in the APK, with an offline **Demo AI Mode** fallback.

### 5. Trending Topics & Discovery (`Discover`)
- Browse trending topics by niche, search by keyword or `#hashtag`, and filter by **Rising** trends.
- Copy hashtag packs or jump directly into **AI Studio**.
- Clearly distinguishes sample/demo trend data from live API data, with **Creator Pro** gating for advanced niche trends.

### 6. Content Planner & Local Reminders (`Planner`)
- Schedule posts with Material 3 `DatePickerDialog`, platform tags, and notes.
- Track content status across **Planned**, **In Progress**, and **Completed**.
- Schedule local reminder notifications via **WorkManager** (`ContentReminderWorker`) with Android 13+ notification permission support; persisted offline in **Room Database** (`content_plans`).

### 7. Creator Insights & Charts (`Insights`)
- Displays Follower Count, 7-Day Reach, Engagement Rate, and Top Performing Content.
- Interactive **Follower Growth** (line chart) and **Daily Reach Breakdown** (column chart) built with **Vico Compose M3**.
- Clearly labels sample/demo analytics when no external social media API is connected.

### 8. Brand Collaboration Hub (`Brand Collab`)
- **Media Kit:** Store creator bio, contact email, and Reel / Story / Combo rates in ₹ INR.
- **Pitch Email Generator:** Generate brand outreach emails from Free & Pro templates and launch the device's email app directly via Android `mailto:` intent.
- **Deals Tracker:** Save brand contacts, proposed rates, and track deal status (`Prospect`, `Pitched`, `In Talks`, `Confirmed`, `Completed`) offline in **Room Database** (`brand_collaborations`).

### 9. Subscription System (Demo Subscription Mode)
| Feature / Limit | Free Plan | Creator Pro (Demo) | Creator Elite (Demo) |
| :--- | :---: | :---: | :---: |
| Daily AI Content Ideas | 3 / day | 15 / day | 50 / day |
| Daily AI Captions & Hooks | 3 / day | 15 / day | 50 / day |
| Content Planner & Reminders | Basic | Full | Full |
| Pro Niche Trends & Collab Templates | Locked | Unlocked | Unlocked |
| Creator Insights & Charts | Locked | Unlocked | Unlocked |
| Weekly AI Plan & Priority Strategy | Locked | Locked | Unlocked |

- Plan limits are configurable from Firestore (`subscription_plans`) and reset daily.
- Includes a **Demo Subscription Mode** switcher for testing without real payment processing, plus a clean `PaymentGatewayAdapter` abstraction for future billing integration.

### 10. Regional Languages, Themes & Settings
- **In-App Language Switching:** Live UI and AI output support for **English**, **Hindi (हिन्दी)**, and **Kannada (ಕನ್ನಡ)** + localized `values-hi` / `values-kn` Android resources.
- **Settings & Account (Top-right ⚙️ in Profile):** Personal Details, **System Default / Light Mode / Dark Mode** switcher, Subscription management & cancellation to Free Plan, **Privacy Policy**, **Terms & Conditions**, Sign Out, and Permanent Account Deletion.

---

## Architecture & Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Architecture:** MVVM (`ViewModel` + `StateFlow`) with Repository pattern and `AppContainer`
- **Backend Services:** Firebase Authentication, Cloud Firestore, Firebase Cloud Functions (Node.js)
- **Local Persistence & Jobs:** Room Database (v3), SharedPreferences, WorkManager
- **Networking & Charts:** Retrofit, OkHttp, Gson, Vico Compose M3 (`2.1.3`)
- **Testing:** JUnit unit tests (`SubscriptionModelsTest`, `LocalDemoAiGeneratorTest`, `DomainEnumsTest`)

```text
app/src/main/java/com/example/creatorlift/
├── core/           # UiState, ThemePreferences, LocalizedStrings, ContentReminderWorker
├── data/           # Room DB/DAOs, Retrofit AiBackendService, LocalDemoAiGenerator, Repositories
├── domain/         # Models for Auth, CreatorProfile, Subscription, AI, Trends, Planner, Insights, Collab
└── ui/             # Compose Theme, Frosted-Glass Components, Navigation & Feature Screens
```

---

## Setup & Build Instructions

1. **Clone the repository:**
   ```bash
   git clone https://github.com/vitheshshettigar-jpg/CreatorLift.git
   ```
2. **Configure Firebase:**
   - Create a Firebase project and enable **Email/Password Authentication** and **Cloud Firestore**.
   - Register the Android app (`com.example.creatorlift`) and place your `google-services.json` inside `app/`.
   - *(Without `google-services.json`, the app still builds and runs in Local Demo Auth Mode.)*
3. **Deploy Firestore Security Rules:**
   ```bash
   npx -y firebase-tools@latest deploy --only firestore:rules
   ```
4. **Run Unit Tests & Build APK:**
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
