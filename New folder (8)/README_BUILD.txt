JDPS Android App project (native Android starter)

This is a native Android Studio project, separate from the JDPS website.
Included starter features:
- App password gate: ALOK29 (client-side gate; not strong security)
- JDPS school information screen
- Admission form stored locally on this phone
- Hindi notice image generator and Android share sheet
- Parent number CSV import (export Excel sheet as CSV first)

Important current limitations:
- Registration and contact records are stored only on the device; they are NOT synced to Google Sheets.
- Notice sharing opens Android's share sheet; it does NOT automatically message all parents.
- CSV import extracts mobile-number-like values; it is not a full XLSX parser.
- The school app content can be updated by releasing a new APK.
- No school building/director photos were embedded because the original image assets were not available in this build workspace.

Build APK:
1. Open this folder in Android Studio (recent version).
2. Let Gradle sync/download Android Gradle Plugin and SDK 35.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK output: app/build/outputs/apk/debug/app-debug.apk

This project uses AndroidX FileProvider; add dependency androidx.core:core:1.13.1 in app/build.gradle if Android Studio reports missing androidx.core.
