# Contributing

Bug reports, ideas and pull requests are welcome. For a large change, open an issue first so we can agree on the approach.

## Set up

You need JDK 17 or newer and the Android SDK. Open the folder in Android Studio, or build from a terminal:

```sh
./gradlew assembleDebug
```

## Try a change

The emulator can simulate calls, so you don't need a real alert:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell appops set com.redeyesforge.jiraanswer MANAGE_ONGOING_CALLS allow
adb emu gsm call 12545408400
adb logcat -s JiraAnswer
```

Turn the switch on in the app first, and choose hours that include the emulator's current time. The log shows when the app answers and each key it presses. End the call with `adb emu gsm cancel 12545408400`.

## Send a pull request

1. Fork the repository and create a branch.
2. Run the same checks as CI:

   ```sh
   ./gradlew testDebugUnitTest lintDebug assembleDebug
   ```

3. Open a pull request against `main`. Say what changed and how you tested it. Add a screenshot if the screen changed.

`main` is protected: changes land through a pull request, after the `check` job passes.

## What fits this project

- **A failure must leave the phone ringing.** When the app is unsure about a call, it doesn't answer.
- **No internet permission.** Open an issue before proposing a feature that needs it.
- **Few dependencies.** The app uses only the Android framework.

## Release (maintainer)

Raise `versionCode` and `versionName` in `app/build.gradle.kts` and merge that change. Then build from `main`, sign with the release key, which is not in this repository, and publish:

```sh
./gradlew assembleRelease
apksigner sign --ks release.jks --out jira-auto-answer-X.Y.apk app/build/outputs/apk/release/app-release-unsigned.apk
gh release create vX.Y jira-auto-answer-X.Y.apk --generate-notes
```

Always use the same key. Android refuses to update an app that was signed with a different one.
