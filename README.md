# JDPS Staff Portal V3

Native Android Java application for Junior Delhi Public School.

- Package ID retained: `in.jdps.school`
- Version: 3.0 (versionCode 3)
- Theme: premium green, yellow and white
- Includes the supplied JDPS launcher artwork and staff group photo.
- Build with GitHub Actions using `.github/workflows/android.yml`.

## Build

The GitHub Actions workflow builds `app/build/outputs/apk/debug/app-debug.apk` and uploads it as `JDPS-V3-APK`.

## Current scope and limitations

Admission records and imported parent numbers are stored locally on the device. Parent import currently accepts CSV exported from Excel. Google Sheets cloud synchronization, server-backed authentication, XLSX parsing and automated WhatsApp Business messaging are not configured in this build. The in-app staff password is a prototype gate, not production-grade authentication; replace it with server-side authentication before deployment to a wider staff group.
