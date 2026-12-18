# CreatorLift

**CreatorLift** is a Kotlin & Jetpack Compose Android app built as a creator-growth assistant for beginner and small content creators (especially from smaller cities in India).

## Features
- **Authentication & Onboarding:** Firebase Auth (Email/Password) + 3-step creator onboarding (platform, niche, language, audience, follower range, goal).
- **Subscription System (Demo Mode):** Free, Creator Pro, and Creator Elite tiers with backend-configurable limits in Firestore (`subscription_plans`), daily AI usage tracking, and feature gates.
- **Creator Dashboard:** Personalized greeting, active plan & daily AI quota hero card, Bento Quick Access grid, and idea/trend previews.
- **AI Studio:** Content idea generator, Instagram captions, YouTube descriptions, Reels hooks, hashtags, and offline Room persistence (`saved_ai_items`), supporting **English**, **Hindi**, and **Kannada**.
- **Discover Trends:** Niche-filtered trending topics with Pro gating and clear separation between sample/demo data and live API data.
- **Content Planner & Reminders:** Schedule content with Material 3 DatePicker, status tracking (`Planned`, `In Progress`, `Completed`), Room persistence, and **WorkManager** local notifications.
- **Creator Insights:** Follower, reach, and engagement metrics with **Vico** Compose M3 charts (clearly labeled demo analytics when no external platform API is connected).
- **Brand Collaboration Hub:** Creator Media Kit & rate card, pitch email generator with `mailto:` email intent, and deals tracker.
- **Settings & Account:** Live theme switching (`System Default`, `Light Mode`, `Dark Mode`), Personal Details, Subscription control, Privacy Policy, Terms & Conditions, and permanent account deletion.

## Tech Stack
- **UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Architecture:** MVVM with Repository pattern
- **Backend & Auth:** Firebase Authentication, Cloud Firestore, Firebase Cloud Functions (`functions/`)
- **Offline & Background:** Room Database, WorkManager
- **Networking & Charts:** Retrofit, OkHttp, Vico Compose M3

## Setup Instructions
1. Create a Firebase project and enable **Email/Password Authentication** and **Cloud Firestore**.
2. Register an Android app with package name `com.example.creatorlift` and place `google-services.json` inside `app/`.
3. Deploy Firestore rules:
   ```bash
   npx -y firebase-tools@latest deploy --only firestore:rules
   ```
4. *(Optional)* Deploy `functions/` with your `GEMINI_API_KEY` secret and set `AiBackendService.CONFIGURED_BACKEND_URL` to enable live Gemini AI.
5. Open the project in Android Studio and run `app`.
