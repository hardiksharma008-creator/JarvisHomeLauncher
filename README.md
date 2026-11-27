# JARVIS Home Launcher (Android 10, ARMv7)

This project builds a real Android launcher APK. After installing, press Home and select **JARVIS Home** / **Always** to use it as your home screen.

Features:
- Futuristic blue/cyan HUD home screen
- Live clock/date
- App drawer listing launchable apps
- Tap an app to open it
- Search field filters installed apps
- Android 10 minimum, armeabi-v7a only

Build using GitHub Actions:
1. Create a GitHub repository and upload all project files, including `.github`.
2. Open Actions → **Build JARVIS Home Launcher** → Run workflow.
3. Download `Jarvis-Home-APK` artifact after success; extract and install `app-debug.apk`.
4. Press Home and choose JARVIS Home as default.

Note: Android lets a launcher replace the home screen/app drawer. It cannot replace all system UI or lock-screen elements. This launcher is a home-screen app; local Qwen chat can be integrated into its next iteration.
