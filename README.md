# Jira Auto Answer

An Android app that answers on-call phone calls from Jira Service Management and presses keys on the phone menu for you.

By default it answers calls from Jira's numbers between 22:00 and 07:00, presses 3 to acknowledge the alert, then presses 0 to end the call. You can change the hours, the numbers, the keys and the wait before each key. A page in the app lists the calls it answered.

> **Warning:** an acknowledged alert usually stops escalating. While the app is on, a real incident can be acknowledged without waking you or anyone else.

## Requirements

- Android 12 or newer
- A computer with `adb`, used once to install the app and give it permission to control calls

Your normal phone app stays the default.

## Install

Download the APK from the [latest release](https://github.com/LuizFmdr/jira-auto-answer/releases/latest). Connect the phone with USB debugging on, then install the app and give it permission:

```sh
adb install jira-auto-answer-1.3.apk
adb shell appops set com.luizfmdr.jiraanswer MANAGE_ONGOING_CALLS allow
```

Android has no settings screen for this permission, so the second command is the only way to grant it. App updates and restarts keep it. Uninstalling the app removes it.

If your phone has a work profile or Samsung Secure Folder, add `--user 0` after `install` and after `appops set`.

## Set up

1. Open the app and tap **Allow background use**. Without it, some phones, including Samsung ones, pause the app during a call and keys are pressed late or not at all.
2. Choose your hours and turn the switch on.
3. Trigger a test alert during those hours.
4. Check in Jira that the alert is acknowledged. If it is still open, increase the wait before the first key.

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
