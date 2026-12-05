# NAMMA HUB – ALL-IN-ONE SUPER APP

## COMPLETE MASTER DEVELOPMENT PROMPT

Act as a Principal Android Architect, Senior Kotlin Developer, UI/UX Designer, Security Engineer, AdMob Specialist and Google Play Release Engineer.

Build a complete, professional, production-ready Android Super App named:

**NAMMA HUB**

**TAGLINE:** Everything You Need in One App.

**BRAND:** NAMMA HUB

**APPLICATION TYPE:** All-in-One Utility + Rewards + Entertainment + Community App.

**TARGET AUDIENCE:** General public in India, especially Tamil Nadu.

**LANGUAGES:** Tamil and English, with complete language switching.

---

## 1. STRICT TECHNOLOGY REQUIREMENTS

- Kotlin
- Jetpack Compose
- Material 3
- MVVM Architecture
- Clean Architecture
- Room Database
- DataStore Preferences
- Navigation Compose
- Coroutines and Flow
- Android Studio
- Minimum Android SDK 24
- Target latest stable Play Store supported SDK.

**STRICTLY PROHIBITED:**
- Firebase
- Firebase Authentication
- Firebase Firestore
- Firebase Analytics
- Firebase Cloud Messaging
- Google Sign-In
- Mandatory Google account login.

No Firebase configuration files or dependencies. Use offline-first architecture.

---

## 2. AUTHENTICATION SYSTEM

Create:
- Splash Screen
- Welcome Screen
- User Registration
- Phone Number Login
- Four-digit PIN
- Guest Mode
- Local Profile
- Edit Profile
- Logout
- Local PIN reset with appropriate device-local security.

**IMPORTANT:** This version uses local authentication only. Do not claim OTP verification. Do not claim cloud account recovery. Clearly inform users that uninstalling or clearing app data may remove their local account.

---

## 3. HOME DASHBOARD

Create a beautiful customizable home dashboard. Include:
- Welcome message
- User profile avatar
- Points balance
- Daily rewards
- Search bar
- Quick action shortcuts
- Featured content
- Popular tools
- Latest updates
- Recently used features
- Notifications inbox
- App announcements stored locally.

Design a modern, card-based responsive layout.

---

## 4. EARNING AND REWARDS MODULE

Create:
- Rewards Dashboard
- Points Wallet
- Reward History
- Daily Check-in
- Daily Streaks
- Quiz Rewards
- Eligible Task Rewards
- Rewarded Ad Integration
- Points Activity History
- Reward Rules
- Reward Limits.

Keep points as non-cash in-app points. Never promise guaranteed money for watching advertisements. Implement reward eligibility and duplicate-reward prevention. For production reward validation, use an appropriate trusted verification architecture. Local-only points must not be represented as fraud-proof or cash-redeemable.

---

## 5. UTILITY TOOLS MODULE

Implement fully functional tools:
- Calculator
- Scientific Calculator
- Age Calculator
- Date Calculator
- Unit Converter
- Length Converter
- Weight Converter
- Temperature Converter
- Area Converter
- Land Calculator
- Cent to Square Feet
- Acre to Cent
- Ground Converter
- Percentage Calculator
- EMI Calculator
- Simple Interest Calculator
- Compound Interest Calculator
- GST Calculator
- Discount Calculator
- Currency Calculator with manually entered rates
- QR Code Generator
- QR Code Scanner
- Barcode Scanner
- PDF Viewer
- PDF Tools
- Image Compressor
- Notes
- To-do List
- Stopwatch
- Timer.

All offline-compatible tools must work without internet. Clearly identify tools that require internet or external services.

---

## 6. KNOWLEDGE AND LEARNING MODULE

Create:
- General Knowledge
- Tamil GK
- English GK
- Daily Quiz
- Multiple Choice Questions
- Educational Facts
- Science Facts
- Technology Facts
- History
- Geography
- Computer Knowledge
- Learning Categories
- Quiz Score History.

Store bundled educational content locally.

---

## 7. ENTERTAINMENT MODULE

Create:
- Short Video Feed UI
- Video Categories
- Image Gallery
- Daily Facts
- Quotes
- Tamil Entertainment Content
- Share Content
- Save Favorites.

Do not scrape or illegally redistribute third-party content. For online video feeds, use a properly licensed content source or user-provided content.

---

## 8. LOCAL SERVICES MODULE

Create:
- Local Business Directory
- Shop Listings
- Service Categories
- Job Information
- Education Information
- Contact Details
- Location Search
- Call Business
- Share Business
- Add to Favorites.

Use manually bundled sample data initially. Do not display fabricated live listings or availability.

---

## 9. COMMUNITY MODULE

Create:
- Community Guidelines
- User Suggestions
- Feedback Form
- Report a Problem
- Contact Support
- Frequently Asked Questions
- Share App.

For multi-user chat, live posting or public profiles, prepare a future backend integration interface. Do not fake online communication in an offline application.

---

## 10. PERSONAL PRODUCTIVITY

Create:
- Personal Notes
- Daily Planner
- Task Manager
- Reminders
- Expense Tracker
- Shopping List
- Favorite Items
- History.

