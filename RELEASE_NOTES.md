# NOX - Game Space — Release Notes

## Version 1.0.3 (versionCode 7)

### Short note for Google Play "What's new" (English, under 500 characters)
See `fastlane/metadata/android/en-US/changelogs/7.txt`:

```
What's new in 1.0.3

• New animated NOX intro when you open Game Space, now with sound.
• LibADB can keep working after you turn Wireless debugging off — until you restart your phone.
• Pick your core (Shizuku, Root or LibADB): your choice is now used exactly, with no silent fallback.
• Watch an ad for +60 stamina (one full run).
• Live, clearer performance score and feature tags.
• A confirm dialog before the app closes.
• Smaller download size, plus fixes and polish.
```

### Full change list

**New**
- **Animated NOX intro** when you open Game Space from Home, with sound and a
  smooth exit effect. Tap to skip. You can turn the intro or its sound off in
  Game Space settings. The intro is silent on silent/vibrate or while music plays.
- **LibADB daemon**: after you connect LibADB once through Wireless debugging,
  a small background service keeps it working even after you turn Wireless
  debugging off — until you restart the phone. It reconnects automatically and
  is protected so other apps cannot use it. Can be turned off in the LibADB dialog.
- **Exit confirmation** before the app closes, so you do not leave by accident.

**Changed**
- **Core choice is now exact.** "Auto" still uses any granted core
  (Root › Shizuku › LibADB). If you pick a specific core, only that one is used —
  if it is not granted, Game Space stays locked (no silent fallback). Your choice.
- **Watch-ad reward is now +60** (one full run) instead of +40.
- Performance **score** is live and clearer; features carry **tags** (device,
  heat, experimental, root, API level) you can show or hide.

**Improved**
- **Smaller app**: the display font is subset to the characters the app uses
  (about 260 KB smaller) with no change to how text looks.
- Fixes and polish throughout.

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
