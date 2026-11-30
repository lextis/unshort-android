# UnShort 🚫📱

**UnShort** is a lightweight, open-source, no-root YouTube Shorts blocker built specifically for modern Android (tested & targeted for **Android 17 / API 37**).

Reclaim your attention span without uninstalling YouTube or using modified third-party clients. UnShort runs silently via Android's Accessibility Service, detects when the YouTube Shorts player becomes visible, and automatically navigates you out of it.

## ✨ Features

*   **Zero Root Required:** Works seamlessly on stock Android devices using native Accessibility APIs.
*   **Battery Friendly:** Filters events strictly for `com.google.android.youtube` with an event timeout—no background polling loops.
*   **Smart Detection:** Checks view visibility (`isVisibleToUser`) and applies a cooldown timer to prevent false triggers or accidental app exits.
*   **Privacy First:** 100% offline. Requires **no Internet permission**, collects zero telemetry, and reads no personal data.
*   **Block Counter & Quick Toggle:** Track how many Shorts sessions were intercepted and pause blocking whenever you want.

## 🛠️ How It Works

UnShort monitors window content changes exclusively inside the official YouTube app. When any known Shorts player container ID (such as `reel_recycler` or `reel_watch_fragment_root`) becomes actively visible on screen, UnShort immediately dispatches `GLOBAL_ACTION_BACK`, returning you to your previous feed.

## 📦 Installation & Setup (Android 17)

1. Download the latest APK from the [Releases](../../releases) page (or build it yourself in Android Studio).
2. Install the APK on your device.
3. **Allow Restricted Settings (Required for Sideloaded APKs on Android 13–17):**
   * Open **Settings → Apps → UnShort**.
   * Tap the **three-dot menu (⋮)** in the top-right corner and select **Allow restricted settings**.
4. Open **UnShort**, tap **Grant Accessibility Permission**, find **UnShort** under *Downloaded Apps*, and enable the service.
5. *(Recommended)* Set UnShort's battery usage to **Unrestricted** in system settings so the OS does not kill the service in the background.

## 🏗️ Building from Source

1. Clone the repository:
   ```bash
   git clone [https://github.com/YOUR_USERNAME/unshort-android.git](https://github.com/YOUR_USERNAME/unshort-android.git)