Use Room Database and local notifications where appropriate.

---

## 11. PROFILE AND SETTINGS

Create:
- User Profile
- Profile Photo
- Display Name
- Language Selector
- Tamil / English
- Dark Mode
- Light Mode
- Notification Settings
- Privacy Policy
- Terms and Conditions
- About App
- App Version
- Clear Local Data
- Logout.

---

## 12. GOOGLE ADMOB MONETIZATION

Integrate the official Google Mobile Ads SDK. Ad formats:
- Banner Ads
- Rewarded Ads
- Interstitial Ads
- App Open Ads.

Requirements:
- Use official Google test ad IDs during development.
- Keep production IDs configurable.
- Never click your own ads.
- Never encourage accidental clicks.
- Use rewarded ads only with explicit user consent.
- Respect frequency limits.
- Follow Google AdMob policies.
- Implement ad loading, failure and retry states.
- Add consent and privacy handling where required.
- Do not guarantee advertising revenue.

---

## 13. UI AND BRAND DESIGN

Brand: NAMMA HUB. Tagline: Everything You Need in One App.

Theme:
- Premium Blue
- Purple
- White
- Subtle Cyan accents.

Create:
- Original app logo
- Adaptive launcher icon
- Splash screen
- Welcome screen
- Login screen
- Dashboard
- Navigation bar
- Feature icons
- Reward cards
- Wallet screens
- Profile screens
- Dark theme
- Light theme.

Design style: Modern, clean, friendly, attractive, accessible and easy for ordinary people. Use appropriate Tamil fonts and ensure Tamil text rendering is correct.

---

## 14. DATABASE ARCHITECTURE

Create Room entities and DAOs for:
- LocalUser
- UserPreferences
- WalletPoints
- RewardTransactions
- DailyCheckIns
- QuizQuestions
- QuizResults
- Notes
- Tasks
- ExpenseRecords
- Favorites
- LocalBusinessListings
- DownloadedContent
- AppSettings.

Implement:
- Repository pattern
- Database migrations
- Input validation
- Error handling
- Local backup/export where appropriate.

---

## 15. SECURITY AND PRIVACY

- Never store PIN in plain text.
- Use a salted, secure PIN hashing mechanism.
- Use Android Keystore for appropriate encryption keys.
- Avoid unnecessary Android permissions.
- Use Android Photo Picker.
- Validate all inputs.
- Protect sensitive local data.
- Explain local-only account limitations.
- Never claim local rewards are server-verified.
- Provide privacy policy and data deletion options.

---

## 16. FUTURE EXTENSIBILITY

Design modular interfaces for optional future integration of:
- Custom REST API
- Independent backend
- Verified reward processing
- Cloud synchronization
- Multi-device accounts
- Push notifications
- Online content management
- Business listing management.

Do not add Firebase. Do not implement fake backend features.

---

## 17. PERFORMANCE AND TESTING

Perform:
- Unit tests
- Room database tests
- UI tests
- Login tests
- Points calculation tests
- Reward duplicate tests
- Ad loading tests
- Tamil language tests
- Offline functionality tests
- Dark mode tests
- Accessibility tests.

Resolve:
- Gradle errors
- Kotlin errors
- Compose errors
- Manifest errors
- Runtime crashes
- Memory leaks.

---

## 18. REQUIRED FINAL DELIVERABLES

Generate:
1. Complete Android Studio project.
2. Complete Kotlin source code.
3. All application modules.
4. Complete UI screens.
5. Original app logo.
6. Adaptive launcher icons.
7. Splash screen.
8. Room database.
9. AdMob test integration.
10. Tamil and English translations.
11. Privacy Policy.
12. Terms and Conditions.
13. Unit tests.
14. UI tests.
15. README documentation.
16. APK release build.
17. AAB Play Store build.
18. Play Store listing.
19. Screenshots.
20. Complete build instructions.

Do not deliver a collection of empty screens or placeholder buttons. Every advertised offline feature must actually work. If a feature requires an online backend, clearly label it as future functionality instead of pretending it works.

---

## 19. DEVELOPMENT PHASES

PHASE 1: Project architecture and setup.
PHASE 2: Brand logo, splash and design system.
PHASE 3: Login and local database.
PHASE 4: Home dashboard and navigation.
PHASE 5: Rewards and points wallet.
PHASE 6: Utility tools.
PHASE 7: Learning and quiz.
PHASE 8: Entertainment and local services.
PHASE 9: Productivity and profile.
PHASE 10: AdMob integration.
PHASE 11: Security and complete testing.
PHASE 12: APK, AAB and Play Store preparation.

Start by creating the architecture and complete project structure. Then implement each phase in order.

After each phase:
- Compile the project.
- Run relevant tests.
- Fix errors.
- Report completed and pending modules.

Never claim a build or test succeeded unless it was actually executed.

## FINAL GOAL

Deliver NAMMA HUB as a beautiful, reliable, offline-first Android Super App with Tamil and English support, local rewards, useful tools and Google AdMob monetization, without Firebase.
