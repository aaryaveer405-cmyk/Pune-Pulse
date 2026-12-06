<div align="center">

<img src="app/src/main/res/drawable/pune_pulse_crest_ultra_1796540255093.jpg" alt="Pune Pulse Logo" width="120" style="border-radius: 24px;" />

# 🚩 Pune Pulse

**Fast, bilingual Gen Z local news, live weather, AQI, civic alerts, videos & political cartoons for Pune — in English 🇬🇧 & मराठी 🚩**

<!-- DOWNLOAD_BADGES_START -->
[![Download APK](https://img.shields.io/badge/Download_APK-v2.6.0_(PunePulse-v2.6.0.apk)-FF7A00?style=for-the-badge&logo=android&logoColor=white)](https://github.com/aaryaveer405-cmyk/Pune-news-/releases/download/v2.6.0-b7/PunePulse-v2.6.0.apk)
[![Latest Release](https://img.shields.io/badge/GitHub-Releases-111111?style=for-the-badge&logo=github)](https://github.com/aaryaveer405-cmyk/Pune-news-/releases/latest)
[![Build Workflow](https://img.shields.io/badge/Actions-Build_APK-22C55E?style=for-the-badge&logo=githubactions&logoColor=white)](https://github.com/aaryaveer405-cmyk/Pune-news-/actions)
<!-- DOWNLOAD_BADGES_END -->

</div>

---

## 📲 Download & Install on Android (v2.6.0)

### Option 1: Direct APK Download (Releases)
<!-- DIRECT_LINK_START -->
1. Tap the **[Download PunePulse-v2.6.0.apk (v2.6.0)](https://github.com/aaryaveer405-cmyk/Pune-news-/releases/download/v2.6.0-b7/PunePulse-v2.6.0.apk)** button above (or open **[Releases](https://github.com/aaryaveer405-cmyk/Pune-news-/releases/latest)** on the right sidebar).
<!-- DIRECT_LINK_END -->
2. Download **`PunePulse-v2.6.0.apk`** to your Android phone.
3. Open the downloaded `.apk` file, allow **"Install from this source"** if prompted, and tap **Install**.

### Option 2: Download from GitHub Actions
<!-- ACTIONS_LINK_START -->
1. Open the **[Actions](https://github.com/aaryaveer405-cmyk/Pune-news-/actions)** tab at the top of the repo.
<!-- ACTIONS_LINK_END -->
2. Click the latest **Build & Release Pune Pulse APK** run (or click **Run workflow** to trigger a build).
3. Scroll down to **Artifacts** and download **`PunePulse-v2.6.0-APK`**.

---

## ✨ What's Inside Pune Pulse v2.6.0

- **🔥 Real-Time Pune News Feed** — Merges English & Marathi updates from 20+ websites including Google News RSS (EN/मराठी), Bing News, NDTV Cities, News18 लोकमत, ABP माझा, TV9 मराठी, Zee 24 तास, Mid-Day Pune, Free Press Journal, Deccan Herald, Punekar News, Pune Mirror, Hindustan Times, Indian Express, Times of India, Lokmat, Maharashtra Times, Loksatta, Sakal, and Saam TV.
- **🏙️ Hyperlocal Area Coverage** — Dedicated feeds & tags across 39 areas in **Pune City**, **PCMC**, and **Rural Pune**, plus 12 instant category filters (`All`, `Pune City`, `PCMC`, `Rural`, `Traffic`, `Crime`, `Politics`, `Education`, `Jobs`, `Sports`, `Events`, `Water Cut`).
- **🚨 Breaking Ticker & Top 5** — Swipeable 3D Top 5 hero stories with animated capsule dots and a live breaking ticker for news from the last hour.
- **🌦️ Live Weather & AQI** — Real-time temperature, hourly & daily forecast, weather condition badges, and air quality tips powered by Open-Meteo.
- **🎥 Pune Videos & 🎭 Satire Cartoons** — News video stream from Marathi & English broadcasters plus political & civic cartoons from 11+ cartoonists & satire RSS feeds (Satish Acharya, The Hindu Cartoons, Indian Express Cartoons, Manjul, Amul, Marmik, MNS, Marathi satire) auto-updated every 15 minutes.
- **🚦 Civic Extras** — Quick updates for Pune traffic, water cuts, and power alerts.
- **🎨 5 Custom Moods** — **Midnight 🖤** (Pure AMOLED `#000000` default), **Clean ☁️**, **Saffron 🚩**, **Monsoon 🌧️**, and **Sunset 🌆**.
- **🇬🇧 / मराठी Bilingual UI** — Switch interface language & news language filter anytime; first-launch onboarding saves everything 100% locally on your device.
- **⚡ Smooth & Low-End Friendly** — Zero-shadow flat AMOLED cards, 60fps spring & shimmer animations, smooth neon crest splash screen, authentic-only article images (no stock/fake placeholders), and Data Saver mode.

---

## 🔒 Privacy First

- All preferences (name, age, language, mood, bookmarks) stay **100% local on your device** via Jetpack DataStore.
- No account login required, no analytics trackers, and no personal data uploaded anywhere.

---

## 🛠️ Build Locally (Android Studio / Gradle)

Requirements: **JDK 21** and **Android SDK (compileSdk 36, minSdk 24)**.

```bash
# Clone the repo
git clone <your-repo-url>
cd Pune-Pulse

# Restore debug keystore (or let Gradle/keytool create one)
base64 -d debug.keystore.base64 > debug.keystore

# Build the installable APK
./gradlew assembleDebug
```

The generated APK will be at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 🧱 Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Poppins / Noto Sans Devanagari / JetBrains Mono
- **Networking & Images:** OkHttp + Coil
- **Local Storage:** Jetpack DataStore Preferences
- **Location & Weather:** Google Play Services Location + Open-Meteo API
- **CI/CD:** GitHub Actions (`.github/workflows/build_apk.yml`)

---

## 👨‍💻 Developer

Built with 🧡 in Pune by **Aaryaveer** ([@aaryaveer_gargote](https://instagram.com/aaryaveer_gargote))
