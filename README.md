<div align="center">

# DM Only

**Messages without the feed. YouTube without Shorts.**

Three tiny open-source Android apps that keep the useful part of Instagram, Facebook and YouTube, and remove the endless scrolling.

[![Latest release](https://img.shields.io/github/v/release/ahmedelkali421-cpu/dm-only?label=download&color=2ea44f)](../../releases/latest)
[![Build](https://github.com/ahmedelkali421-cpu/dm-only/actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 11+](https://img.shields.io/badge/Android-11%2B-3DDC84?logo=android&logoColor=white)
![Permissions: Internet only](https://img.shields.io/badge/permissions-internet%20only-success)

[Download](../../releases/latest) · [Is it safe?](#is-it-safe) · [How it works](#how-it-works) · [Build it yourself](#build-it-yourself)

</div>

---

## The apps

| App | What you get | What is gone |
|---|---|---|
| **Instagram DMs** | Your messages, photos and videos to friends | Feed, Reels, Stories, Explore, notifications |
| **Facebook Messages** | Messages and Marketplace | Feed, Reels, Watch, notifications |
| **YouTube No Shorts** | Search (8 results), watching, history, playlists, settings | Shorts, home feed, recommendations, autoplay, endless scrolling |

All three also:
- **Never send notifications.** The apps do not even ask for the permission.
- **Block ads and trackers** (Google Ads, DoubleClick, Analytics, Meta Audience Network and more).
- **Clean outgoing links** by removing `fbclid`, `utm_*`, `si` and similar tracking parameters.
- **Use your password manager.** Sign-in happens on the official site, so Android autofill (Google Password Manager, Bitwarden…) works as usual.

When a friend sends you a Reel, the app pauses it and shows a black screen with a button back to your messages.

## Download

Tap to download directly (always the latest version):

| | |
|---|---|
| 📩 **Instagram DMs** | [Instagram-DMs.apk](https://github.com/ahmedelkali421-cpu/dm-only/releases/latest/download/Instagram-DMs.apk) |
| 💬 **Facebook Messages** | [Facebook-Messages.apk](https://github.com/ahmedelkali421-cpu/dm-only/releases/latest/download/Facebook-Messages.apk) |
| ▶️ **YouTube No Shorts** | [YouTube-No-Shorts.apk](https://github.com/ahmedelkali421-cpu/dm-only/releases/latest/download/YouTube-No-Shorts.apk) |

1. Open the downloaded file on your phone and allow installing from this source.
2. Sign in once. Your session is kept.

All files, checksums and release notes are on the [Releases page](../../releases/latest).

**Coming from the official app and don't know your password?** In the official Instagram or Facebook app: **Accounts Center → Password and security → Change password → Forgot your password?** Then save the new password in your password manager.

**iPhone:** there is no iOS app, but [`ios/dm-only.user.js`](ios/dm-only.user.js) applies the same rules in Safari through the free [Userscripts](https://apps.apple.com/app/userscripts/id1463298887) app. See [iPhone setup](#iphone).

## Is it safe?

You should not have to trust a stranger with your accounts, so here is everything you need to check it yourself.

### What the apps can and cannot do

| | |
|---|---|
| ✅ **Only permission:** Internet | See [`AndroidManifest.xml`](android/app/src/main/AndroidManifest.xml). No camera, location, contacts, storage or notifications. |
| ✅ **No server of our own** | The apps only talk to `instagram.com`, `facebook.com`, `youtube.com` and Google sign-in. There is no analytics, no backend, no update check. |
| ✅ **Passwords never touch our code** | You type your password into the official website. The code only checks whether one cookie *exists* (`ds_user_id` or `c_user`) to know if you are signed in. It never sends it anywhere. See `isActive` in [`Site.java`](android/app/src/main/java/com/dmonly/app/Site.java). |
| ✅ **Small enough to read** | The whole app is about 630 lines of Java in 5 files. |

### Read the code in 10 minutes

Everything lives in [`android/app/src/main/java/com/dmonly/app`](android/app/src/main/java/com/dmonly/app):

| File | What it does |
|---|---|
| [`Site.java`](android/app/src/main/java/com/dmonly/app/Site.java) | The rules for each site: allowed pages, hidden elements, and the scripts that block Reels and lock scrolling |
| [`SiteView.java`](android/app/src/main/java/com/dmonly/app/SiteView.java) | The small browser: redirects blocked pages, applies the rules |
| [`Privacy.java`](android/app/src/main/java/com/dmonly/app/Privacy.java) | The list of blocked ad and tracker domains, and link cleaning |
| [`MainActivity.java`](android/app/src/main/java/com/dmonly/app/MainActivity.java) | The screen, Marketplace button, full-screen video, file picker |
| [`FileTypes.java`](android/app/src/main/java/com/dmonly/app/FileTypes.java) | Which file types you can send (photos, videos) |

Code comments are in Arabic, the language of the original author.

### Verify the files you downloaded

VirusTotal reports for the current release (1.8):

| File | SHA-256 | Scan |
|---|---|---|
| `Instagram-DMs.apk` | `f459f964fb3257e56001014bfab8f077bd5d3842045bc493fe8c02e55d92931a` | [VirusTotal](https://www.virustotal.com/gui/file/f459f964fb3257e56001014bfab8f077bd5d3842045bc493fe8c02e55d92931a) |
| `Facebook-Messages.apk` | `79e8542fe9aafc8be4d386c0e44b2523b87faff9890fc5645d829c5e76ec83fd` | [VirusTotal](https://www.virustotal.com/gui/file/79e8542fe9aafc8be4d386c0e44b2523b87faff9890fc5645d829c5e76ec83fd) |
| `YouTube-No-Shorts.apk` | `593ba6c14f56b530bb440f0f7b0f4e9c9467a0cbde9d36ea72f6d14c23258acb` | [VirusTotal](https://www.virustotal.com/gui/file/593ba6c14f56b530bb440f0f7b0f4e9c9467a0cbde9d36ea72f6d14c23258acb) |

Each release also lists these hashes in `SHA256SUMS.txt`. To check a downloaded file on Windows:

```
certutil -hashfile Instagram-DMs.apk SHA256
```

All releases are signed with the same certificate. Android refuses to update an app signed with a different one, so a tampered APK cannot replace yours.

```
Signer:  CN=DM Only Apps
SHA-256: 46:63:d5:80:8d:e8:21:fc:44:23:cc:0f:b2:23:a0:6f:08:20:b0:b7:1b:fc:1b:91:07:ee:94:5d:71:43:25:a2
```

Check it yourself with `apksigner verify --print-certs Instagram-DMs.apk` (from the Android SDK build tools).

## How it works

Each app is a minimal Android [WebView](https://developer.android.com/reference/android/webkit/WebView), a browser with no address bar that opens the official mobile site.

1. **Page rules.** Instagram and Facebook use an *allow list*: only messages, sign-in and account pages may open; anything else sends you back to your inbox. YouTube uses a *block list*: Shorts, subscriptions feed, trending and explore are blocked.
2. **Hidden elements.** CSS hides buttons and sections such as Reels tabs, Shorts shelves, recommendations and the "Open App" button.
3. **In-page guard.** A short script blocks taps on Reel links inside chats, locks swiping in any vertical video feed, covers a Reel that still opens, and watches the address in case the site changes pages without reloading.
4. **Network filter.** Requests to ad and tracker domains are answered with an empty response before they leave the phone.

Before you sign in, the apps change nothing, so the official sign-in page and autofill work exactly as on the website.

### Honest limits

- Instagram, Facebook and YouTube change their websites often. A hidden button may come back until the rules are updated. [Open an issue](../../issues) if you see one.
- While you are signed in, Meta and Google still see what you do *inside* their services. The apps stop third-party trackers, not the platforms themselves.
- Voice and video calls are not supported.
- The YouTube website has fewer settings than the official app. Watch history and privacy are managed at [myactivity.google.com](https://myactivity.google.com).
- On the phone, the apps are labelled in Arabic: رسائل انستا, رسائل فيسبوك, يوتيوب بلا شورتس.

## iPhone

1. Install **Userscripts** from the App Store.
2. **Settings → Safari → Extensions → Userscripts**: turn it on and allow `instagram.com`, `facebook.com` and `youtube.com`.
3. Open [`dm-only.user.js`](ios/dm-only.user.js) → **Raw** in Safari, tap the Userscripts icon, then **Install**.
4. For Facebook, tap **aA → Request Desktop Website** on `facebook.com` (the mobile site pushes the Messenger app).
5. Use Safari itself. Scripts do not run in sites added to the Home Screen.

For ad and tracker blocking in Safari, add a content blocker such as AdGuard.

## Desktop

[`extension/`](extension) is a Chrome / Edge extension with the same Instagram and Facebook rules. Open `chrome://extensions`, enable **Developer mode**, click **Load unpacked** and choose the folder.

## Build it yourself

Requirements: Android SDK (API 36) and JDK 17 or newer.

```bash
cd android
gradle assembleDebug     # always works, signed with your own debug key
gradle assembleRelease   # signed only if ~/dmonly-signing/keystore.properties exists
```

APKs end up in `android/app/build/outputs/apk/<app>/<buildType>/`.

Run the tests:

```bash
javac -encoding UTF-8 -d out android/app/src/main/java/com/dmonly/app/{Site,FileTypes}.java tests/com/dmonly/app/*.java
java -cp out com.dmonly.app.SiteTest && java -cp out com.dmonly.app.FileTypesTest
node tests/extension-test.js extension
node tests/ios-test.js ios/dm-only.user.js
```

Every push is built and tested by [GitHub Actions](../../actions).

## Project layout

```
android/     the three Android apps (shared code, one product flavor per app)
extension/   Chrome / Edge extension
ios/         Safari userscript for iPhone
tests/       rule tests for the apps, the extension and the userscript
```

## License

[MIT](LICENSE). Use it, change it, share it.

This project is not affiliated with, endorsed by, or connected to Meta or Google. Instagram, Facebook and YouTube are trademarks of their respective owners. The apps only display the official websites.
