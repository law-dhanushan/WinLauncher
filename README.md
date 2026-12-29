# MetroRust — Windows 10 Mobile Launcher for Android (Powered by Rust)

A sleek, ultra-fast, zero-bloat Windows 10 Mobile Android launcher whose core engine is written in **Rust** (`liblauncher_core.so`) and paired with a hardware-accelerated **Jetpack Compose** Metro UI.

## Key Features
- **Rust Auto-Categorization Engine**: Automatically sorts all installed apps into 12 clean categories (Communication, Social, Finance & Trading, Productivity, Media & Music, Photos & Camera, Games, Maps & Travel, Shopping & Food, News & Reading, Health & Fitness, Tools & System) using a 3-tier pipeline (package registry + keyword scoring + Android OS category metadata).
- **Authentic Windows 10 Mobile Start Screen**: Sharp Metro tiles (`Small 1x1`, `Medium 2x2`, `Wide 4x2`), Rust bin-packing layout with zero awkward gaps, built-in Live Clock tile, tactile spring press animations, adjustable tile transparency over your live/static wallpaper, and a 4-column / 6-column ("Show more tiles") toggle.
- **Instant Rust Fuzzy & Category Search**: Type partial names (e.g., `wapp` -> WhatsApp) or category keywords (e.g., `trading`, `bank`, `music`).
- **Dual App Drawer**: Switch between **Auto-Categories** (with quick jump pills) and the classic **Windows Phone A-Z List** with full-screen Alphabet Jump Grid.
- **100% Offline & Lightweight**: Zero ads, zero analytics, zero internet permission, 16 KB page-size aligned native Rust binary.

## How to Build & Download the APK on GitHub (No Android Studio Required)
1. Unzip `MetroRustLauncher.zip`.
2. Create a new GitHub repository and push the **contents** of the unzipped folder (make sure `.github/`, `rust/`, and `android/` are at the repository root).
3. Open the **Actions** tab on GitHub -> click **Build MetroRust Launcher APK** -> wait ~4–6 minutes.
4. Download **MetroRust-Launcher-APK** from the **Artifacts** section, extract `app-release.apk`, and install it on your Android phone.
5. Open **MetroRust** -> tap the gear icon -> **Set MetroRust as Default Home App**.
