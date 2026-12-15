# Zircon

<p align="center">
  <img src="docs/icon.png" alt="Zircon icon" width="128">
</p>

Zircon started as a fun personal project built around one simple idea:
**what if controlling the volume took just one trigger, with no app screen
at all?**

Trigger Zircon from the launcher or set it as the device assistant app. It
instantly adjusts the media and call volume, shows Android's own system
volume bar, and then removes itself from memory. No menus, no background
service, and nothing left running — just a small experiment in making a
phone feel a little more automatic.

## Behaviour

| Situation when Zircon is triggered | Media volume | Call volume | System bar shown |
| --- | ---: | ---: | --- |
| Audio is playing | 6% | 6% | Media |
| No audio is playing | 0% | 0% | Media |
| Live call or Phone app in front, call volume below 50% | Follows the audio rule above | 100% | Call |
| Live call or Phone app in front, call volume at 50% or above | Follows the audio rule above | 6% | Call |

Zircon changes only the **media** and **voice-call** streams. It does not
change ringtone, notification, alarm, or system volume.

The 6% level is rounded to the nearest Android volume step and is never
rounded down to zero.

## Why no interface?

Zircon is designed to be triggered and forgotten:

- No dedicated screen or menu
- No background service
- No notifications
- No account
- No network access
- No analytics or tracking
- After triggering, Zircon removes its task and ends its own process

Android's system volume bar provides the visual feedback.

## Assistant trigger

Zircon declares Android's `ASSIST` intent, so it can be selected as the
device assistant app on devices that allow changing the default assistant.
The exact setting location varies by manufacturer, but it is usually under
**Settings → Apps → Default apps → Digital assistant app**.

Zircon can also be opened normally from the launcher.

## Optional Usage Access

Detecting a live call works without any special grant.

Detecting that the **Phone app is in front while no call is active** requires
Android's Usage Access permission. To grant it:

1. Long-press the Zircon launcher icon.
2. Tap **Usage access**.
3. Find Zircon in Android's Usage Access settings and allow it.

Usage Access is optional. Without it, Zircon still works; it simply cannot
detect the Phone-app-in-front case and will show the media-volume bar unless
a live call is active.

Zircon checks foreground-app information only at the moment it is triggered.
It does not store, upload, or share that information.

## Privacy

Zircon collects no personal data. It has no internet permission, no
analytics, no advertising, and no background process. See
[PRIVACY.md](PRIVACY.md) for details.

## Requirements

- Android 7.0 (API 24) or newer

## Building

Open the project in Android Studio, or build from the command line:

```bash
./gradlew assembleRelease
```

For a signed release build, provide signing properties outside the
repository, for example in `~/.gradle/gradle.properties`:

```properties
zirconReleaseStoreFile=/absolute/path/to/zircon-release.keystore
zirconReleaseStorePassword=...
zirconReleaseKeyAlias=...
zirconReleaseKeyPassword=...
```

Never commit a keystore or signing passwords.

Run the unit tests with:

```bash
./gradlew test
```

## Licence

Zircon is free software licensed under the
[GNU General Public License version 3](LICENSE).

Developed by [EliteDarkRay](https://github.com/EliteDarkRay) and [hliorex](https://github.com/hliorex).

Copyright © 2026 EliteDarkRay and hliorex.
