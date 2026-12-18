# NOX - Game Space — Release Notes

## Version 1.0.3 (versionCode 7)

### Google Play "What's new" (English, en-US — under 500 characters)
Also saved at `fastlane/metadata/android/en-US/changelogs/7.txt`:

```
NOX has been completely redesigned.

• All-new Game Space: a full-screen console to add and launch your games with one tap.
• Live FPS, temperature, battery and performance score while you play.
• Movable in-game floating monitor (HUD).
• One-tap boost presets per game and shareable profile codes.
• A post-game report with FPS, stability and temperature.
• New animated intro and a cleaner, faster interface.
• More boost options, smaller size, bug fixes and stability improvements.
```

---

### Reminder before uploading to Play Store
- `versionCode` is now **7** and `versionName` **1.0.3** (Play requires a higher
  versionCode than the last upload).
- The APK/AAB from CI is signed with your NOX key
  (SHA-256 `4B:D0:39:0C:…:3D:84`).
- If you use **Play App Signing**, Google re-signs the app with its own key, so
  the protected intro animation will not play on the Play build. If you reach
  that point, send the "App signing key" SHA-256 from the Play Console and it
  can be added to the allowed list.
