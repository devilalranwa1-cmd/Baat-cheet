# BaatCheet

A modern Android social chat, voice calling, and video calling app built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, and **Room**. Includes a coin wallet, recharge packs, virtual gifting, daily rewards, and a configurable platform earnings dashboard.

> **Demo Mode Notice:** This public repository runs fully offline on-device using a local Room database so anyone can build and explore every screen without backend keys. Live multi-user messaging, real-time audio/video calling (e.g., WebRTC / Agora / ZegoCloud), and real-money payments (Google Play Billing / UPI gateway) are **not** bundled here and must be wired to your own backend before production release.

## Features

- **Discover Lounge** — Responsive host grid with category filters (`All`, `Online`, `Hindi`, `Regional`, `New`, `Favorites`), online status indicators, verified badges, favorite toggles, and quick voice/video call triggers.
- **Host Profile & Safety Sheet** — View bio, city, language, ratings, per-message/per-minute coin rates, plus **Block** and **Report** moderation actions.
- **Pay-Per-Message Chat & Gifts** — Persistent local threads with unread badges, 1-tap icebreakers, coin-per-message wallet deduction, virtual gift picker (Rose, Chai, Warm Heart, Jhumka, Bouquet, Royal Crown), and automatic low-balance prompts.
- **Voice & Video Calling UI** — Full-screen calling stage with runtime `RECORD_AUDIO` and `CAMERA` permission handling, live duration timer, real-time per-minute coin metering, mute/speaker/camera-flip/video-toggle controls, in-call gifting, and call history log.
- **Coin Wallet & Recharge Store** — Live balance card, daily check-in bonus (`+25 coins`), tiered recharge packs with bonus coins, demo checkout bottom sheet, and filterable transaction ledger.
- **Platform Earnings Dashboard** — Tracks gross simulated sales, coin usage breakdown across Video/Voice/Chat/Gifts, and live Host vs. Platform profit split controlled from Profile settings.
- **Profile & Media Picker** — Editable user profile using the zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), creator commission slider (`50%–85%`), blocked host management, and 1-tap demo reset.
- **Adaptive Edge-to-Edge UI** — Custom dark plum, coral, gold, violet, and mint Material 3 theme with bundled Google Fonts (`Outfit` and `Plus Jakarta Sans`), adaptive `NavigationBar` / `NavigationRail`, and custom adaptive launcher icon.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material Design 3, Navigation Compose
- **Architecture:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`)
- **Local Storage:** Room Database + KSP + Kotlin Coroutines/Flow
- **Image Loading:** Coil Compose
- **Typography:** Bundled local fonts (`Outfit`, `Plus Jakarta Sans`)
- **Min / Target SDK:** 24 / 37 (Java 11)

## Project Structure

```text
app/src/main/
├── java/com/example/
│   ├── MainActivity.kt              # Edge-to-edge shell, adaptive nav, overlays
│   ├── data/
│   │   ├── Entities.kt              # Room entities, coin packs, gifts, seed hosts
│   │   ├── Daos.kt                  # Reactive Flow DAOs
│   │   ├── AppDatabase.kt           # Room DB singleton + starter seed data
│   │   └── BaatCheetRepository.kt   # Atomic coin wallet, chat, gift & call logic
│   ├── viewmodel/
│   │   └── BaatCheetViewModel.kt    # UI state, call timer & coin metering
│   └── ui/
│       ├── components/Components.kt # Reusable avatar, coin pill, status, dialogs
│       ├── screens/
│       │   ├── DiscoverScreen.kt    # Lounge grid & host profile sheet
│       │   ├── ChatsScreen.kt       # Threads, chat detail & gift picker
│       │   ├── CallsScreen.kt       # Call history & active voice/video call UI
│       │   ├── WalletScreen.kt      # Coins, recharge packs, earnings & ledger
│       │   └── ProfileScreen.kt     # Profile editor, Photo Picker & safety
│       └── theme/                   # Material 3 colors, shapes & typography
└── res/
    ├── drawable/                    # App logo, hero banner & host portraits
    ├── font/                        # outfit.ttf, plus_jakarta_sans.ttf
    └── values/                      # strings.xml & themes.xml
```

## Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/BaatCheet.git
   cd BaatCheet
   ```
2. **Generate a local debug keystore** (first time only, since keystores are ignored by Git)
   ```bash
   keytool -genkeypair -v \
     -keystore debug.keystore \
     -storepass android -keypass android \
     -alias androiddebugkey \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -dname "CN=Android Debug,O=Android,C=US"
   ```
3. **Open in Android Studio** (Ladybug or newer) and let Gradle sync.
4. **Build & Run** on an emulator or device (`minSdk 24`):
   ```bash
   ./gradlew :app:assembleDebug
   ```

## Publish Commands (APK & Google Play AAB)

Run these commands directly from the project root:

```bash
# 1. Generate your upload keystore once (keep it secret & do NOT commit to Git)
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload

# 2. Set your signing passwords
export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
export STORE_PASSWORD="YOUR_STORE_PASSWORD"
export KEY_PASSWORD="YOUR_KEY_PASSWORD"

# 3. Build signed Release AAB for Google Play Console
./gradlew :app:bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab

# Optional: Build signed Release APK for direct install
./gradlew :app:assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

## Permissions

Only the minimum permissions needed for calling features are declared:

- `CAMERA` — requested at runtime when starting a video call.
- `RECORD_AUDIO` — requested at runtime for voice and video calls.
- `MODIFY_AUDIO_SETTINGS` — audio routing for speaker/earpiece controls.
- Profile photos use the zero-permission **Android Photo Picker** (no storage/media permissions requested).

## Production Roadmap

To turn this demo into a live commercial app:

1. **Backend & Auth** — Replace Room-only auth/data with your server or cloud database for real user accounts, chat delivery, and server-verified coin balances.
2. **Live Voice & Video** — Integrate WebRTC, Agora, LiveKit, or ZegoCloud using server-issued tokens.
3. **Payments** — Replace the demo recharge checkout with **Google Play Billing** (required for digital goods on Google Play) with server-side receipt verification.
4. **Moderation & Safety** — Add server-side reporting, human/automated moderation, age-gating, terms of service, and privacy policy before publishing.
5. **Release Signing** — Configure your own upload keystore via environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) instead of committing key files.

## License

Released under the [MIT License](LICENSE).
