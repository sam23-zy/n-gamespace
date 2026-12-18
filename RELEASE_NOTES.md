# NOX - Game Space — Release Notes

## Version 1.0.3 (versionCode 7)

### Google Play "What's new" (English, en-US — under 500 characters)
Also saved at `fastlane/metadata/android/en-US/changelogs/7.txt`:

```
• New Game Space: a full-screen console to launch and monitor your games — live FPS, temperature, battery and a score.
• Added an animated NOX intro.
• One-tap presets per game and shareable profile codes.
• In-game floating monitor and a session report.
• LibADB can stay connected after Wireless debugging is off; pick exactly which core to use.
• Watch a short ad for extra stamina.
• Refreshed design, smaller app size, bug fixes and stability improvements.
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
