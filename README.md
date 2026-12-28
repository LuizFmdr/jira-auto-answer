# Jira Auto Answer

An Android app that answers on-call phone calls from Jira Service Management and presses keys on the phone menu for you.

Auto-answer is off by default. Once you turn it on, the app answers calls from listed numbers between 22:00 and 07:00. It waits 15 seconds, presses **3** to acknowledge the alert, then waits 5 seconds and presses **0** to end the call. You can change the hours, numbers, keys, and delays.

> **Warning:** an acknowledged alert usually stops escalating. While the app is on, a real incident can be acknowledged without waking you or anyone else.

## Screenshots

<p>
  <img src="docs/screenshots/schedule.png" width="32%" alt="Overnight schedule, key sequence, and Jira numbers in light mode">
  <img src="docs/screenshots/setup.png" width="32%" alt="Call access and background setup in dark mode">
  <img src="docs/screenshots/history.png" width="32%" alt="Answered calls with the most recent number and time first">
</p>

These screenshots show the app on an Android 14 emulator with simulated calls.

## Requirements

- Android 12 or newer
- A computer with `adb`, used once to install the app and give it permission to control calls

Your normal phone app stays the default.

## Install

> **Switching from the v1.3 release or earlier?** Turn off auto-answer in the old app first. Android installs `com.redeyesforge.jiraanswer` as a separate app. Your settings and call history stay in the old app. Grant call access again and check your settings before you enable the new app.

For a published APK, open **Releases** on the repository home page. To try the version shown above, [build the APK locally](CONTRIBUTING.md#set-up).

Connect your phone with USB debugging on. Replace `app-debug.apk` with the path to your APK.

If your phone has a work profile or Samsung Secure Folder, add `--user 0` after `install` and after `appops set`.

```sh
adb install app-debug.apk
```

Open the app. On your computer, run the call access command shown on the phone. The current build uses the command below. The v1.3 release and earlier versions use a different package name.

```sh
adb shell appops set com.redeyesforge.jiraanswer MANAGE_ONGOING_CALLS allow
```

Reopen the app to check that the call access prompt is gone. The permission survives restarts and updates to the same package. Uninstalling the app removes it.

## Set up

1. Open the app and tap **Allow background use**. Without it, some phones, including Samsung ones, pause the app during a call and keys are pressed late or not at all.
2. Choose your start and end times. Set them to the same time for all-day coverage.
3. Check the numbers and key sequence, then turn on **Auto-answer**.
4. Trigger a test alert during those hours.
5. Check in Jira that the alert is acknowledged. If it is still open, increase the wait before the first key.
6. Tap the history icon at the top right to see **Answered calls**.

The number list starts with the numbers from [Atlassian's contact card](https://support.atlassian.com/jira-service-management-cloud/docs/set-up-sms-and-voice-notifications/). Add yours if Jira calls you from another one. The same page explains what each key does.

## Limits

- The app doesn't answer when you are already on another call.
- After the phone restarts, unlock it once before relying on the app.
- The app can't record or transcribe calls. Android doesn't let normal apps hear call audio.

## Privacy

The app has no internet permission. Its settings and the list of answered calls are stored on the phone, and Android may include them in your device backup.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) to build the app, simulate calls and send a pull request.

## License

[MIT](LICENSE)

This project is not affiliated with or endorsed by Atlassian. Jira is a trademark of Atlassian.
