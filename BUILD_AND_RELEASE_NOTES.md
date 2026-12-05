# NAMMA HUB — BUILD AND PLAY-READY ADDENDUM

The owner has a Google Play Console account and wants the app built and prepared for publishing.
Do NOT upload anything to Google Play yet. The voice manager will review the verified build first.
Never publish, create a Play app, or change any external account yourself.

## Identity
- Brand: NAMMA HUB
- Tagline: Everything You Need in One App.
- Package / applicationId: `com.nammahub.app`
- versionCode: 1
- versionName: 1.0.0
- minSdk 24
- compileSdk / targetSdk: latest stable available in the local toolchain (prefer 35 or 36 if the SDK supports it; otherwise use the highest that builds, and say which was used).

## Build outputs
- Debug APK.
- Signed release APK.
- Signed release AAB (for Play).
- Use a NEW local upload keystore generated for this app, stored OUTSIDE the project at
  `~/.namma-hub-signing/` with permissions 600, and a local `credentials.txt` beside it.
  Never commit the keystore or passwords to the project or any repository.
- Verify the release artifacts with `apksigner verify` and `aapt2 dump badging`.
- Copy only the verified release APK to `/storage/emulated/0/Download/` with a unique name
  like `namma-hub-1.0.0-release.apk`; do not overwrite existing files.

## Play Store preparation (local only)
- Tamil + English store listing text (title, short description, full description).
- Feature graphic 1024x500.
- At least 4 phone screenshots (1080x1920 or similar), showing real working screens.
- Privacy policy and Terms as local HTML documents (Tamil + English), with placeholders
  for a public URL the owner must host later.
- Data safety draft and ads declaration draft (AdMob test IDs only; production IDs placeholders).
- Content rating questionnaire draft.
- App icon and adaptive icons.
- README with exact build and upload instructions.
- A short Tamil report: what was built, what was actually tested, what remains, and any blockers.

## Honesty
- Do not claim a test or build passed unless it was executed in this environment.
- Clearly label features that need a backend or internet as future functionality.
- Do not add Firebase, paid services, or production ad IDs.
- Do not delete or modify files in the existing `vinothboysvlogs-jarvis` project.
