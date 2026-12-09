JDPS Android App V2 – Native Java starter upgrade

Package/application ID retained: in.jdps.school
Version: 2.0 (versionCode 2)
Launcher branding: Junior DPS green/yellow/red/white icon
Staff image: bundled in app resources.

Implemented in this V2 source:
- Redesigned staff login and premium green/yellow dashboard.
- Home, Admission, Notice Maker, Staff, Parent Contacts, Admin screens.
- Admission records saved locally on the device.
- Notice image generation with dynamic height and measured text wrapping.
- Staff group photo displayed in Staff section.
- CSV parent-number import and Android share sheet.
- Admission record viewer and school profile.

Important limitations (not yet production-connected):
- Login password remains a client-side demo gate. It is not secure authentication; replace it before real deployment.
- Admissions and parent contacts remain local to the device. Google Sheets sync is NOT configured.
- Parent sharing opens Android's share sheet; it does not bulk-send WhatsApp messages automatically.
- Parent import supports CSV, not direct XLSX parsing.
- No cloud backup or multi-device synchronization.
- This source must be built and tested in GitHub Actions/Android Studio before installation.

Build:
- Open "New folder (8)" in Android Studio, or run the repository GitHub Actions workflow.
- Workflow at repository root builds "New folder (8)" and uploads JDPS-APK artifact.
- Output: app/build/outputs/apk/debug/app-debug.apk

Update compatibility:
- applicationId remains in.jdps.school and versionCode is incremented to 2.
- To update an installed APK without uninstalling, the APK must be signed with the SAME signing key as the currently installed APK. GitHub debug signing is usually consistent for the same workflow environment, but do not assume compatibility if signing keys differ.
