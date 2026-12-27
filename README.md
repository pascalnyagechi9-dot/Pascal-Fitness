# Pascal Fitness Android package

This is an Android Studio project for an installable Android application named **Pascal Fitness**. It creates a native Android package (application ID `com.pascalfitness.app`) with its own launcher icon and app entry, and displays the existing Pascal Fitness production application inside Android WebView.

## Important architecture note

The original Pascal Fitness interface and services are the existing AppDeploy React application. This first Android package embeds that live app in a native Android shell; it is **not an offline conversion or a React Native rewrite**. An internet connection is required, and the hosted app/backend must remain available. Login flows that leave the AppDeploy domain open in the external browser.

## Build APK

The included GitHub Actions workflow builds `app-debug.apk` automatically on a push to `main`/`master`, or when manually started with **Actions → Build Pascal Fitness APK → Run workflow**. Download the `Pascal-Fitness-Android-APK` artifact from the successful run, extract it, and install `app-debug.apk` on the Android phone. The debug APK is signed with Android's standard debug key and is suitable for personal testing, not Play Store release.

## Build locally

Requires JDK 17, Android SDK Platform 35, and Gradle 8.9:

```bash
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.
