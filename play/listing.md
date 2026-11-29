# Google Play listing

Everything the Play Console asks for, written out. Nothing here is uploaded automatically: a human
copies it in. The graphics are built by [`tools/play-assets.sh`](../tools/play-assets.sh) from the SVGs
next to this file, which hold the same outlines as the app's own vector drawables.

## Read this first: Play may refuse this app

Reel Block is an `AccessibilityService` that is **not** an accessibility tool
(`res/xml/accessibility.xml` sets `android:isAccessibilityTool="false"`, on purpose, so Android shows its
own privacy notice). Google Play's **Accessibility API** policy allows the API only for apps that help
users with disabilities, unless the use is declared and approved. Other uses, screen-time blockers
included, have been both approved and refused. So:

- The app is **ready** to be submitted: target API level, icon, graphics, privacy policy, data-safety
  answers and the disclosure flow are all done, and the list below is everything the form asks for.
- Whether Google **accepts** it is their decision, not a build step. Expect to fill the Permissions
  declaration form and to answer follow-up questions, and expect a possible refusal.
- If it is refused, the GitHub release keeps working. Nothing in the app depends on the Store.

Two more things a human must do before the first upload:

1. **Build an Android App Bundle (`.aab`).** `build.sh` makes an APK; the Play Store needs an AAB. This
   needs `bundletool` and an `aapt2 link --proto-format` pass, which this repository does not have yet.
2. **Register as a verified developer** (Google requires it from 2027 for installs on certified devices).

## Store listing

**App name** (30 characters max)

```
Reel Block: Quit Reels
```

**Short description** (80 characters max)

```
Closes Instagram Reels the moment they open. Keeps the rest of Instagram.
```

**Full description** (4000 characters max)

```
You open Instagram to answer one message. Forty minutes later you are still swiping Reels.
That is not a lack of willpower. The feed is built to never end.

Most blockers lock the whole app. Then you lose your messages and your friends' Stories, so you
turn the blocker off after two days. Reel Block removes only the endless Reels feed. Everything
else stays exactly as it was.

WHAT IT DOES
• Closes the full-screen Reels viewer as soon as it opens, by pressing Back for you
• Leaves your feed, Stories, messages, profiles and posting untouched
• Touches no app other than Instagram

WHAT YOU SEE WHEN YOU OPEN IT
• How many days you have kept blocking on, without a pause
• Reels closed today, this week, and the time they would have taken
• A bar for each of the last seven days
• Six milestones to pass, from your first Reel closed to a thousand

PRIVATE BY DESIGN
• No account. No ads. No tracking. No sign-in.
• No Android permission at all, the internet permission included, so nothing can leave your phone
• Every count stays on this phone and is left out of backups and of phone-to-phone transfer
• No logs
• Open source under the MIT license. The part that acts on Instagram is 58 lines of Java.

HOW IT WORKS
Reel Block is an accessibility service. Android only sends it events from Instagram. For each event
it asks one question: is the full-screen Reels viewer on screen? If it is, it presses Back. It never
reads your messages, posts, photos or passwords, and it never looks at another app. Before Android
settings ever open, the app shows a page that lists exactly what it can do, what it keeps and what it
never does, and nothing happens until you agree to it.

PAUSE WHEN YOU WANT TO
Turn blocking off from the app or from a Quick Settings tile. Both ask how long: 15 minutes, 1 hour,
or until you turn it back on. A timed pause ends by itself, so a pause you forget cannot quietly turn
the blocker off for good.

IT TELLS YOU WHEN SOMETHING BREAKS
A self-check says when Android has stopped the service, and when an Instagram update has moved the
Reels screen the app looks for. You find out before the Reels come back.

Reel Block is not affiliated with Instagram or Meta. Instagram is a trademark of Meta Platforms, Inc.
```

**Category:** Tools · **Tags:** digital wellbeing, focus, productivity
**Contains ads:** No · **In-app purchases:** No
**Privacy policy URL:** the raw URL of [`docs/privacy-policy.md`](../docs/privacy-policy.md), served as a page.

## Graphics

| Asset | File | Size |
|---|---|---|
| App icon | [`icon-512.png`](icon-512.png) | 512 x 512 |
| Feature graphic | [`feature-graphic-1024x500.png`](feature-graphic-1024x500.png) | 1024 x 500 |
| Phone screenshots | `docs/screens/after-home-on-light.png`, `after-home-paused-light.png`, `after-welcome-1-light.png`, `after-welcome-2-light.png`, `after-home-on-dark.png` | at least 2, at most 8 |

Both PNGs carry an alpha channel because macOS writes them that way. Neither has a transparent pixel. If
the Console refuses one, flatten it: `sips -s format jpeg <file> --out <file>.jpg`.

## Data safety form

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data encrypted in transit? | Not applicable: no data is sent |
| Do you provide a way for users to request that their data is deleted? | **Yes** — uninstall, or Settings → Apps → Reel Block → Storage → Clear data |

The counts, the streak and the pause setting are stored on the device only, are never sent anywhere and
are never read by another app, so under Play's definitions they are not "collected".

## Permissions declaration

**Accessibility API.** The declaration form asks what the service does and why. Say:

```
Reel Block closes the Instagram Reels viewer for people who want to use Instagram without its
endless short-video feed. It is a digital wellbeing tool.

The service receives events from one app only (android:packageNames="com.instagram.android") and
checks the package again in code before it looks at any window. For each event it asks whether the
view id com.instagram.android:id/clips_viewer_view_pager is visible. If it is, it calls
performGlobalAction(GLOBAL_ACTION_BACK). It reads no text, no messages, no images and no form input,
and it writes no logs.

The app requests no Android permission at all, the INTERNET permission included, so no data can leave
the device. Before the Android accessibility settings are ever opened, the app shows a disclosure
screen that lists what the service can do, what the app keeps on the device and what it never does;
the settings open only after the user taps "Agree and continue".

The whole app is open source: https://github.com/SuzalShrestha/reelblock
```

**No other permission is declared, because the app requests none.** CI fails the build if one appears.

## Content rating and audience

Everyone. The app has no user-generated content, no communication features, no purchases and no ads.
It is not directed at children, and it collects nothing from anyone.
