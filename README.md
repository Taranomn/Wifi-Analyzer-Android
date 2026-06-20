# Smart AV Android

Native Android port of the Smart AV Wi-Fi Survey / field operations app.

## Open in Android Studio

1. Open Android Studio.
2. Choose **Open**.
3. Select this folder:

   `/Users/taranomnoori/Documents/Wifi Analizer/android`

4. Let Gradle sync.
5. Run the `app` configuration on an Android phone or emulator.

## Current Port Scope

- Smart AV dark brand, orange/cyan accents, and bundled logo.
- Demo role sign-in for Reza, Hamed, Hosein, Sasan, Pouya, Saman, and Behnam.
- Projects dashboard with progress metrics.
- Project detail tabs for areas, tasks, equipment, files, final checks, and passwords.
- Area task workflow with status changes.
- Weekly shifts view.
- Utilities screen with ESP32 Wi-Fi analyzer integration.
- ESP32 API support for `/api/status`, `/api/scan`, `/api/connect`, and `/api/reset-wifi`.

## iOS Feature Notes

The original iOS app uses Apple-only APIs like RoomPlan and ARKit. Those screens are represented as Android-ready placeholders in this first native port. The Android equivalent should be implemented with ARCore once the minimum device list is confirmed.
