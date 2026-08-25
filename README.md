# Network Player

A minimal ExoPlayer (Media3)-based video player for Android:

- Paste any network video URL (mp4, HLS `.m3u8`, DASH, etc.) or pick a local file
- Player screen is **forced into full-screen landscape** regardless of how the
  phone is physically held (via `android:screenOrientation="landscape"` on
  `PlayerActivity` in the manifest) — this is what makes it fill the screen
  edge-to-edge like the third-party app you showed me.
- Two on-screen **rotate buttons** (⟲ / ⟳) additionally spin just the video
  surface 90° at a time, independent of the forced landscape screen —
  useful for individual streams whose video track itself is sideways.

## How to build this into a working .apk

I can't compile Android apps in my current environment (no Android SDK), so
you'll need to build it yourself — it's quick:

1. **Install Android Studio** (free): https://developer.android.com/studio
2. **Open this project**: File → Open → select the `NetworkPlayer` folder
   (the one containing this README and `settings.gradle.kts`).
3. Let Gradle sync — first time, it needs internet access to download
   AndroidX/Media3 dependencies from Google's Maven repo.
4. Plug in your phone (with USB debugging enabled) or use an emulator, then
   click the green ▶ Run button — **or**, to get a standalone `.apk` file:
   **Build → Build Bundle(s)/APK(s) → Build APK(s)**.
5. The APK will appear under `app/build/outputs/apk/debug/app-debug.apk`.
   Copy that to your phone and install it (you'll need "install from
   unknown sources" allowed, same as with any sideloaded APK).

## Notes

- This only plays videos you provide a URL or file for — it does not
  include any content, scraping, or streaming-source logic. What you play
  with it is your responsibility.
- `usesCleartextTraffic="true"` is set so plain `http://` (not just
  `https://`) URLs will work too, since some network streams aren't served
  over TLS.
- If a specific stream needs authentication headers or a custom User-Agent,
  that would need a small addition to `PlayerActivity.initPlayer()` (happy
  to add that if you hit a stream that needs it).
