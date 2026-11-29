# Reel Block privacy policy

Last changed: 29 November 2026. It applies to the Android app **Reel Block** (package `dev.local.reelblock`).

## The short version

Reel Block collects nothing, sends nothing and has no account. It cannot send anything: the app asks for
**no Android permission at all**, the internet permission included. You can check this yourself:

```sh
aapt2 dump badging ReelBlock.apk
```

The output lists no `uses-permission` line. The source of the whole app is public.

## What the app keeps, and where

Everything below stays in two private files on your phone. No other app can read them. They are left out of
Android backup and of phone-to-phone transfer (`res/xml/data_rules.xml`), so they never leave the device.

| What | Why | How long |
|---|---|---|
| How many Reels were closed, in total | The counter and the milestones on the home screen | Until you clear the app data or uninstall |
| How many Reels were closed on each day | The bar chart of the last 7 days | 30 days, then deleted automatically |
| The day the current run of blocking began | The streak on the home screen | Until you pause or turn blocking off |
| How many milestones were already celebrated | So one milestone is celebrated once | Until you clear the app data |
| Your pause setting, and when a timed pause ends | So a pause survives a restart | Until the pause ends |
| That you agreed to the "What Reel Block can see" page | So the page is not shown again | Until you clear the app data |

Reel Block stores **no** time of day for a close, no history older than 30 days, no device id, no
advertising id and no logs.

## What the accessibility service can see

Reel Block is an Android accessibility service. Android only sends it events from **Instagram**
(`res/xml/accessibility.xml`, `android:packageNames="com.instagram.android"`), and the code checks the
package again before it looks at any window. For each event it asks one question: is the full-screen Reels
viewer on screen? If yes, it presses Back.

It never reads text, messages, posts, photos, passwords or any other content, and it never looks at another
app. The part that acts on Instagram is 58 lines of Java; read it in
[`ReelBlockService.java`](../src/dev/local/reelblock/ReelBlockService.java).

The app also reads Instagram's version number and asks Android whether Instagram still contains the view
name the service looks for. This uses package visibility (`<queries>` in `AndroidManifest.xml`), not a
permission, and gives no access to Instagram's data.

## What the app shares

Nothing is shared automatically. The **Share** button opens Android's own share sheet with a short text that
you can read and change before you send it. You choose the app and the person.

## Children

Reel Block collects no personal data from anyone, children included.

## Deleting your data

Uninstall the app, or go to **Settings → Apps → Reel Block → Storage → Clear data**. Both remove everything
in the table above. Nothing is kept anywhere else, because nothing is sent anywhere.

## Changes

Any change to this page is a commit in the public repository, so the whole history can be read.

## Contact

Open an issue at https://github.com/SuzalShrestha/reelblock/issues.
