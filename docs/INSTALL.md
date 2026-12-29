# Installing iDriveOS

iDriveOS is a home-screen launcher for car and motorcycle head units, tablets
and phones. The same APK works on all of them, in landscape or portrait.

## Get the APK

Download the GitHub-flavor APK from this repository's **Releases** (or build
it yourself — see [BUILDING.md](../BUILDING.md)). You need Android 6.0 or
newer.

## Install

1. On the device, open the downloaded `.apk` file.
2. Android will ask to allow installs from this source (browser or file
   manager). Allow it, then tap **Install**.
3. Open iDriveOS once from your app list. It may ask for a few permissions —
   each one is explained below; you can also grant them later in
   **Settings → System & Device → Modules → Permissions**.

## Make it your home screen

When you first open it, iDriveOS can ask whether to become the home app.
If it doesn't ask (or you tapped past it):

1. Open iDriveOS → **Settings** (gear).
2. **Display & Appearance** → at the bottom, under the home-screen card, use
   the option to set iDriveOS as your home app and follow Android's prompt.
3. Press the device's Home button and pick **iDriveOS** (choose "Always" if
   offered).

If your head unit always boots into its factory launcher, the same card has
an **open on boot** option (it may need the "Display over other apps"
permission on newer Android versions).

## Permissions, in plain words

- **Location** — for the clock's weather, the GPS/commute widgets, trip
  tracking, and offline-map positioning. Precise location also unlocks the
  GPS antenna where present; coarse is enough for weather.
- **Notifications** — for music/radio controls and trip summaries.
- **Bluetooth** — for car audio (OBD scanners, steering-wheel buttons,
  phone calls over the head unit). iDriveOS never asks for contacts or
  messages.
- **Display over other apps** — only if you enable "open on boot" or
  floating widgets; the app asks separately when you turn those on.
- **Exact alarms / battery optimization exemptions** — some head units kill
  background listeners (steering-wheel buttons, trip recording); the app
  suggests an exemption only when you enable those features.

Nothing leaves the device except what a feature explicitly sends: weather
lookups, map downloads, radio/browser streams, optional anonymous statistics
(Settings → About), and optional problem reports you choose to send.

## Updates

The GitHub build checks this repository's releases and offers the update
in-app. There are no iDriveOS releases yet at the time of writing, so the
updater simply finds nothing.

## Uninstall

Settings → Apps → iDriveOS → Uninstall (any Android version), or long-press
its icon in the app drawer. Uninstalling removes its data; a backup made
earlier (**Settings → Backup & restore**) can be imported on a fresh install.
If iDriveOS was your home app, Android falls back to the previous launcher
automatically.

## If something looks wrong

- **Black screen after install** — your screen size/orientation is unusual;
  report it (Settings → About → Report) with a photo of the screen.
- **A widget shows a placeholder** — it usually needs a permission or a
  one-time pick (tap it; the tile tells you what's missing).
- **The factory launcher keeps coming back at boot** — enable "open on boot"
  (Display & Appearance, bottom card) and allow "Display over other apps".
