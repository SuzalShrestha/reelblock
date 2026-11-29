# Reel Block design system

This file documents the design system as it is built. Every value comes from a file in `res/`, `tools/` or `src/`. If this file and a source file disagree, the source file wins: fix this file.

## 1. Goal

Two things have to be true at once.

1. **A stranger must trust it.** Someone on GitHub or in the Play Store has to trust Reel Block enough to install it and turn on an accessibility permission. So the app must look calm, plain and Pixel-quality, and it must say clearly what it can and cannot see.
2. **Someone who already installed it must want to open it again.** A blocker that is only a settings page is turned off after a week, because nothing ever shows that it worked. So the home screen is about what the app did for you: a character that reacts to the state, the days you have kept it on, the Reels it closed, and six milestones to pass. Every one of those is read from data the app already had on the phone. Nothing is invented to make a number look bigger.

These pull against each other, and trust wins every time they do. The streak and the milestones never nag, never notify (the app has no notification), never use a red number badge, and never make losing a streak feel like a punishment: pausing is one tap and the app says so. The only estimate on the screen, "Time saved", says on the same card how it is worked out.

The look is Material 3 with some M3 Expressive shapes and motion. It is built only from platform APIs: no AndroidX, no Material Components (MDC). Colours, sizes, type and motion are tokens in `res/values*/`, and layouts may use only tokens.

## 2. Two passes: v1.4 to v2.0, and v2.0 to v3.0

### v1.4 to v2.0

Version 1.4 had signals that read as "hacker tool". Each one is replaced.

| Before (v1.4) | After |
|---|---|
| Icon: black square, play button with a red slash (reads as "forbidden", like a warning or malware) | Calm teal squircle with a Reel card on pause in front of a feed card (`res/drawable/ic_launcher_*.xml`), plus a themed monochrome layer for Android 13+ |
| Harsh red accent (#C92A35) on the main button and links | Red only for real problems (error roles). Calm teal brand primary (seed #2C7A7B, `#326667` in light and `#9BD0D0` in dark) that follows the wallpaper on Android 12+ |
| ALL-CAPS letter-spaced status pill "ON/OFF/PAUSED" | Status hero: sentence-case headline, icon badge, state colour |
| Jargon: a button called "Accessibility settings", "screen IDs", "restricted settings" with no context | Plain words. "Accessibility" is explained once, on the disclosure page |
| Everyone sees setup steps and troubleshooting at once, in dense cards | A 3-page first run. Help stays one tap away ("Setup help") |
| Unicode glyphs as icons (✓, ⋮ →, digits in pink circles) | Material Symbols Rounded vectors, tinted by tokens |
| No brand: plain "Reel Block" text | Wordmark (Manrope SemiBold outlines, OFL) and logo mark |
| Platform dialog with square corners and light-only colours | M3 dialog (28dp corners, surface container high, 32% scrim) |
| Grey Material 2 switch | M3 switch (52x32 track, 16/24dp thumb) in a "main switch bar" |
| A lone number "0 Reels closed on this phone" | "This week" card with a 7-day chart, today and all-time counts, and an empty state |
| Bars drawn over a flat window | Edge-to-edge on Android 11+ |

### v2.0 to v3.0

Version 2.0 was correct and calm, and that was all it was: a status, a count and a list of rows. It read as a utility you set once and never open again. Version 3.0 keeps every promise of 2.0 and gives the app a face and a reason to come back.

| Before (v2.0) | After (v3.0) |
|---|---|
| Icon: a Reel card on pause in front of a feed card. Two cards and three shapes; muddy below 48px | The face: the pause bars **are** the eyes, over a smile. One drawing is the launcher icon, the in-app mark, the tile icon and the mascot |
| No character. A round status badge with a shield, a pause or a warning glyph | **Pip**, a mascot with five faces (`mascot_*.xml`), one per state: guarding, asleep, startled, celebrating, and a blink. It breathes and blinks while it is guarding |
| Status told you the state; nothing told you how you were doing | A streak card: days of blocking since the last pause, with a bar to the next round number |
| One number ("22 Reels closed") plus today and all-time in small text | Three tiles: today, this week, and the time those Reels would have taken, each counting up when the screen opens |
| Seven grey bars | Seven brand-coloured bars, each in a faint full-height track, with the count above it, so an empty day still reads as a day |
| Nothing to reach for | Six milestones (1, 10, 50, 100, 500, 1000) with a bar to the next, and one burst of confetti the first time you pass one |
| Hero: badge, headline and body aligned to the start | Hero: Pip centred, a state chip ("Guarding"), headline and one short line. The body was three lines; it is one |
| `targetSdkVersion` 33, below what Google Play accepts | `targetSdkVersion` 36, with the back callback that predictive back needs |
| No Store assets | `play/`: a 512px icon, a 1024x500 feature graphic built from the app's own outlines, the full listing text, the data-safety answers and the Accessibility API declaration |
| No privacy policy page | [`docs/privacy-policy.md`](privacy-policy.md), which the Play Console requires a URL for |

Screenshots. They are rendered from the real layouts with Robolectric native graphics. They are not photos taken on a phone, so fonts and spacing on a real device can differ a little. On Android 12 and newer the colours follow the wallpaper, so another wallpaper gives other colours. The files are in [`docs/screens/`](screens/).

| Screen | Before (v1.4) | After (v2.0, light) | After (v2.0, dark) |
|---|---|---|---|
| Home, off | <img src="screens/before-home-off-light.png" width="170" alt="v1.4 home, off, light"> | <img src="screens/after-home-off-light.png" width="170" alt="v2.0 home, off, light"> | <img src="screens/after-home-off-dark.png" width="170" alt="v2.0 home, off, dark"> |
| Home, on | <img src="screens/before-home-on-light.png" width="170" alt="v1.4 home, on, light"> | <img src="screens/after-home-on-light.png" width="170" alt="v2.0 home, on, light"> | <img src="screens/after-home-on-dark.png" width="170" alt="v2.0 home, on, dark"> |
| Pause question | <img src="screens/before-pause-light.png" width="170" alt="v1.4 pause question, light"> | <img src="screens/after-pause-light.png" width="170" alt="v2.0 pause question, light"> | <img src="screens/after-pause-dark.png" width="170" alt="v2.0 pause question, dark"> |

The first run, page 2 (the disclosure), light: [`after-welcome-2-light.png`](screens/after-welcome-2-light.png). The whole page in one image: [`after-welcome-2-full-light.png`](screens/after-welcome-2-full-light.png).

![Welcome, page 2 (disclosure), light](screens/after-welcome-2-light.png)

What is in the folder:

- `before-<screen>-<variant>.png` is v1.4: `home-off`, `home-on`, `home-paused`, `pause`.
- `after-<screen>-<variant>.png` is the current app: `welcome-1`, `welcome-2`, `welcome-3`, `disclosure-again` (the disclosure opened from home), `home-on`, `home-on-screen` (one screenful, so the fold is visible), `home-off`, `home-paused`, `home-stopped`, `home-changed`, `home-empty`, `home-milestone` and `pause`.
- The variant is `light`, `dark` or `font2` (font scale 2.0). Extra files: `after-home-on-rtl.png`, `after-home-on-small.png`, `after-welcome-2-rtl.png`, `after-welcome-2-small.png` (right-to-left and a small screen), and `after-home-on-android14-light.png` and `after-welcome-3-android14-light.png` (an Android 14 render: wallpaper colours, and the Restricted-setting help on page 3).
- [`audit-android11.txt`](screens/audit-android11.txt) and [`audit-android14.txt`](screens/audit-android14.txt) list every screen state that was rendered, with the number of clickable views in it. Every clickable view has a label and is at least 48dp. Both audits were run with Robolectric.
- The harness is in the repo: [`tools/screens/`](../tools/screens). It is a dev tool, not part of the APK or `build.sh`. `tools/screens/run.sh ShotsR` renders the scenes in `tools/screens/scenes.txt` as Android 11 (fixed brand colours), and `tools/screens/run.sh Shots` as Android 14 (wallpaper colours). An optional second argument picks the variants (`light`, `dark`, `font2`, `dark-font2`, `rtl`, `small`). Output is `out/screens/<class>/<scene>_<variant>.png` and `audit.txt`: for every clickable view, a label and a size of at least 48dp. The script fails if a line says FAIL. Run `./build.sh` first; it needs Maven and a JDK 17 or later. The files in `docs/screens/` were made with it and renamed. `audit-android11.txt` has the same lines as the `audit.txt` of a `ShotsR` run. The harness renders the code in the checkout, so the `before-*` files (v1.4) cannot be made again from it.

## 3. Principles

- **One status, one main action.** The home screen opens with the status hero. It has at most one filled button.
- **Tone, not shadows.** Depth comes from surface container tones. Everything sits at elevation level 0.
- **Red means a real problem.** Error roles appear only when Android stopped the service or Instagram changed.
- **Say what it can see, what it keeps and what it never does.** The disclosure page has three cards for this: "It can", "It keeps, only on this phone" and "It never". The home screen repeats it under "Private by design", and its row "What Reel Block can see" opens the disclosure again.
- **Motion is quiet.** Short, eased, and skipped when the user turned on Remove animations. Pip's breathing and blinking are the only loops, and both stop when the view leaves the screen.
- **The reward is the truth.** Every number on the home screen comes from what the app counted on this phone. The streak is days since the last pause, not a guess. The one estimate, "Time saved", is 30 seconds per Reel, and the card says so under the bars.
- **Nothing pushes.** No notification, no badge, no "don't lose your streak". Pausing is one tap, and a timed pause turns blocking back on by itself.
- **Everything is a token.** No literal dp, sp or hex in layouts or drawables. `tools/check_tokens.py` enforces it.

## 4. Colour

### Two layers

1. **Role tokens** in `res/values/colors.xml` (light) and `res/values-night/colors.xml` (dark). They are Material 3 colour roles from material-color-utilities 0.3.0, scheme TonalSpot, seed **#2C7A7B**, with the primary chroma set to **26** instead of the default 36: calm, not neon. The brand primary is `#326667` in light and `#9BD0D0` in dark. Error is the fixed M3 error palette. Success and warning are custom roles.
2. **Semantic tokens** in `res/values/colors_semantic.xml` and `res/values-night/colors_semantic.xml` (and `res/values-v27/colors_semantic.xml` for the navigation bar). They say what a colour is for. Layouts and code use these, not role names, for surfaces and text.

On Android 12 and newer, `values-v31` and `values-v34` replace the brand roles with wallpaper colours. Error, success, warning, the scrim and the brand mark stay fixed.

**Only what a screen uses is kept.** Pip replaced the round status badge, so `HeroBadge`, the `badge_hero` size, `Text.DisplayLarge`, and the icons `ic_status_on`, `ic_status_off`, `ic_status_paused` and `ic_check` were deleted with it. These colour roles were removed earlier for the same reason: `tertiary`, `on_tertiary`, `on_tertiary_container`, `secondary`, `on_secondary`, `inverse_surface`, `inverse_on_surface`, `inverse_primary`, `surface_dim`, `surface_bright`, `surface_container_low`, `success_container`, `on_success_container`, and the semantic token `divider`. They can be generated again from the seed with material-color-utilities (`SchemeTonalSpot`, primary chroma 26) if a screen needs one. Then add the pair to `tools/check_contrast.py`.

### Role tokens

Hex is `#RRGGBB`. The files store opaque colours as `#FFRRGGBB`. This table is printed from the XML files, not typed.

| Group | Role | Light | Dark |
|---|---|---|---|
| Accent | `primary` | #326667 | #9BD0D0 |
| Accent | `on_primary` | #FFFFFF | #003737 |
| Accent | `primary_container` | #B7ECEC | #164E4F |
| Accent | `on_primary_container` | #164E4F | #B7ECEC |
| Accent | `secondary_container` | #CCE8E8 | #324B4B |
| Accent | `on_secondary_container` | #324B4B | #CCE8E8 |
| Accent | `tertiary_container` | #D4E3FF | #344863 |
| Error | `error` | #BA1A1A | #FFB4AB |
| Error | `on_error` | #FFFFFF | #690005 |
| Error | `error_container` | #FFDAD6 | #93000A |
| Error | `on_error_container` | #93000A | #FFDAD6 |
| Surface | `surface` | #F4FBFA | #0E1514 |
| Surface | `surface_container_lowest` | #FFFFFF | #090F0F |
| Surface | `surface_container` | #E9EFEE | #1A2121 |
| Surface | `surface_container_high` | #E3E9E9 | #252B2B |
| Surface | `surface_container_highest` | #DDE4E3 | #2F3636 |
| Surface | `on_surface` | #161D1D | #DDE4E3 |
| Surface | `on_surface_variant` | #3F4948 | #BEC8C8 |
| Surface | `outline` | #6F7979 | #899392 |
| Surface | `outline_variant` | #BEC8C8 | #3F4948 |
| Surface | `scrim` | #000000 | #000000 |
| Custom (success, warning) | `success` | #286A48 | #92D5AB |
| Custom (success, warning) | `on_success` | #FFFFFF | #003920 |
| Custom (success, warning) | `warning` | #7D5700 | #F2BE62 |
| Custom (success, warning) | `on_warning` | #FFFFFF | #422C00 |
| Custom (success, warning) | `warning_container` | #FFDEAA | #5F4100 |
| Custom (success, warning) | `on_warning_container` | #271900 | #FFDEAA |

Success and warning are the M3 "custom colours": they are harmonised toward the seed. Success marks the "It never" icons on the disclosure page (and appears in the welcome illustration). Warning means paused. They are not replaced by dynamic colour. `tertiary_container` and `outline_variant` are used only by the illustrations.

### Semantic tokens

The dark column shows the role the token resolves to in `values-night`. Where the dark file does not list a token, it keeps the light mapping, and the role itself changes between light and dark. Printed from the XML files.

| Token | Light role | Dark role |
|---|---|---|
| `bg_window` | `surface_container` | `surface` |
| `bg_card` | `surface_container_lowest` | `surface_container_high` |
| `bg_dialog` | `surface_container_high` | `surface_container_highest` |
| `text_primary` | `on_surface` | `on_surface` |
| `text_secondary` | `on_surface_variant` | `on_surface_variant` |
| `text_link` | `primary` | `primary` |
| `icon_default` | `on_surface_variant` | `on_surface_variant` |
| `hero_on_bg` | `primary_container` | `primary_container` |
| `hero_on_fg` | `on_primary_container` | `on_primary_container` |
| `hero_on_badge` | `primary` | `primary` |
| `hero_on_badge_icon` | `on_primary` | `on_primary` |
| `hero_paused_bg` | `warning_container` | `warning_container` |
| `hero_paused_fg` | `on_warning_container` | `on_warning_container` |
| `hero_paused_badge` | `warning` | `warning` |
| `hero_paused_badge_icon` | `on_warning` | `on_warning` |
| `hero_off_bg` | `bg_card` | `bg_card` |
| `hero_off_fg` | `on_surface` | `on_surface` |
| `hero_off_badge` | `surface_container_highest` | `surface_container_highest` |
| `hero_off_badge_icon` | `on_surface_variant` | `on_surface_variant` |
| `hero_problem_bg` | `error_container` | `error_container` |
| `hero_problem_fg` | `on_error_container` | `on_error_container` |
| `hero_problem_badge` | `error` | `error` |
| `hero_problem_badge_icon` | `on_error` | `on_error` |
| `mascot_on_body` | `primary` | `primary` |
| `mascot_on_eye` | `on_primary` | `on_primary` |
| `mascot_paused_body` | `warning` | `warning` |
| `mascot_paused_eye` | `on_warning` | `on_warning` |
| `mascot_off_body` | `outline` | `outline` |
| `mascot_off_eye` | `bg_card` | `bg_card` |
| `mascot_alert_body` | `error` | `error` |
| `mascot_alert_eye` | `on_error` | `on_error` |
| `streak_icon` | `warning` | `warning` |
| `streak_icon_bg` | `warning_container` | `warning_container` |
| `badge_earned_bg` | `primary` | `primary` |
| `badge_earned_fg` | `on_primary` | `on_primary` |
| `badge_locked_edge` | `outline` | `outline` |
| `badge_locked_fg` | `text_secondary` | `text_secondary` |
| `progress_track` | `surface_container_highest` | `surface_container_highest` |
| `progress_fill` | `primary` | `primary` |
| `chart_bar` | `on_secondary_container` | `on_secondary_container` |
| `chart_bar_today` | `primary` | `primary` |
| `chart_bar_label` | `text_secondary` | `text_secondary` |
| `chart_empty` | `outline` | `outline` |
| `chart_track` | `surface_container` | `surface_container` |
| `indicator_active` | `primary` | `primary` |
| `indicator_inactive` | `outline` | `outline` |
| `nav_bar` | `scrim` on Android 8.0, `bg_window` from Android 8.1 (`values-v27`) | `bg_window` |

Brand mark colours are fixed hex values and never dynamic, so the logo stays recognisable. `brand_fg_back` is ARGB `#73BFEFEC` (about 45% opaque). A bool `light_bars` (true in light, false in dark) sets dark or light system-bar icons.

| Token | Value |
|---|---|
| `brand_bg_top` | #00696B |
| `brand_bg_bottom` | #0B5153 |
| `brand_fg` | #BFEFEC |
| `brand_fg_back` | #BFEFEC at about 45% (ARGB `#73BFEFEC`) |
| `brand_glyph` | #0B5153 |

Pip has one body colour and one face colour per hero state, each taken from the pair that already sits on that hero: `primary` / `on_primary` on the On hero, `warning` / `on_warning` on Paused, `outline` / `bg_card` on Off, `error` / `on_error` on a problem. So the character follows dynamic colour on Android 12 and newer, and every one of the eight pairs is checked (pairs 22 to 29).

The chart uses `on_secondary_container` for past days and `primary` for today, so both reach 3:1 against the card, and `chart_track` (`surface_container`) for the faint full-height track behind each bar. The track is decoration: it carries no value of its own, so it has no minimum of its own, but the bar inside it is checked against it. The page dots use `outline` for the quiet part and `primary` for the current page.

`progress_track` is the unfilled part of a progress bar. It is not a control (nothing is dragged, and the same number is written next to the bar), so only the filled part is checked: against the card and against the track.

`nav_bar` exists because Android 8.0 (API 26) has no light navigation bar: its buttons are always white, so the bar must be dark. From Android 8.1 (`values-v27`) the bar takes the window colour and the buttons follow `light_bars`. In dark mode it is always the window colour.

### Dynamic colour

| Android | Source | Notes |
|---|---|---|
| 8 to 11 (API 26 to 30) | Fixed brand hex above | minSdk is 26 |
| 12 and 13 (API 31 to 33) | `values-v31`, `values-night-v31`: wallpaper shades `system_accent1/2/3_*`, `system_neutral1/2_*` | Shade to tone: tone = 100 − shade / 10 |
| 14 and newer (API 34+) | `values-v34`, `values-night-v34`: Android's own role colours, `system_<role>_light` and `system_<role>_dark` | Same roles as API 31 |

Shade mapping for API 31 to 33:

| Role | Light shade | Dark shade |
|---|---|---|
| `primary` | accent1_600 | accent1_200 |
| `on_primary` | accent1_0 | accent1_800 |
| `primary_container` | accent1_100 | accent1_700 |
| `on_primary_container` | accent1_700 | accent1_100 |
| `secondary_container` | accent2_100 | accent2_700 |
| `on_secondary_container` | accent2_700 | accent2_100 |
| `tertiary_container` | accent3_100 | accent3_700 |
| `surface` | neutral1_10 | neutral1_900 |
| `surface_container_lowest` | neutral1_0 | neutral1_1000 |
| `surface_container` | neutral2_50 | neutral2_900 |
| `surface_container_high` | neutral1_100 | neutral1_800 |
| `surface_container_highest` | neutral2_100 | neutral2_800 |
| `on_surface` | neutral1_900 | neutral1_100 |
| `on_surface_variant` | neutral2_700 | neutral2_200 |
| `outline` | neutral2_500 | neutral2_400 |
| `outline_variant` | neutral2_200 | neutral2_700 |

API 34+ maps each role of the same name to the system colour of the same name, for example `primary` to `system_primary_light` or `system_primary_dark`. The roles that follow the wallpaper are the same 16 on API 31 and API 34: `primary`, `on_primary`, `primary_container`, `on_primary_container`, `secondary_container`, `on_secondary_container`, `tertiary_container`, `surface`, `surface_container_lowest`, `surface_container`, `surface_container_high`, `surface_container_highest`, `on_surface`, `on_surface_variant`, `outline`, `outline_variant`.

These 11 roles never follow the wallpaper: `error`, `on_error`, `error_container`, `on_error_container`, `scrim`, `success`, `on_success`, `warning`, `on_warning`, `warning_container`, `on_warning_container`.

## 5. Type scale

Font is Roboto through the platform families: `sans-serif` is weight 400, `sans-serif-medium` is weight 500. Sizes and line heights are `sp` tokens in `dimens.xml` (`type_<name>`, `type_<name>_lh`). Letter spacing is in `em`: the M3 tracking in sp divided by the size. Base style `Text` sets colour `text_primary`, high-quality line breaking and normal hyphenation.

| Style | Size / line height | Weight (family) | letterSpacing |
|---|---|---|---|
| `Text` (base, same as Body Large) | 16sp / 24sp | 400 (`sans-serif`) | 0.031 |
| `Text.DisplaySmall` | 36sp / 44sp | 400 | 0, `tnum` |
| `Text.DisplaySmall.Emphasized` | 36sp / 44sp | 500 | 0, `tnum` |
| `Text.HeadlineLarge` | 32sp / 40sp | 400 | 0 |
| `Text.HeadlineLarge.Emphasized` | 32sp / 40sp | 500 | 0 |
| `Text.HeadlineMedium` | 28sp / 36sp | 400 | 0 |
| `Text.HeadlineMedium.Emphasized` | 28sp / 36sp | 500 | 0 |
| `Text.HeadlineSmall` | 24sp / 32sp | 400 | 0 |
| `Text.HeadlineSmall.Emphasized` | 24sp / 32sp | 500 | 0 |
| `Text.TitleLarge` | 22sp / 28sp | 500 | 0 |
| `Text.TitleMedium` | 16sp / 24sp | 500 | 0.009 |
| `Text.TitleSmall` | 14sp / 20sp | 500 | 0.007 |
| `Text.BodyLarge` | 16sp / 24sp | 400 | 0.031 |
| `Text.BodyLarge.Secondary` | 16sp / 24sp | 400, colour `text_secondary` | 0.031 |
| `Text.BodyMedium` | 14sp / 20sp | 400 | 0.018 |
| `Text.BodyMedium.Secondary` | 14sp / 20sp | 400, colour `text_secondary` | 0.018 |
| `Text.BodySmall` | 12sp / 16sp | 400, colour `text_secondary` | 0.033 |
| `Text.LabelLarge` | 14sp / 20sp | 500 | 0.007 |
| `Text.LabelMedium` | 12sp / 16sp | 500 | 0.042 |
| `Text.Section` (parent `Text.TitleSmall`) | 14sp / 20sp | 500, colour `primary` | 0.007 |

A style exists only where a screen uses it. The other M3 sizes (Display Large and Medium, Label Small) stay in `dimens.xml` as `type_*` tokens, so a style can be added later. `Text.DisplayLarge` went with the single big week count that v3.0 replaced with three tiles.

**Emphasized styles** (M3 Expressive) keep the size and raise the weight from 400 to 500. We use them only for the moments that matter: the status headline (`HeadlineMedium.Emphasized`), the onboarding headlines (`HeadlineLarge.Emphasized`), the streak number (`DisplaySmall.Emphasized`) and the three tile numbers (`HeadlineSmall.Emphasized`). Nothing else is emphasized.

Every number on the home screen uses tabular figures (`tnum`), so a count that is animating up does not make the text next to it jump.

Buttons use the `LabelLarge` appearance at 16sp (`type_title_medium`). Text in dialog buttons is 14sp (`type_label_large`).

## 6. Spacing, shape, elevation, strokes, sizes

### Spacing (4dp grid)

| Token | Value | | Token | Value |
|---|---|---|---|---|
| `space_0` | 0dp | | `space_5` | 20dp |
| `space_0_5` | 2dp | | `space_6` | 24dp |
| `space_1` | 4dp | | `space_8` | 32dp |
| `space_2` | 8dp | | `space_10` | 40dp |
| `space_3` | 12dp | | `space_12` | 48dp |
| `space_4` | 16dp | | `space_16` | 64dp |

`margin_screen` is 16dp (M3 compact window). `gap_group` is 2dp, the gap between grouped list rows.

### Shape

| Token | Value | Used by |
|---|---|---|
| `radius_xs` | 4dp | Inner corners of grouped rows |
| `radius_sm` | 8dp | |
| `radius_md` | 12dp | |
| `radius_lg` | 16dp | |
| `radius_lg_increased` | 20dp (Expressive) | Outer corners of grouped rows, stat tile |
| `radius_xl` | 28dp | Dialog |
| `radius_xl_increased` | 32dp (Expressive) | Card, stat tile outer |
| `radius_xxl` | 48dp (Expressive) | Status hero |
| `radius_full` | 999dp | Buttons, switch bar, switch track, page dots |

Whether 20, 32 and 48 are official M3 Expressive tokens is not verified (see `docs/research.md`, section 4).

### Elevation

| Level | Token | Value |
|---|---|---|
| 0 | `elevation_0` | 0dp |
| 1 | `elevation_1` | 1dp |
| 2 | `elevation_2` | 3dp |
| 3 | `elevation_3` | 6dp |
| 4 | `elevation_4` | 8dp |
| 5 | `elevation_5` | 12dp |

**We use tone, level 0.** Only `elevation_0` is used (buttons). Cards and dialogs separate from the background by surface container tone.

### Strokes and state layers

| Token | Value | Used by |
|---|---|---|
| `stroke_thin` | 1dp | Defined, not used yet (the outlined button was removed) |
| `stroke_outline` | 2dp | Switch track edge when off |
| `state_pressed_alpha` | 0.10 | Pressed ripple (`res/color/state_*.xml`) |
| `scrim_alpha` | 0.32 | Dialog dim (`scrim` colour is black) |
| `press_scale` | 0.97 | Press feedback |

### Component sizes

| Token | Value | Token | Value |
|---|---|---|---|
| `touch_target` | 48dp | `badge_list` | 40dp |
| `button_height` | 48dp | `step_badge` | 28dp |
| `button_height_large` | 56dp | `dot_size` | 8dp |
| `button_padding_h` | 24dp | `dot_active_width` | 24dp |
| `list_one_line` | 56dp | | |
| `list_two_line` | 72dp | `chart_height` | 104dp |
| `icon_sm` / `icon_md` | 20dp / 24dp | `chart_bar_width` | 22dp |
| `icon_lg` / `icon_xl` | 32dp / 40dp | `chart_empty_size` | 8dp |
| `logo_mark` | 36dp | `illustration_height` / `_width` | 216dp / 300dp |
| `mascot` / `mascot_small` | 96dp / 64dp | `badge_milestone` | 48dp |
| `progress_height` | 10dp | `mascot_bob` | 4dp |
| `confetti_height` | 220dp | `confetti_piece` | 7dp |
| `wordmark_height` / `_width` | 22dp / 140dp | `dialog_width_major` / `_minor` | 65% / 95% (fractions) |
| `adaptive_icon` | 108dp | `dialog_inset` | 24dp |
| `switch_track_width` / `_height` | 52dp / 32dp | `switch_thumb_on` / `_off` | 24dp / 16dp |

The dialog width is a share of the screen, not dp: the platform alert dialog values, 65% on wide screens (`dialog_width_major`) and 95% on phones (`dialog_width_minor`). The dialog also keeps `dialog_inset` (24dp) from the screen edge.

## 7. Motion

All durations are `motion_*` integers in `res/values/motion.xml`. All curves are in `res/interpolator/`.

| Token | Value |
|---|---|
| `motion_short2` | 100ms |
| `motion_short3` | 150ms |
| `motion_short4` | 200ms |
| `motion_medium2` | 300ms |
| `motion_medium4` | 400ms |
| `motion_long2` | 500ms |
| `motion_extra_long1` | 700ms |
| `motion_extra_long4` | 1000ms |

Four more are periods, not durations, and two are counts:

| Token | Value | Use |
|---|---|---|
| `mascot_blink_period` | 4200ms | How long Pip's eyes stay open between blinks |
| `mascot_blink_shut` | 130ms | How long they stay shut |
| `mascot_bob_period` | 2600ms | Half a breath: up in 2600ms, down in 2600ms |
| `confetti_duration` | 1600ms | One burst, start to fade-out |
| `confetti_pieces` | 28 | Pieces in a burst |
| `stagger_step` | 60ms | Gap between two cards arriving |

| Curve | Control points (x1, y1, x2, y2) | Use |
|---|---|---|
| `standard` | 0.2, 0, 0, 1 | Small, utility moves (press down) |
| `emphasized` | Path: `M 0,0 C 0.05,0 0.133333,0.06 0.166666,0.4 C 0.208333,0.82 0.25,1 1,1` | State changes that stay on screen (hero colour) |
| `emphasized_decelerate` | 0.05, 0.7, 0.1, 1 | Things that enter |

Two more motion tokens are floats in `res/values/dimens.xml`:

| Token | Value | Use |
|---|---|---|
| `pop_start_scale` | 0.6 | Where Pip's pop starts when the state changes |
| `pop_overshoot` | 2.2 | Tension of the `OvershootInterpolator` in the pop |

`press_scale` (0.97, see section 6) is the third. `Resources.getFloat` needs API 29 and minSdk is 26, so `Ui.token()` reads these through `TypedValue`.

**Press feedback** (`res/animator/press.xml`, set on every button): the control scales to 0.97 in 150ms (`standard`), and back to 1 in 200ms (`emphasized_decelerate`). The ripple is the pressed state layer at 10%.

**What animates** (all in `Ui.java`, `WeekChart.java`, `Welcome.java`):

| What | Motion |
|---|---|
| Hero colour change | Background tint, 500ms, `emphasized`. Skipped on first draw |
| Hero first appears | Fade in and rise 16dp, 500ms, `emphasized_decelerate` |
| Pip pops | Scale from `pop_start_scale` (0.6) to 1 with a small overshoot (`OvershootInterpolator`, tension `pop_overshoot`, 2.2), 500ms. Only when the state changes |
| Pip breathes | `translationY` 0 to -4dp (`mascot_bob`) and back, 2600ms each way, `AccelerateDecelerate`, forever. Starts on attach, is cancelled on detach |
| Pip blinks | The drawable swaps to `mascot_on_blink` for 130ms every 4200ms. Only the awake face blinks; asleep and startled have no open eyes |
| The three tiles | Each counts up from 0, 700ms, `emphasized_decelerate`. Once, when the screen opens. Skipped for values under 2. "Time saved" counts in minutes and formats each step, so it reads "0 min" to "11 min" |
| Cards arrive | Streak, tiles, week and milestones fade in and rise 16dp, 60ms apart, 500ms each, `emphasized_decelerate`. Once, when the screen opens |
| Progress bars | Fill from 0 to the value, 700ms, `emphasized_decelerate`. Once, when the screen opens |
| Chart bars | Grow from the baseline, 700ms, `emphasized_decelerate`, with the count above each bar fading in with it. Once, when the screen opens |
| Confetti | 28 rounded pieces fall the height of the view with `p*p` (gravity, not a constant speed), spin up to two turns, drift sideways and fade over the last 30%. 1600ms. Once per milestone |
| Onboarding pages | Slide 32dp (`space_8`) from the side they come from, plus fade, 500ms, `emphasized_decelerate`. Mirrored in right-to-left languages |

Every one of these checks `ValueAnimator.areAnimatorsEnabled()` (`Ui.animate()`). If the user turned on Remove animations, the view jumps to its final state.

## 8. Components

Theme: `Theme.ReelBlock` (parent: platform Material Light or Dark `NoActionBar`). The window and the status bar use `bg_window`. The navigation bar uses `nav_bar` (see Semantic tokens: `scrim` on Android 8.0, `bg_window` from 8.1). System-bar icon colour follows `light_bars`. On Android 11 and newer the bars are transparent and the content is drawn behind them (`Ui.edgeToEdge`).

### Buttons

Base style `Button`: pill shape (`radius_full`), minimum 48dp high and wide, 24dp horizontal padding, 12dp vertical padding, 16dp top margin, centred label, no all-caps, elevation 0, press animator, text 16sp.

| Style | Container | Label | Edge | Ripple | Use |
|---|---|---|---|---|---|
| `Button.Filled` | `primary`, **56dp** minimum height | `on_primary` | none | `state_on_primary` | The one main action of a screen |
| `Button.Tonal` | `secondary_container` | `on_secondary_container` | none | `state_on_surface` | A secondary action that still matters ("Open App info") |
| `Button.Text` | none | `primary` | none | `state_primary` | The quietest action ("Not now", "Read the code", "Let us know") |
| `IconButton` | none, round ripple | icon tinted `text_primary` | none | `state_on_surface` | 48dp square, 12dp padding, 24dp icon. Needs a `contentDescription` ("Back") |

States: default and pressed (ripple 10% plus scale 0.97). Accessibility: every button is at least 48dp; contrast pairs 10 (filled), 11 (tonal) and 7 (text) are in the table in section 10.

### Card

`Card`: flat container `bg_card`, 28dp corners, 20dp padding, 12dp top margin, no shadow. In light, `bg_card` (`surface_container_lowest`) is lighter than the window (`surface_container`). In dark it is lighter too (`surface_container_high` on `surface`). Headings inside a card carry `accessibilityHeading`. Text pairs: 2, 5.

### Status hero

`Hero` (parent `Card`): `bg_hero`, 48dp corners (`radius_xxl`), 24dp side and 20dp top and bottom padding, everything centred. Anatomy, top to bottom: **Pip** (`Mascot`, 96dp, hidden from TalkBack), the state chip (`Chip`, a pill in the state's badge colour with one word), the headline (`Text.HeadlineMedium.Emphasized`, `accessibilityHeading`, **`accessibilityLiveRegion="polite"`**), one line of body (`Text.BodyLarge`), then the action. Colours, face and text are set in `MainActivity.render()` with an animated tint. Because the headline is a polite live region, TalkBack reads the new headline when the state changes.

The chip carries a word, not an icon, so its pair needs 4.5:1, not 3:1 (pairs 18 to 21).

**The first second.** When the home screen opens, the hero is hidden (invisible, not removed) while the service looks stopped, for 1 second (uptime clock). Android may still be binding the service. During that second the self-check line is empty too, so the app shows no status at all. If the service is still not running after the second, the Stopped hero appears with the usual fade and rise. Other states show at once.

**On with no Instagram.** The On hero has a second body text when the self-check says Instagram is not installed: "Instagram is not on this phone yet. When you install it, Reels will close." The headline stays "Reels are blocked".

**Self-check row.** Below the hero is a `Row.Single` titled "Self-check". Its supporting text is a polite live region and shows one of seven lines. Tapping the row reads Instagram's resource table again and announces "Checked just now". The icon is `ic_health` on `secondary_container`. When the hero shows Stopped or Changed, it becomes `ic_status_problem` on `error_container` (pair 17).

| Result | Line |
|---|---|
| OK | Running. Instagram *version* has the Reels screen. |
| OFF | Off. Turn it on to start. |
| STOPPED | Not running. Android stopped it. |
| CHANGED | Reels screen not found in Instagram *version*. |
| NO_INSTAGRAM | Instagram is not installed. |
| UNKNOWN | Running. Could not read Instagram *version* right now. Try again later. |
| CHECKING | Running. Checking Instagram *version*… |

Instagram's resource table is read on a background thread, once per Instagram install or update. The line says CHECKING until that is done.

| State | Chip | Headline | Container / text | Chip colours | Pip | Action |
|---|---|---|---|---|---|---|
| On | Guarding | Reels are blocked | `hero_on_bg` (`primary_container`) / `hero_on_fg` | `hero_on_badge` / `hero_on_badge_icon` | `mascot_on`, blinks | Switch "Block Reels" (on) |
| Paused | Asleep | Reels are paused | `hero_paused_bg` (`warning_container`) / `hero_paused_fg` | `hero_paused_badge` / `hero_paused_badge_icon` | `mascot_paused` | Switch "Block Reels" (off) |
| Off | Not set up | Reel Block is off | `hero_off_bg` (`bg_card`) / `hero_off_fg` | `hero_off_badge` / `hero_off_badge_icon` | `mascot_off` | Filled "Turn on Reel Block" |
| Stopped | Needs a fix | Android stopped Reel Block | `hero_problem_bg` (`error_container`) / `hero_problem_fg` | `hero_problem_badge` / `hero_problem_badge_icon` | `mascot_alert` | Filled "Open Accessibility settings" |
| Changed | Needs a fix | Instagram has changed | same as Stopped | same as Stopped | `mascot_alert` | Filled "Get the newest version" and text "Let us know" |

A milestone passed in this session replaces the face with `mascot_cheer` for two seconds, whatever the state is.

The text button in the Changed state takes the hero text colour (`hero_problem_fg`). Contrast pairs 13 to 16 (text) and 18 to 21 (badge icons).

### Pip, the mascot (`Mascot.java`, `mascot_*.xml`)

`Mascot` is an `ImageView` that swaps between five faces and runs two loops. Every face is drawn on the same 108-unit canvas as the launcher icon, with the same eyes and the same smile, so the icon and the character cannot drift apart.

| Face | File | Drawing | Shown when |
|---|---|---|---|
| Guarding | `mascot_on.xml` | Head, two pause-bar eyes, a smile | Blocking |
| Blink | `mascot_on_blink.xml` | The same, eyes as two short pills | 130ms every 4200ms, while guarding |
| Asleep | `mascot_paused.xml`, `mascot_off.xml` | Closed lids, a yawn, three sleep bubbles | Paused (warm) and Off (grey) |
| Startled | `mascot_alert.xml` | Raised brows, round eyes, a small mouth | Android stopped it, or Instagram changed |
| Celebrating | `mascot_cheer.xml` | Happy arcs and an open smile | Two seconds after a milestone is passed |

Geometry (viewport 108): head is a rounded square from (14,14) to (94,94), radius 26. Eyes are two stadium bars 11 wide and 28 tall, at x 36 to 47 and x 61 to 72, y 34 to 62. The smile is a 7-wide round-capped stroke, `M41,70q13,12 26,0`. The launcher icon is the eyes and the smile alone, because the launcher's own mask supplies the head.

`setFace(face, blink)` is the only entry point; `blink` is 0 for a face with no open eyes. Both loops start in `onAttachedToWindow` and stop in `onDetachedFromWindow`, and neither starts when `Ui.animate()` is false. Pip is `importantForAccessibility="no"`: the headline next to it says the same thing in words.

### Streak card

A `Card`, shown only while the streak is above 0 (so it disappears while paused or off). A `CardHeadIcon` with `ic_flame` in `streak_icon` on `streak_icon_bg`, the number (`StreakNumber`, `Text.DisplaySmall.Emphasized`), and the words "days of blocking" (a plural). Under them a `Progress` bar to the next goal, and one line: "Next: a 14-day run. 2 to go."

**What the number means.** Local days since blocking last started, counting today. It starts when the app or the service first sees blocking running (`State.guard`), and it ends on a pause, when the service is off, and when Android has stopped it (`State.breakStreak`). Goals are 3, 7, 14, 30, 100 and 365 days; the bar fills from the last goal passed to the next one, not from zero.

**What it cannot see.** If the service is turned off in Android settings and the app is never opened, the run only ends the next time the app runs. The app checks the real state on every render, so the number on screen is always checked against "is it blocking right now?".

The whole card is one focusable thing with the description "12 days of blocking, with no pause."

### Number tiles

Three `StatTile`s in a `StatRow`, each `bg_card` with 20dp corners, sharing the width equally, 8dp apart, on the window colour. Value in `StatValue` (`Text.HeadlineSmall.Emphasized`, tabular), label in `StatLabel` (`Text.LabelMedium`, `text_secondary`). They are hidden while nothing has ever been closed.

| Tile | Value |
|---|---|
| Today | Reels closed today |
| This week | The sum of the last 7 days |
| Time saved | The same sum times `State.SECONDS_PER_REEL` (30), in minutes, or in hours above 120 minutes |

"Time saved" is the only estimate in the app. It is not measured: nothing knows how long you would have watched. The week card says the number it uses, right under the bars: "About 30 seconds per Reel." Each tile is focusable and reads as one thing: "11 min, Time saved".

### Milestones card

A `Card` with `ic_star`, the line "Next: 500 Reels closed. 372 to go.", a `Progress` bar, and six circles (`MilestoneBadge`, 48dp) at 1, 10, 50, 100, 500 and 1000 all-time Reels. A `Space` with weight 1 between each pair shares out the width that is left, so the circles stay round on a 360dp screen instead of being squeezed.

A milestone reached is a filled circle, `badge_earned_bg` with the number in `badge_earned_fg`. One not reached is an outlined circle (`bg_badge_locked`, a 2dp `badge_locked_edge` ring) with the number in `badge_locked_fg`. The circle cannot grow, because six of them must fit one row, so the number inside auto-sizes between 11sp and 14sp; the same value is in the line above the bar, which does follow the font scale. The circles are hidden from TalkBack and the card reads "4 of 6 milestones passed."

### Confetti (`Confetti.java`)

A `View` over the scroll view, `INVISIBLE` until `burst()` is called, so it never takes a touch. `burst()` draws 28 rounded pieces in `primary`, `warning`, `success` and `on_primary_container` falling with gravity, spinning and fading. The random seed is fixed, so a burst is the same every time and a screenshot of it is stable. It does nothing when `Ui.animate()` is false.

It runs once per milestone: `State.seenLevel` holds the highest milestone already celebrated. If the app data is cleared, the level drops, the lower value is stored and nothing is celebrated again until a new milestone is passed. TalkBack hears "100 Reels closed. Nice." instead of the animation.

### List rows (grouped)

`Row` is a 72dp-minimum row (`list_two_line`): 16dp side padding, 12dp top and bottom padding, vertical centre. Rows in a group are 2dp apart (`gap_group`). A group's first row (`Row.Top`) and a lone row (`Row.Single`) have an extra 8dp above them. Section headers (`SectionHeader`, parent `Text.Section`, 24dp above, `accessibilityHeading`) sit between groups.

| Style | Background | Corners (top / bottom) |
|---|---|---|
| `Row.Top` | `bg_row_top` | 20dp / 4dp |
| `Row` (middle) | `bg_row_middle` | 4dp / 4dp |
| `Row.Bottom` | `bg_row_bottom` | 4dp / 20dp |
| `Row.Single` | `bg_row_single` | 20dp / 20dp |

Parts: `RowIcon` (40dp circle, `secondary_container`, 24dp icon in `on_secondary_container`, 16dp end margin), `RowTexts` (title `RowTitle` = `Text.BodyLarge`, supporting text `RowBody` = `Text.BodyMedium.Secondary`), optional `RowTrailing` (24dp `icon_default`, 12dp start margin; chevron or open-in-new). Icons are hidden from TalkBack, so the row is read from its two texts. Clickable rows are `clickable` and `focusable`. Info-only rows are `focusable` but not `clickable`. States: default, pressed (10% ripple). Pairs 2, 5, 22.

### Switch row (main switch bar)

`SwitchRow` (parent `Text.TitleMedium`): a pill (`bg_switch_row`, `bg_card`, `radius_full`) inside the hero, 56dp minimum, 16dp start and 12dp end padding, label at the start, switch at the end. **The whole row is the touch target.** Label: "Block Reels".

| Part | On | Off |
|---|---|---|
| Track 52x32dp | `primary` | `surface_container_highest` with 2dp `outline` edge |
| Thumb | 24dp, `on_primary` | 16dp, `outline` |

Turning the switch off opens the pause dialog. If the user picks nothing, the switch goes back on. Pairs 24, 28 to 30.

### Dialog

`Theme.ReelBlock.Dialog`: M3 basic dialog. Container `bg_dialog` (`surface_container_high` in light, `surface_container_highest` in dark), 28dp corners, 24dp inset from the screen edge, its minimum width is 95% of the screen on a phone and 65% on a wide screen, scrim at 32%. Parts: `Dialog.Title` (`Text.HeadlineSmall`, 24dp padding, `accessibilityHeading`), `Dialog.Body` (`Text.BodyMedium.Secondary`), `Dialog.Option` (`Text.BodyLarge`, 56dp minimum, 24dp side padding, 24dp leading icon in `icon_default`, 16dp gap, pressed ripple), `Dialog.Button` (text button at the end, 14sp). Back, a tap outside, or Cancel all dismiss it, and blocking stays on. The pause dialog and the info dialog wrap their content in a `ScrollView`, so at large font sizes the options and the button can be reached by scrolling. Pairs 3, 6, 8, 23.

### Empty state

Inside the "This week" card, while no Reel has ever been closed. It replaces the numbers and the chart. Title `EmptyState.Title` (`Text.TitleMedium`): "Nothing closed yet". One line of `Text.BodyMedium.Secondary`: "Open Instagram and tap Reels to try it. The count stays on this phone." It says what to do and where the data lives.

### Step badge

`Step` (parent `Text.TitleSmall`): a 28dp circle, `primary_container`, number in `on_primary_container`, 12dp end margin. The step sentence next to it carries the meaning, so the badge is hidden from TalkBack. Pair 12.

### Page dots

Built in `Welcome.java` from `drawable/dot`: 8dp circles, 8dp apart. The current page is a 24dp-wide pill (`dot_active_width`) in `indicator_active` (`primary`); the others are `indicator_inactive` (`outline`), so they still reach 3:1 against the window. The container's description is "Page 2 of 3", and the page change is announced. The pill shape, not only colour, shows the current page. Pairs 31 and 32.

### Week chart (`WeekChart.java`)

Seven bars for the last 7 days, today last. Bar width 22dp, chart height 104dp. Each bar stands in a faint full-height track (`chart_track`, the full bar width, fully rounded), so a day with no Reels still reads as a day instead of as a gap. Bar height is relative to the busiest day, with a minimum of the bar width. A day with no Reels shows an 8dp dot (`chart_empty`) at the bottom of its track.

Past days use `chart_bar` (`on_secondary_container`); today uses `chart_bar_today` (`primary`) for the bar, the count and the weekday. The count sits above each non-empty bar and the narrow weekday name under it, both `type_label_medium` (so both follow the font scale), in `chart_bar_label` (`text_secondary`). The view measures itself as count + gap + chart + gap + weekday, so the counts never clip. In right-to-left languages the chart is mirrored, so today is on the left. Bars grow in 700ms on first draw, and the counts fade in with them.

Accessibility: the chart is one view with one spoken sentence list: "Last 7 days. Monday: 2 Reels. … today: 3 Reels." Pairs 5, 9, 30 to 35.

## 9. Copy rules

- Short sentences. One idea each.
- Everyday words. No "screen IDs", "node", "service" in the UI.
- Explain "accessibility" once, on the disclosure page. Elsewhere, name the Android screen only when pointing to it.
- Say what it can see **and** what it cannot see.
- No blame. The app says what Android did, not what the user did.
- Numbers with units: "For 15 minutes", "about 20 seconds".
- Sentence case. No ALL CAPS.

| Before | After |
|---|---|
| Switch is grey? | Is the switch grey, or does it say “Restricted setting”? |
| Accessibility settings (button) | Turn on Reel Block |
| OFF | Reel Block is off |
| Reads only screen IDs | It checks screen names. It never reads your messages, posts or photos. |
| You broke it | Android stopped Reel Block |

All strings live in `res/values/strings.xml`. The text shown in Android's own Accessibility settings (`service_summary`, `service_description`) must match the disclosure page.

## 10. Accessibility rules

- **Contrast.** Text 4.5:1. Large text, icons and control edges 3:1. `tools/check_contrast.py` checks the pairs below and exits 1 on any failure.
- **Touch targets** are at least 48dp (`touch_target`). Small visuals (the 28dp step badge) are not touchable.
- **Every control is labelled.** Icon-only buttons have a `contentDescription`. Decorative icons are `importantForAccessibility="no"`.
- **Headings are marked** with `accessibilityHeading`: the app bar, section headers, card titles, dialog titles, onboarding titles, the hero headline.
- **Live regions:** the hero headline and the self-check text are `polite`.
- **The chart has one spoken sentence list** (see Week chart).
- **Font scale 200%.** All text is in `sp`; text views wrap and rows use minimum heights, not fixed heights. Test at 200%. The pause and info dialogs scroll at large font sizes.
- **Right-to-left.** Layouts use start and end, never left and right. Directional icons are `autoMirrored` (`ic_back`, `ic_back_press`, `ic_chevron`, `ic_open`). The chart and the page slide are mirrored.
- **Small screens.** Design for 360dp wide. Screens scroll; the onboarding buttons stay at the bottom.
- **Reduced motion.** See section 7.

### Contrast pairs

Checked result:

```
54 pairs x 6 colour sets: all pass
```

The 54 pairs below are the `PAIRS` list in `tools/check_contrast.py`, in the same order. The table is printed by `python3 tools/check_contrast.py --md`, not typed. The Light and Dark columns are the two fixed sets. Four more sets are checked the same way: light and dark for Android 12 to 13, and light and dark for Android 14 and newer. All pass. The last ratio column is the lowest of those four sets. Dynamic colours depend on the wallpaper, so they cannot be read as hex. The script instead resolves each role to a tone. For API 31 to 33 the shade fixes the tone (tone = 100 − shade / 10, and tone is CIE lightness L*). For API 34+ it uses the M3 tone of each role (for example primary 40 in light, 80 in dark). Contrast then follows from the tones, whatever the wallpaper hue. The brand mark pairs (53 and 54 below) use fixed hex in every set.

| # | Text or icon on background | Min | Light | Dark | Lowest in the 4 dynamic sets | Used for |
|---|---|---|---|---|---|---|
| 1 | `text_primary` on `bg_window` | 4.5:1 | 14.70:1 | 14.33:1 | 13.27:1 | body text, app bar wordmark |
| 2 | `text_primary` on `bg_card` | 4.5:1 | 17.11:1 | 11.16:1 | 10.18:1 | card and row titles, switch label |
| 3 | `text_primary` on `bg_dialog` | 4.5:1 | 13.93:1 | 9.57:1 | 9.55:1 | dialog title and options |
| 4 | `text_secondary` on `bg_window` | 4.5:1 | 7.99:1 | 10.81:1 | 8.03:1 | onboarding body, version |
| 5 | `text_secondary` on `bg_card` | 4.5:1 | 9.30:1 | 8.42:1 | 7.72:1 | row supporting text, chart labels |
| 6 | `text_secondary` on `bg_dialog` | 4.5:1 | 7.57:1 | 7.22:1 | 7.24:1 | dialog body |
| 7 | `primary` on `bg_window` | 4.5:1 | 5.58:1 | 10.85:1 | 5.55:1 | section headers, text buttons |
| 8 | `primary` on `bg_dialog` | 4.5:1 | 5.29:1 | 7.24:1 | 5.00:1 | dialog Cancel |
| 9 | `primary` on `bg_card` | 4.5:1 | 6.50:1 | 8.45:1 | 6.46:1 | chart 'today' label |
| 10 | `on_primary` on `primary` | 4.5:1 | 6.50:1 | 7.70:1 | 6.46:1 | filled button label |
| 11 | `on_secondary_container` on `secondary_container` | 4.5:1 | 7.25:1 | 7.25:1 | 7.24:1 | tonal button label, row icons |
| 12 | `on_primary_container` on `primary_container` | 4.5:1 | 7.25:1 | 7.25:1 | 7.24:1 | step numbers |
| 13 | `hero_on_fg` on `hero_on_bg` | 4.5:1 | 7.25:1 | 7.25:1 | 7.24:1 | hero text: on |
| 14 | `hero_paused_fg` on `hero_paused_bg` | 4.5:1 | 13.29:1 | 7.26:1 | 7.26:1 | hero text: paused |
| 15 | `hero_off_fg` on `hero_off_bg` | 4.5:1 | 17.11:1 | 11.16:1 | 10.18:1 | hero text: off |
| 16 | `hero_problem_fg` on `hero_problem_bg` | 4.5:1 | 7.24:1 | 7.24:1 | 7.24:1 | hero text and its text button: stopped / Instagram changed |
| 17 | `on_error_container` on `error_container` | 4.5:1 | 7.24:1 | 7.24:1 | 7.24:1 | self-check problem icon |
| 18 | `hero_on_badge_icon` on `hero_on_badge` | 4.5:1 | 6.50:1 | 7.70:1 | 6.46:1 | hero chip: on |
| 19 | `hero_paused_badge_icon` on `hero_paused_badge` | 4.5:1 | 6.49:1 | 7.74:1 | 6.49:1 | hero chip: paused |
| 20 | `hero_off_badge_icon` on `hero_off_badge` | 4.5:1 | 7.21:1 | 7.22:1 | 7.24:1 | hero chip: off |
| 21 | `hero_problem_badge_icon` on `hero_problem_badge` | 4.5:1 | 6.46:1 | 7.72:1 | 6.46:1 | hero chip: problem |
| 22 | `mascot_on_body` on `hero_on_bg` | 3.0:1 | 5.02:1 | 5.51:1 | 5.00:1 | Pip on the hero: blocking |
| 23 | `mascot_on_eye` on `mascot_on_body` | 3.0:1 | 6.50:1 | 7.70:1 | 6.46:1 | Pip's eyes and smile: blocking |
| 24 | `mascot_paused_body` on `hero_paused_bg` | 3.0:1 | 5.03:1 | 5.49:1 | 5.03:1 | Pip on the hero: paused |
| 25 | `mascot_paused_eye` on `mascot_paused_body` | 3.0:1 | 6.49:1 | 7.74:1 | 6.49:1 | Pip's eyes and smile: paused |
| 26 | `mascot_off_body` on `hero_off_bg` | 3.0:1 | 4.48:1 | 4.56:1 | 4.15:1 | Pip on the hero: off |
| 27 | `mascot_off_eye` on `mascot_off_body` | 3.0:1 | 4.48:1 | 4.56:1 | 4.15:1 | Pip's eyes and smile: off |
| 28 | `mascot_alert_body` on `hero_problem_bg` | 3.0:1 | 5.00:1 | 5.51:1 | 5.00:1 | Pip on the hero: problem |
| 29 | `mascot_alert_eye` on `mascot_alert_body` | 3.0:1 | 6.46:1 | 7.72:1 | 6.46:1 | Pip's eyes and smile: problem |
| 30 | `streak_icon` on `streak_icon_bg` | 3.0:1 | 5.03:1 | 5.49:1 | 5.03:1 | the streak flame in its circle |
| 31 | `badge_earned_fg` on `badge_earned_bg` | 4.5:1 | 6.50:1 | 7.70:1 | 6.46:1 | the number in a milestone reached |
| 32 | `badge_earned_bg` on `bg_card` | 3.0:1 | 6.50:1 | 8.45:1 | 6.46:1 | the filled circle of a milestone reached |
| 33 | `badge_locked_edge` on `bg_card` | 3.0:1 | 4.48:1 | 4.56:1 | 4.15:1 | the ring of a milestone not reached |
| 34 | `badge_locked_fg` on `bg_card` | 4.5:1 | 9.30:1 | 8.42:1 | 7.72:1 | the number in a milestone not reached |
| 35 | `progress_fill` on `bg_card` | 3.0:1 | 6.50:1 | 8.45:1 | 6.46:1 | progress to the next milestone or streak goal |
| 36 | `progress_fill` on `progress_track` | 3.0:1 | 5.04:1 | 7.24:1 | 5.00:1 | the filled part of a progress bar |
| 37 | `chart_bar` on `chart_track` | 3.0:1 | 8.04:1 | 12.68:1 | 8.03:1 | chart bars in their track |
| 38 | `chart_bar_today` on `chart_track` | 3.0:1 | 5.58:1 | 9.60:1 | 5.55:1 | chart bar today, in its track |
| 39 | `chart_empty` on `chart_track` | 3.0:1 | 3.85:1 | 5.18:1 | 3.85:1 | chart: dot for a day with no Reels closed, in its track |
| 40 | `chart_bar_label` on `bg_card` | 4.5:1 | 9.30:1 | 8.42:1 | 7.72:1 | the count above a bar and the weekday under it |
| 41 | `icon_default` on `bg_card` | 3.0:1 | 9.30:1 | 8.42:1 | 7.72:1 | chevrons, dialog option icons |
| 42 | `icon_default` on `bg_dialog` | 3.0:1 | 7.57:1 | 7.22:1 | 7.24:1 | dialog option icons |
| 43 | `primary` on `bg_card` | 3.0:1 | 6.50:1 | 8.45:1 | 6.46:1 | disclosure 'can' icons, switch track (on) against the switch bar |
| 44 | `success` on `bg_card` | 3.0:1 | 6.47:1 | 8.45:1 | 6.47:1 | disclosure 'never' icons |
| 45 | `chart_bar` on `bg_card` | 3.0:1 | 9.36:1 | 11.15:1 | 9.35:1 | chart bars |
| 46 | `chart_bar_today` on `bg_card` | 3.0:1 | 6.50:1 | 8.45:1 | 6.46:1 | chart bar today |
| 47 | `on_primary` on `primary` | 3.0:1 | 6.50:1 | 7.70:1 | 6.46:1 | switch thumb (on) |
| 48 | `outline` on `surface_container_highest` | 3.0:1 | 3.47:1 | 3.91:1 | 3.47:1 | switch thumb (off) on its track |
| 49 | `outline` on `bg_card` | 3.0:1 | 4.48:1 | 4.56:1 | 4.15:1 | switch track edge (off) against the switch bar |
| 50 | `indicator_active` on `bg_window` | 3.0:1 | 5.58:1 | 10.85:1 | 5.55:1 | page indicator, current page |
| 51 | `indicator_inactive` on `bg_window` | 3.0:1 | 3.85:1 | 5.86:1 | 3.85:1 | page indicator, other pages |
| 52 | `chart_empty` on `bg_card` | 3.0:1 | 4.48:1 | 4.56:1 | 4.15:1 | chart: dot for a day with no Reels closed |
| 53 | `brand_fg` on `brand_bg_bottom` | 3.0:1 | 7.24:1 | 7.24:1 | 7.24:1 | logo: the face on teal |
| 54 | `brand_fg` on `brand_bg_top` | 3.0:1 | 5.19:1 | 5.19:1 | 5.19:1 | logo: the face on the lighter end of the gradient |

## 11. Brand

### The idea

Reel Block presses Back on Reels. The universal sign for "stopped" is the pause glyph: two bars. The mark turns those two bars into a pair of eyes and puts a smile under them. So the pause symbol, the app icon and the mascot are one drawing, and the thing that stops the Reels has a face.

The face is drawn once, on a 108-unit canvas, and reused everywhere:

| Where | File | What it draws |
|---|---|---|
| Launcher icon | `ic_launcher_bg.xml` + `ic_launcher_fg.xml` | The teal square is the head (the launcher's mask rounds it); the foreground is the eyes and the smile |
| Themed icon (Android 13+) | `ic_launcher_mono.xml` | The same eyes and smile in one colour; the launcher tints it |
| In-app mark | `logo_mark.xml` | The same, with the squircle drawn in: a 36dp rounded square with the face on it |
| Quick Settings tile | `ic_tile_brand.xml`, row icon `ic_tile.xml` | The head as an outline and the two eyes, one colour, 24dp |
| Mascot | `mascot_*.xml` | The head as a filled square, plus the face for that state (section 8) |
| Play Store | `play/icon.svg`, `play/feature-graphic.svg` | The same path data as the vectors above, in SVG |

### Geometry

| Part | Construction (viewport 108) |
|---|---|
| Background / head | Launcher: the full square, linear gradient from `brand_bg_top` at (20,0) to `brand_bg_bottom` at (88,108). Mascot: a rounded square from (14,14) to (94,94), radius 26 |
| Eyes | Two stadium bars 11 wide and 28 tall, radius 5.5, at x 36 to 47 and x 61 to 72, y 34 to 62 |
| Smile | A round-capped stroke 7 wide: `M41,70q13,12 26,0` |

The eyes span 36 units of the launcher's 72-unit visible area, so the face reads at 48px and the square is never empty. Nothing reaches outside the 66dp safe zone: the furthest point of the smile is 26 units from the centre, and the zone allows 33.

Brand colours are fixed hex and never follow the wallpaper, so the icon stays recognisable: `brand_bg_top` #00696B, `brand_bg_bottom` #0B5153, `brand_fg` #BFEFEC. Inside the app, Pip uses role tokens instead (section 4), because there it sits on a surface that does follow the wallpaper. `brand_glyph` and `brand_fg_back` were removed with the old two-card mark.

Nothing in the mark reads as forbidden: no slash, no red, no play button with a cross through it. It is a calm face that happens to be a pause sign.

### Other brand assets

- **Wordmark** (`wordmark.xml`): "Reel Block" in Manrope SemiBold as vector outlines, tracking -1%, 140x22dp. Tinted `text_primary`, so it follows light and dark. The Play feature graphic uses the same outlines.
- **Illustrations** (`ill_welcome`, `ill_privacy`, `ill_setup`): 300x216dp vectors that use role tokens, so they follow dark mode and dynamic colour. Pip appears in all three: in front of the Reels card on the welcome page, inside the shield on the disclosure page, and as the app icon in the settings row on the setup page.
- **Play Store graphics** (`play/`): built by [`tools/play-assets.sh`](../tools/play-assets.sh) from `play/icon.svg` and `play/feature-graphic.svg`, which carry the same path data as the Android vectors. macOS only (it uses `qlmanage` and `sips`). Re-run it after any change to the mark.

### Licenses

| Asset | License |
|---|---|
| Material Symbols Rounded icons (`ic_back`, `ic_back_press`, `ic_chevron`, `ic_close`, `ic_code`, `ic_eye`, `ic_eye_off`, `ic_health`, `ic_help`, `ic_lock`, `ic_no_internet`, `ic_open`, `ic_pause`, `ic_restart`, `ic_schedule`, `ic_share`, `ic_status_problem`) | Apache-2.0, from google/material-design-icons |
| Drawn for Reel Block (`ic_launcher_*`, `logo_mark`, `ic_tile`, `ic_tile_brand`, `mascot_*`, `ic_flame`, `ic_star`, `ic_chart`, `ill_*`) | MIT, with the app |
| Manrope (wordmark) | SIL Open Font License 1.1. Used as outlines only, no font file ships |
| App code | MIT (`LICENSE`) |

## 12. How to add something

1. **Reuse a token.** Look in `colors_semantic.xml`, `dimens.xml`, `type.xml`, `motion.xml` and `styles.xml` first.
2. **If you need a new one, add it in the right file:**
   - a colour for a purpose: `colors_semantic.xml` (and `values-night/colors_semantic.xml` if it differs in dark);
   - a new colour role (only if a screen uses it): `colors.xml` and `values-night/colors.xml`, generated from the seed with material-color-utilities (`SchemeTonalSpot`, primary chroma 26), then the `values-v31` and `values-night-v31` and `values-v34` and `values-night-v34` files if it should follow the wallpaper;
   - a size, radius, stroke or alpha: `dimens.xml`;
   - a text style: `type.xml`;
   - a duration or curve: `motion.xml` or `res/interpolator/`;
   - a component: a style in `styles.xml` and, if it has a shape or ripple, a drawable.
3. **Never put a literal in a layout or drawable.** No `16dp`, `14sp` or `#RRGGBB`.
4. **Add the new colour pair to `PAIRS`** in `tools/check_contrast.py` when it carries text, an icon or a control edge.
5. **Run both checks and fix failures:**

```
python3 tools/check_contrast.py   # exits 1 if a pair fails
python3 tools/check_tokens.py     # exits 1 if a layout or drawable has a literal value
tools/check_logic.sh              # the streak and milestone maths, on a plain JVM (./build.sh first)
```

Then look at it. The renderer is the only way to see a change without a phone:

```
./build.sh                                                  # NO_INSTALL=1 to skip adb
tools/screens/run.sh ShotsR light,dark,font2,rtl,small      # out/screens/ShotsR/*.png
tools/screens/publish.sh                                    # copy them into docs/screens/
```

6. **Animate with `Ui`.** Use the motion tokens, and skip the animation when `Ui.animate()` is false. A loop (Pip's breathing) must stop in `onDetachedFromWindow`.
7. **If it changes the mark,** re-run `tools/play-assets.sh` so the Store graphics match the app.
8. **Write the copy** with the rules in section 9.

## Sources

Material 3 notes, tone tables and links to the androidx token files, MDC docs and Android dynamic colour pages are in [`research.md`](research.md), section 4.
