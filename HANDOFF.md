# Vibe Halo Project Handoff

Updated: 2026-12-28
Current version: `0.7.3` (Windows); Android companion `0.7.3` (versionCode 13); macOS/Linux no longer published (last preview `0.6.3`).
Source directory: `C:\Tools\Clawd-island`

## 2026-12-28 — Plush orange angel icon

The desktop launchers, tray, READMEs and Android companion use the selected
plush orange angel (design 26). Keep the entire 32 px image in the tray.
The wings reach both edges. Android uses a simplified monochrome silhouette
for notifications and themed launchers, with separate launcher padding.

On Windows, 306 desktop tests passed and one platform test was skipped.
The unpacked build passed package verification. The EXE icon and the 16 px
and 32 px images from the packaged tray module were visually checked.
Electron returned 1x and 2x representations and the 2x pixels matched the
source. Android debug assembly and all 15 unit tests passed. AAPT2 showed
the color and monochrome assets in the APK. Live system tray and phone
launcher checks remain open. No release or installation was performed.

## 2026-12-27 — Android 0.7.3 published

The [stable release](https://github.com/DaliBerr/Vibe-Halo/releases/tag/v0.7.3)
now includes the original-key Android APK (versionCode 13), android-update.json
and updated SHA256SUMS.txt. The Windows tag still points to d3fa3eb. The Android
manifest records [source 76ee1d5](https://github.com/DaliBerr/Vibe-Halo/commit/76ee1d5d85dbe55e23b51016a7c6a7ee51e5d8cd).
[Mobile CI](https://github.com/DaliBerr/Vibe-Halo/actions/runs/52102340429)
passed. The local release build used the production Firebase client. All 15
release unit tests passed. Release lint reported zero errors and 25 warnings.
Desktop tests passed (305 with one platform skip).

Anonymous release discovery, the downloaded APK signature and all five checksum
entries were verified. The APK SHA-256 is
`fb8295cb0bdb8b5d5edb18f74def4c3cde12bd83d887d9eb56893159f1eafb8d`.
The Windows installer, blockmap, latest.yml, LICENSE and NOTICE.md retained
their asset IDs and digests. The 0.7.1 assets were unchanged.

An isolated Android 14 emulator ran the public 0.7.1 APK with the onboarding
completion flag seeded for test access and no paired computer. Devices found
0.7.3 over the public update feed, downloaded it and opened the Android
installer. The update preserved the first install timestamp. The new app
opened, and Devices → Settings reported 0.7.3 as current. The test emulator's
install permission was reset. Physical devices, retention of a live pairing
and push delivery after upgrade remain unverified.

## 2026-12-27 — Android companion navigation and paired computers

The Android home screens now use icon navigation with a pending count. Devices
shows paired computers first. The bell controls alerts per computer and the
expanded row shows the relay, permissions and a confirmed revoke action.
The plus icon pairs a computer. The gear opens phone naming, language,
notifications, startup, notification retention and app updates.

The UI displays active bindings, including offline computers. Local revocation
and a server-reported revocation remove the row immediately. The repository
still stores the revoked binding and handles pending cloud retries. Row state
is keyed by binding so a replacement pairing starts collapsed.

Android 14 emulator checks covered the three tabs, settings, Chinese light
and enlarged English dark layouts, mute, revoke confirmation, active and
replacement rows, local revoke followed by a fresh repository load, a relay
403, setup, history and updates. Of 31 checks, the update UI test initially
failed because it compared the simulated installed version to the build
constant. The UI now takes its version from the same manager that checks for
updates. The test passed on rerun with the original 0.6.6 replacement fixture.
The isolated emulator held the install permission for the duration of the
test run because changing it mid-run terminates instrumentation on Android 14.

The debug APK and both sets of 15 JVM tests passed. The release packaging
check preceded the update label fix. Debug lint reported zero errors and 24
warnings. Desktop tests passed (305 with one platform skip) and six protocol
tests passed. The preview uses the debug application ID. No version bump or
release. Physical-device acceptance, a live pairing cycle and real push
delivery remain unverified for this change.

## 2026-12-27 — Optional Android startup after reboot

The Android Devices page has a **Start on boot** switch. The Android boot
receiver is disabled by default. When enabled, it schedules one network-aware
task after the first unlock to restore Firebase token registration for paired
computers. The task shares the existing token maintenance and retry path.
Turning off the switch cancels pending boot maintenance. LAN discovery and
live LAN updates run while the app is open.

Debug and release builds and lint passed, as did 15 Android JVM tests, the
switch UI test, 305 desktop tests (one platform skip) and six protocol tests.
On an Android 14 Google APIs emulator with a PIN, the switch enabled the boot
receiver. After a real reboot and PIN unlock, the boot worker succeeded and
the app posted a synthetic completion sent through the public relay and FCM
while the launcher stayed in the foreground. Physical-phone testing is pending.

## 2026-12-05 — Desktop Codex question reminders follow their turn

The desktop monitor associates questions with the turn ID in the rollout.
A matching Stop hook, task completion or turn interruption closes that turn's
desktop reminders. History records the closure and any answers already received.
An early Stop also covers questions flushed to the log later. Hooks without a
turn ID rely on the ordered rollout termination record. The phone companion
continues tracking native async replies after the desktop reminder closes.

Local release checks passed on Windows: 305 desktop tests passed, one platform
test was skipped, and all six protocol tests passed. The NSIS build and packaged
updater verification passed. An isolated 0.7.3 packaged process displayed a
partially answered question, received a Stop through its shipped hook, showed
the completion notice, and then hid its native window. A delayed completion
left the next turn's question visible until that turn was interrupted. The
test used synthetic Codex records and an isolated profile.

The [Windows stable workflow](https://github.com/DaliBerr/Vibe-Halo/actions/runs/47458855916)
passed the installation and uninstallation checks and published
[0.7.3](https://github.com/DaliBerr/Vibe-Halo/releases/tag/v0.7.3) as Latest from
`d3fa3ebe77f268df718111b35b269300ea8ab961`. All six public downloads matched
their SHA-256 digests. The 103,371,463-byte installer's SHA-512 matched both
`latest.yml` and the update detected by the installed 0.7.2 updater in an
isolated profile.

## 2026-11-30 — Install downloaded Windows updates at sign-in

Official Windows builds now default to installing previously downloaded updates
when the app starts at sign-in. The switch is in General → App updates. The app
adds its sign-in argument to enabled startup entries that it owns. Electron's
Windows lookup needs a quoted executable path to read entries with spaces.

The first scheduled check matches the cached release against GitHub metadata.
An update downloaded during this launch waits until the next sign-in. A pending
approval or input request defers installation. The Windows helper runs from a
staged copy outside the installation folder. It confirms the handoff before the
app closes its services, then checks the cached SHA-512 and starts NSIS after
the app exits. It opens Vibe Halo again after the installer returns. An already
attempted version stays available for manual installation.

Windows 0.7.2 is the first release to include sign-in installation. Windows 0.7.1
users can choose **Restart and update** in the tray once the download completes.
After installing 0.7.2, sign-in installation is enabled by default.

GitHub published [Windows 0.7.2](https://github.com/DaliBerr/Vibe-Halo/releases/tag/v0.7.2)
from `ac345380db85a738a015d70b0e9ce10b518dbf7f`. The [stable release workflow](https://github.com/DaliBerr/Vibe-Halo/actions/runs/46377248841)
passed the NSIS installation and uninstallation checks. The installed 0.7.1
updater detected 0.7.2 on the public feed in an isolated read-only probe. All
six public assets matched the release digests, and the installer SHA-512 matched
`latest.yml`. The 103,371,012-byte installer SHA-256 is
`c7202bf99ba6b8a0cb3ad7ad2922d1bca9db47fe9725c27b8bf2c17b2bf01d02`.
Android release discovery still finds 0.7.1 (versionCode 12), and the existing
0.7.1 release assets matched their original IDs and digests. The public checks
are recorded in `.smoke/public-072/verification.json`.

303 Node tests passed with one existing platform skip. A stable-configured
Windows package passed `verify:package --expect-auto-update`, including the
compiled helper. A read-only probe identified the enabled entry under Program
Files, and tests cover migration without re-enabling disabled entries.

An isolated Windows NSIS fixture with its own product ID downloaded 1.0.1 from
a loopback update feed, started 1.0.0 with the Windows sign-in argument, then
installed and relaunched 1.0.1. Ordinary launch and pending requests deferred
installation. A deliberately modified installer was rejected after handoff,
reopening 1.0.0, and the next sign-in suppressed automatic retry. Evidence is in
`.smoke/windows-login-qa/verified.json`. Windows account sign-out/sign-in and
administrator elevation still need acceptance on a release installation.

## 2026-11-18 — Notification lifetime and conversation continuation (0.7.1)

The owner requested automatic notification-shade cleanup, default ten minutes
with a three-to-thirty-minute setting, and then authorized including removal of
the preceding completion notification when continuing the same conversation.

Android Devices now has a localized one-minute-step lifetime slider. All five
notification kinds and the phone-only summary have OS-managed timeouts. A
bounded one-shot local worker updates existing cards from their original receipt
time, paced to respect Android's notification-update rate limit; older cards are
migrated at app startup. It preserves original age, silence, grouping and durable
deduplication, and marks expired legacy cards before removing their summary.
Notifications can expire with the app process absent. The preference is local to
the phone and does not change history or approval/request validity.

Desktop reuses UserPromptSubmit, with SessionStart explicitly excluded, and
keeps a bounded in-memory index of completion/plan event IDs by client/session.
A subsequent prompt advances only matching earlier reminders to a signed expired
revision. Completed message content stays available and still presents as
completed/plan-ready in phone history. Unknown sessions, unsupported prompt
signals and a restarted desktop use the phone's local timeout as fallback.
Existing asynchronous Codex questions retain their separate preservation logic.

LAN synchronization clears the signed terminal event. Cloud pushes carry a
recipient-encrypted, PC-signed dismissal bound to the current pairing, relay
origin, event/revision and session epoch. The Android FCM callback verifies it
before removing that exact card and scheduling its usual read-only cache sync.
The relay skips withdrawals with missing/oversize encrypted envelopes and legacy
system-auto-display delivery; the phone verifies the signature before acting.
Withdrawal never creates a new visible alert. Existing protocol
schemas, database layout and approval decisions are unchanged.

Local verification:

- `npm ci`, `npm test`: 296 passed, one existing platform skip; protocol: six
  passed. New coverage includes exact client/session matching, next-turn
  isolation, plan/completion withdrawal, signed actions and SessionStart.
- Relay typecheck, 20 Worker-runtime tests and production-config dry run passed;
  tests verify terminal-revision outbox jobs, recipient-bound payloads and legacy
  suppression.
- Android debug/release builds, 15 JVM tests per variant and lint passed (zero
  errors; 37 debug / 38 release warnings). API 34 emulator: 23 notification,
  settings, appearance and cache tests passed in separate UI/background process
  invocations, including the final all-expired legacy-card case. The settings
  fixture waits for real background updates before aging synthetic cards, so it
  does not race the worker or Android's update quota.
- Local Windows unpacked 0.7.1 package verification and Electron packaged-code
  smoke passed, including DPAPI journal, exact-session clearing, signed
  withdrawal and SessionStart exclusion.

The native three-minute check also passed: after `am kill` (without force-stop),
the app process was absent and both the event and summary remained active. At
199 seconds after seeding, a system dump taken before restarting the app showed
zero matching cards. A separate replay invocation verified durable suppression
and restored the previous preference. The signed release APK successfully
over-installed the emulator's older 0.6.0/code 2 release with the original key.

Publication and independent verification:

- Source/tag: `1e3520af3a920fe392e286c490148c7106025e3c`, immutable `v0.7.1`.
  Mobile/relay CI `44409871291` and Windows stable release CI `44410800631`
  passed. The latter verified the unpacked app and an actual NSIS install and
  uninstall, including stable updater configuration.
- Production relay deployed as version
  `f2e9f79e-50ab-4903-abe0-04a95c1ef756`; `/healthz` returned protocol 1 with
  expected service/capacity. No database or protocol migration was needed.
- Published Windows 0.7.1 and Android 0.7.1/code 12 under the stable, Latest
  GitHub release. The APK and five-entry checksum file were uploaded before
  `android-update.json`; the Android additions preserved the new Windows asset
  IDs/digests. Every asset from the older v0.7.0 release is unchanged.
- Anonymous public discovery selected 0.7.1. Downloaded APK, installer,
  blockmap, `latest.yml`, update manifest and checksums agree with GitHub asset
  digests; Windows SHA-512 update metadata matches the downloaded installer.
  The downloaded APK passed independent signature verification.
- APK: 2,758,419 bytes; SHA-256
  `4dc3b481dc926199218cfba43e80e4593020c18918992028d60fdcabf73d701c`.
  Windows installer: 103,366,675 bytes; SHA-256
  `e60f2c25bef343c38481c49b2afcb5c36539ac2034e76e515ddef98d5b5fb545`.
- Local signed APK/manifest: `dist/companion-release-071/`; unpacked desktop:
  `dist/release-071-local/win-unpacked/`. Public downloads and verification:
  `.smoke/public-071/verification.json`; native timeout evidence:
  `.smoke/notification-071-native-*-proof.json` and the seed/replay logs.

Physical Xiaomi/watch presentation, real carrier/Doze FCM delivery and
real-client continuation acceptance remain owner/device acceptance after
updating both desktop and phone to 0.7.1. The phone's Devices → Check for updates
path now offers code 12; Devices → Auto-clear notifications sets the lifetime.

## 2026-11-13 — All-client Android notification appearance published

The owner requested the remaining 18 clients' notification icons and content
accent strips, using the previously listed desktop accent colors, followed by
direct Android publication. Android versionName remains `0.7.0`; versionCode
advances to `11`. Codex and Claude Code keep their approved colors. The remaining
clients use the shared registry's accent in light mode and its brighter inkDark
color in dark mode. The complete mapping and immutable artwork provenance are in
`apps/android/artwork/notification-clients.json`.

All 20 registered client IDs and their canonical preview names use the branded
collapsed, expanded and heads-up layouts. Metadata-only notifications also use
canonical display names. Unknown IDs and the app's own generic test notification
retain standard BigText notifications. Existing channels, grouping, read-only
intents, deduplication and phone/watch text extras are retained. The user reported
that the two earlier test notifications were collected into the Xiaomi 15's
"more notifications" section and manually moved them out; this update preserves
those system notification preferences.

The artwork includes monochrome LobeHub icons plus Codewhale and Reasonix's own
MIT-licensed logos. All three original icon licenses and updated attribution were
verified in the signed APK. Visual review caught a Microsoft/GitHub Copilot icon
mix-up before delivery; the final asset uses the existing GitHub Copilot glyph.

Verification:

- `npm test`: 294 passed, one existing Windows platform skip. Two new contract
  tests keep the Android client roster and palette aligned with the registry.
- Debug/test and minified release builds passed; all 13 JVM tests per variant
  passed. Final debug/release lint: zero errors, 36/37 warnings.
- API 34 emulator: all 16 appearance, notification safety and background-cache
  tests passed after correcting the Copilot icon. Native layout checks cover 480
  combinations of 20 clients, two appearances, three font sizes, two widths and
  compact/expanded views. Every icon was inflated and checked for visible pixels
  in its expected color; legacy-name and metadata-only paths cover all clients.
- Eighty native content previews were generated; the light/dark overview sheets
  were visually reviewed. Overview sheets are in
  `dist/companion-all-clients-070/previews/`.
- Manual mobile/relay CI `43327605564` passed both jobs on Android source
  `af927a5bdff95fdde67edaa821ced503d719f482`.

Published the original-key-signed APK and update metadata under the existing
stable, Latest `v0.7.0` release. Anonymous public discovery selected build 11 over
build 10; the downloaded APK, manifest, GitHub asset digests and all five checksum
entries agree. APK size: 2,742,035 bytes; SHA-256:
`7728faf90e29ab5962a268e981c34e704b55cb9bc275e9507781214a41c33302`.
The Windows installer, blockmap, `latest.yml`, LICENSE and NOTICE keep their
original asset IDs and digests, and the original tag was not moved. No desktop
build or relay deployment was made.

The phone app's Devices → Check for updates path now offers Android 0.7.0/build
11. Physical phone/watch rendering remains owner acceptance after installation.

## 2026-11-12 — Android notification appearance update published

The owner authorized publishing the notification appearance changes through the
phone app's updater. Android keeps versionName `0.7.0` and advances versionCode to
`10`, allowing the existing updater to offer it over the public code-9 build.
Published only the Android APK, `android-update.json` and their checksum entries
under the existing stable, Latest `v0.7.0` release, with dated Android release
notes. The manifest and release notes identify Android source
`9abf9cfc85288b7359769cc80c32d65890970f62`. The retained package, original release
certificate and production Firebase configuration were verified before upload.
Windows installer, blockmap, `latest.yml`, LICENSE and NOTICE retain their original
asset IDs and digests; the original Windows tag was not moved.

Verification: `npm test` passed 292 tests with one existing platform skip. The
local minified release build and all 13 release JVM tests passed; release lint
reported zero errors and 32 warnings. Manual mobile/relay workflow `43322407385`
passed both jobs on the exact Android source SHA, covering protocol, relay,
debug/release builds, debug JVM tests and lint. The notification appearance and
runtime verification from the preceding implementation task is recorded below.

Anonymous public discovery using the phone updater's stable-release scan rules
selected code 10, newer than the public code-9 installation. The publicly
downloaded manifest, APK and all five checksum entries match the GitHub asset
digests and local signed bytes. Public APK size: 2,699,920 bytes; SHA-256:
`1ae3776ffa359035e445acacd75f84cc2b2ffe8d3b8af67cc767d20ce32a911b`.
Local signed APK and metadata: `dist/companion-notification-release-070/`.

The owner can use Devices → Check for updates in the phone app, then download and
confirm installation. The visible version stays 0.7.0; its newer internal build
code makes it an available update. Physical phone/watch appearance remains owner
acceptance after installation. No desktop build or relay deployment was made.

## 2026-11-12 — Android Codex and Claude Code notification appearance

The owner requested teal Codex notifications and orange Claude Code notifications,
each with its own icon and a thin content accent strip. These clients now use
Android's decorated custom-content template for collapsed, expanded and heads-up
notifications. The content includes a 3dp strip and the matching LobeHub client
icon, adapted to Android vector paths; the system retains the outer card.
Light/dark accents are Codex `#087F82` / `#5AD9CC` and Claude Code `#B85C2F` /
`#FFAD82`. Other clients retain the standard BigText layout. Legacy encrypted
previews without an agent ID use the exact client display name for branding.

Collapsed content stays within 48dp. Above 1.3x font scale it shows the title,
with the preview available on expansion. Expanded content limits long previews
to six lines (four at large font sizes); opening the notification retains access
to the full message. Native title, body and big-text extras remain available for
accessibility and watch mirroring. Read-only intents, event channels, persistent
LAN/FCM deduplication and the silent phone-only summary are unchanged. The APK
includes the client icons' MIT license and updated attribution.

Verification:

- `npm test`: 292 passed, one existing Windows platform skip.
- Android debug/release JVM tests: all 13 passed per variant. Debug/test and
  minified release builds passed. Debug/release lint: zero errors, 31/32 warnings;
  one new warning concerns the normalized Codex vector path length.
- API 34 emulator: all 15 appearance, notification safety and background-cache
  tests passed. The layout test inflates both icons and checks 48 combinations
  across light/dark mode, 280/360dp widths, 1x/1.3x/2x fonts and compact/expanded
  content. It caught unsupported compact SVG arc flags before delivery; both
  icons now use Android-compatible vector paths. Native content previews were
  visually inspected for the icon, accent and text colors.
- Signed local replacement:
  `dist/companion-client-notifications/Vibe-Halo-Mobile-0.7.0-client-notifications.apk`.
  The public release certificate, package/version, production Firebase
  configuration, APK alignment and bundled icon license were verified. Size:
  2,699,920 bytes; SHA-256:
  `c0a7b290adb35def5a41b35af90bae5c10a651a74b14a29afde5d62dae79151c`.
  Eight native content previews are in the adjacent `previews/` folder.

The public Android version remains 0.7.0/code 9. This task does not publish a
release, deploy the relay or install on the owner's physical phone; OEM card
layout and watch appearance still require physical-device acceptance.

## 2026-11-11 — Android 0.7.0 published for watch notification testing

The owner authorized publishing the watch-notification fix as a phone update.
Android now uses versionName `0.7.0` and versionCode `9`, retaining its package,
release certificate, Firebase configuration and pairing data. Published as an
Android-only addition to the existing stable, Latest `v0.7.0` release:
APK, `android-update.json`, corresponding checksums and Android release notes.
The manifest and release notes identify Android source
`60bd3994c80d2f1b60705e5479447771857f4360`; the original desktop tag remains at
`1f2af315d9555352839815c6838f8dd5c2cb0877`.

Verification: nine local release/metadata/localization tests passed. The local
minified release build, all 13 release JVM tests and release lint passed (zero
errors, 31 warnings). The APK's original signing certificate, package/version,
Firebase configuration, alignment and notification-fix receiver were verified.
Manual mobile/relay workflow `43030804626` passed both jobs on the exact Android
source commit, covering protocol, relay, debug/release builds, JVM tests and lint.

Anonymous public API discovery selected Android 0.7.0 using the app's stable
release scan rules, with versionCode 9 newer than the installed code-8 builds.
The public APK, manifest and checksums were downloaded and checked against GitHub
asset digests and the local signed bytes; all five checksum entries match. APK
size is 2,691,426 bytes; SHA-256:
`d79132afd431b4948cad991e98ab2aab555adbd4c1c1d9f05576dff3abe99011`.
The existing Windows installer, blockmap, `latest.yml`, LICENSE and NOTICE retain
their original asset IDs and digests. No new tag, Windows build or relay
deployment was made.

The owner can use Devices → Check for updates in the phone app. Physical phone
installation, watch mirroring and vibration count remain owner acceptance after
updating; this publication did not install the update on the owner's phone.

## 2026-11-11 — Phone-only group summaries for duplicate watch cards

The owner reported two identical task cards on the watch and confirmed the phone
showed only one. A read-only check of the installed 0.7.0 desktop's encrypted
event journal and timing log found one matching Codex completion at
`2026-11-11T13:10:18.715Z` and one socket enqueue. The previous exact suggestion
filter remains installed. No conversation bodies, credentials or live device
configuration were changed by the check.

Android assigned event cards to a per-PC group without posting an explicit
summary. System/OEM summary mirroring is the working explanation for the
phone-one/watch-two symptom; it has not been captured on the physical bridge.
The app now owns a stable, generic summary per PC with `FLAG_LOCAL_ONLY`,
`GROUP_ALERT_CHILDREN` and only-alert-once behavior. Event cards remain mirrorable
and keep their persistent LAN/FCM deduplication. Summaries never copy task text or
add decision actions. An unexported dismissal receiver and notification-open
cleanup remove empty summaries; resolving events and unpairing also clean them
up. Cleanup excludes already-cleared markers to handle consecutive cancellations.
Unknown launch event IDs cannot create or evict dismissal markers.

The new grouped-event regression fails against the old publisher (zero explicit
summaries), rather than passing without exercising the changed behavior.
It waits for the summary and every child because OS notification publication is
asynchronous. Final verification:

- `npm test`: 292 passed, one existing Windows platform skip.
- Android debug/release JVM tests: 13 passed per variant. Debug/test and minified
  release builds passed; debug/release lint reported zero errors (30/31 warnings).
- Android 34 emulator: all 12 notification safety/background-cache tests passed,
  including five distinct grouped events, revision replay, dismissal, empty-group
  cleanup, two-PC isolation and unknown-ID rejection. Persistence seed and replay
  each passed in separate processes with an explicit force-stop between them.
- Signed local replacement APK:
  `dist/companion-watch-fix/Vibe-Halo-Mobile-0.6.7-watch-fix.apk`.
  The public signing certificate, package/version identity, production Firebase
  configuration and APK alignment were verified. SHA-256:
  `4c44c6be06f4b525ba11a1bf21b2ebc3568ea40b357d09a5c9b61169d2257cd3`.

Physical phone/watch behavior remains an acceptance gate:
Android's local-only flag is a bridge hint, and an emulator cannot prove that a
vendor's companion app honors it. This change requires only an updated Android
APK; the desktop, relay and existing pairing can stay in place. The initial fix
task did not bump versions, publish or install on physical devices; the authorized
Android 0.7.0 publication is recorded above.

## 2026-11-05 — Local build artifact cleanup

Old local Windows unpacked builds, earlier local installers and older Android
preview/test APKs were removed; the later directory cleanup used the Windows
Recycle Bin. Historical paths below
identify the artifacts used at the time; the removed binaries are no longer at
those paths. The 0.7.0 local Windows build remains in `dist/release-070-local/`,
and the 0.6.7 Android build remains in `dist/companion-release-067/`. Existing
smoke screenshots, logs and acceptance records were retained. Copies of old
Windows build configurations are in `.smoke/old-dist-build-metadata/`;
`dist/companion-preview/` retains its usage guide and checksum list, and
`dist/companion-update-066/` retains its update metadata and checksum list.
GitHub Releases provide published versions, but old local installers had different
hashes and should not be described as byte-identical to the published installers.

## 2026-11-05 — 0.7.0 release scope

0.7.0 ships the unified settings window, default clients and the Windows Claude
Code hook fix described below. Distribution is now Windows-only: the
cross-platform preview workflow was removed, the mobile companion workflow runs
only on manual dispatch, and `release.yml` (tag `v*`) is the only automatic
workflow. macOS/Linux platform code, local build scripts and builder targets are
kept in the source but are no longer built, tested in CI or published. READMEs
were rewritten as concise Windows-focused pages; the Android APK is unchanged.

Published the immutable `v0.7.0` tag on `1f2af315d9555352839815c6838f8dd5c2cb0877`.
Stable release workflow run `41937238102` passed (tests, update-enabled build,
silent install/uninstall) and published a Latest, non-draft, non-prerelease
release with the installer, blockmap, `latest.yml`, `SHA256SUMS.txt`, `LICENSE`
and `NOTICE.md`; the public `latest/download/latest.yml` reports 0.7.0. Release
notes were replaced with the Chinese 0.7.0 summary. A live 0.6.7 → 0.7.0
in-app update on the owner's machine has not been observed yet (the owner is
running a local 0.6.7 build, which has updates disabled; reinstall from the
release to rejoin the update channel).

## 2026-11-04 — Unified settings window and default clients (unreleased)

Added one foreground settings window (`src/settings-service.js`,
`src/settings-window-controller.js`, `src/settings-preload.js`,
`src/settings-renderer/`). It opens from tray **Settings…**, a tray click with
nothing pending (Windows/Linux), a second launch, and the first launch. Its
sidebar has **General**, **Recent events**, **Mobile companion** and the
clients the user chose to show. The old tray-opened history panel
(`history-window-controller.js`, `history-preload.js`, `history-renderer/`) and
the old companion window (`src/remote/settings-window.js`, its preload and
renderer) were removed; their logic now lives in `src/history-presenter.js` and
`src/remote/companion-actions.js` behind validated `settings:action` IPC. The
tray keeps status, Settings, recent events, mobile companion, the two global
quick switches, updates and quit; the latter two items open settings pages.

Only Codex, Claude Code and DeepSeek Harness default to enabled and shown.
`SettingsStore` stores a canonical `enabled` flag per integration (still
writing `disabledByUser = !enabled` for older builds) and per-client
preferences plus `visible` under `clients`. Migration keeps previously
installed integrations enabled and respects earlier user disables; startup
scans install only enabled, detected clients. The sidebar shows detected
clients whose `visible` flag is on; General lists every detected client with a
show/hide switch and hides undetected ones. Hiding never disables a client.
Client pages replace the technical integration details with a plain connection
status and Reconnect/Check again actions; Codex shows a dedicated "review
needed" state with Copy /hooks. Runtime gating is fail-open: the server passes
the request kind to `isApprovalEnabled(agentId, kind)`, and events from a
disabled client or feature are ignored after the hook got its no-decision
reply. Disabling a client or feature clears its pending reminders/completions.

Client icons are LobeHub Icons 1.95.1 (MIT, attribution in `NOTICE.md` and
`src/settings-renderer/icons/LICENSE.txt`) for 17 clients; CodeWhale, Pi and
Reasonix keep glyph badges because no reliable icon source was found. The
ZCode mark uses Z.ai's logo. Mono icons are tinted via CSS masks.

Windows Claude Code hook fix: Claude Code runs hook commands through Git Bash,
whose MSYS path conversion rewrote `cmd.exe /d /s /c` into drive paths. cmd.exe
then started interactively and read the hook's stdin JSON as commands, so no
Claude Code event ever reached Vibe Halo on Windows (this predates the settings
work; Codex uses its own PowerShell command and was unaffected). Claude Code now
uses `powershell.exe -NoProfile -NonInteractive -ExecutionPolicy Bypass -File
hooks/vibe-halo-hook.ps1 -Executable … -Script … -Agent … -Event …`, which only
uses `-` switches and double-quoted paths. Old cmd entries report
`legacy-windows-command` and are replaced by the next install/repair (startup
scans repair enabled clients). Verified through Git Bash against a sandbox
instance with `C:\Program Files` paths: the PermissionRequest was queued with
the correct tool and stdin/stdout passed intact. Other Windows clients keep
their existing cmd form; CodeBuddy may need the same change if it also uses
Git Bash (unverified).

Owner live check on 2026-11-05 (Windows, local 0.6.7 build with this fix,
Claude Code in the Claude desktop app): the old cmd entries were repaired on
startup, a Stop event showed the island completion notice, and an
AskUserQuestion three-option question was delivered as a Claude Code
PermissionRequest and appeared on the island (on the display of the source
window). Still open: answering it from the island end to end, and whether the
island entry is withdrawn when the question is answered natively first (it
stayed pending in this check).

Verification: `npm test` 293 tests (292 pass, the existing POSIX-only skip).
Sandbox-mode Electron smoke screenshots (isolated USERPROFILE, APPDATA, user
data and runtime directory) of General, Codex, Recent events list/detail and
Mobile companion showed the expected pages; the CI `--demo-history` screenshot
selectors still match. A real Windows dark-mode window showed working title-bar
overlay controls. Pending manual acceptance: live companion pairing from the
new page, live enable/disable against real client configurations, light-mode
review on a real window, DPI/multi-display placement, and macOS/Linux chrome.

## 2026-11-04 — 0.6.7 published

The owner accepted the DSH tests and authorized publication. Windows 0.6.7
includes the twentieth adapter, its managed plugin and parallel native/island
question answers. Android 0.6.7 uses versionCode 8 for the new question details
and exact answer encoding while retaining the existing application/signing
identity. macOS/Linux public previews remain at 0.6.3.

Pre-release audit found that the DSH late-reply test assumed an HTTP response
would arrive within two `setImmediate` callbacks. That assumption failed on
macOS arm64; the test now waits for delivery to the owning question service
before checking its result. This changes test synchronization only.

The profile installer now preserves unrelated top-level patches when DSH's
native YAML writer places them before the trailing managed comment, including
wrapped file URLs. Ambiguous edits to the owned row block repair/removal rather
than guessing ownership. Health checks accept equivalent LF/CRLF text assets.
Three regressions cover these configuration-protection cases.

Local release preflight passed: 282 desktop tests (281 pass, one existing
POSIX-only skip), all six protocol tests, normal and update-enabled Windows
package verification and an NSIS build. The Firebase-configured Android release
build and all 13 release JVM tests passed; release lint reported zero errors
and 31 warnings. The signed APK preserves the public 0.6.6 certificate, passes
v2/v3 verification and alignment, and reports package `com.vibe.halo.mobile`,
versionName 0.6.7, versionCode 8.

Published the immutable `v0.6.7` tag on source commit
`aec64f0ec509dcf1fa47a7174dba0d1dd1058340` as Latest, non-draft and
non-prerelease. Cross-platform CI `41816667788`, mobile/relay CI `41816667827`
and Windows stable-release CI `41817272621` all passed. The stable workflow
verified the updater-enabled package and a silent install/uninstall before
publishing. The original-key-signed Android APK and `android-update.json` were
then attached without replacing the Windows installer, blockmap, update
configuration or license assets.

All eight public assets were downloaded and verified against GitHub SHA-256
digests. All five checksum entries match; `latest.yml` SHA-512 and size match
the public NSIS installer. Android metadata matches the public APK, build code,
application ID and full tagged source commit. Public APK SHA-256:
`d63c72c51e922565278baf90d142eb6c8cf75be3a6cc5c1680745c688992ea36`.
Evidence remains untracked under `.smoke/published-067/` and
`.smoke/release-067-*`. Physical-phone DSH acceptance and macOS/Linux live DSH
acceptance remain unperformed; the existing public desktop previews stay at
0.6.3. Restart DSH after its managed plugin update.

## 2026-11-03 — DSH native and island questions in parallel

Fixed an integration regression: the question waterfall previously waited for
the island before calling the native answerer, hiding the native question while
the island was open. Both answerers now start immediately. The first structured
answer wins, and a separate UI AbortSignal withdraws the other side without
aborting the owning Turn. Native cancellation and the native timed deadline
remain authoritative. Closing, expiring or unloading the island leaves the
already-open native question usable. Unsupported forms still stay native.
The separate tool-approval waterfall is unchanged.

Verification for this correction:

- Desktop suite: **279 tests, 278 pass, one existing POSIX-only skip, zero
  failures**; protocol suite **6 pass**. Eight new regressions cover native-first,
  island-first, simultaneous answers, close, expiry, immediate answers, missing
  providers, Turn cancellation, native timeout, immutable events and unload.
- The installed DSH **0.2.1-rc.5** runtime/service smoke tests still pass,
  including timed pending projection, late-reply steering and the `never` gate.
- A dedicated live-model DSH Web session used the actual native DSH renderer and
  actual island renderer. Native answering after island expiry succeeded; with
  both UIs available, native-first returned the selected original label and
  removed the island request. Island-first returned its selected original label
  and removed the native question's option and submit buttons (renderer DOM and
  screenshots checked). All three model turns completed.
  Evidence: `.smoke/dsh-parallel-live/`; no real user session was answered.
- Windows local package built and verified at
  `.smoke/dsh-parallel-package/win-unpacked/` (removed in the 2026-11-05
  cleanup); at the time its unpacked plugin exactly matched source. The default
  output directory was busy with the owner's running app,
  so the build used this separate output directory. Version remains 0.6.6;
  there is no public release or installed stable-app replacement.
- The shared local DSH plugin asset was updated without rewriting either
  profile's settings. An already-running DSH must reload/restart to import it.
  The same owned unpacked plugin asset was updated in the running local build;
  reading it through the app's ASAR path confirms the fixed source, so restarting
  that build will not reinstall the previous plugin.
  macOS/Linux and physical-phone round trips were not repeated for this fix.

## 2026-11-03 — DeepSeek Harness integration

Added the twentieth adapter, DeepSeek Harness, and its independently implemented
Cordis plugin. The live island uses the owner's requested **DSH** abbreviation;
the integration list keeps the full client name. Public approval/question
waterfalls were checked against official source `8bd0733` and the existing
`dsh-windows-notification` / `dsh-notify-zeta` implementations. No third-party
plugin code or runtime dependencies were incorporated.

Supported paths include allow-once/reject; multi-question batches, single and
multiple selections, custom text and explicit skips; plan-review details; caller-
offered persistent grants; timed cancellation, official late-reply steering and
continued-question restoration from the public projection. Question/option IDs
are mapped locally back to exact original IDs/labels. Custom text is tagged to
avoid collisions with option IDs. The existing global FIFO, current-ID checks,
PC-local persistent-action policy, loopback authentication and native fallback
remain authoritative. Only successful committed turns generate completion
notifications; cancellations and failures are not advertised as successes.

Initialized DSH profiles under `DSH_HOME` / `~/.dsh` receive a managed YAML row
and a first-edit backup. Stable plugin assets live under
`~/.vibe-halo/integrations/deepseek-harness/`. Existing dependencies, model
configuration and third-party rows are preserved; separately owned overrides and
explicit disables block automatic installation. Removal only removes owned rows.
Restart DSH after installation/repair/removal. Both local desktop and web profiles
were installed and their original files backed up. The installed Vibe Halo
application was not replaced; the local build contains the new adapter.

Verification:

- Final desktop suite: **271 tests, 270 pass, one existing POSIX-only skip,
  zero failures**; protocol suite **6 pass**. Twelve DSH tests cover HTTP/FIFO,
  answer codecs, long plans, continued-question restoration, native fallback,
  expiry/unload, policy options, completion classification and profile ownership.
- Installed DSH **0.2.1-rc.5** libraries were loaded directly from the real
  installation. Real Cordis/Session/Approval/UserQuestion services passed allow,
  deny, batched/multiple/custom answers, timed expiry, durable pending projection,
  late-reply steering and the native `never` policy gate. These are composed
  runtime tests with synthetic requests, not model or OS sandbox acceptance.
- Live DSH Web used the installed runtime and a dedicated test session. The real
  model called `ask_user_question` with three questions; the actual island
  renderer submitted the second single choice, both multiple choices and Chinese
  custom text. The tool result preserved all three answers and the turn completed.
  Evidence: `.smoke/dsh-question-accepted/`.
- A second live-model session called `todo_write`. A test-only pre-tool listener
  required approval for that isolated session; the real island renderer allowed
  once, DSH audited `allowed-once`, the tool successfully created one completed
  todo, and the turn completed. The captured island header reads `DSH`.
  Evidence: `.smoke/dsh-live/approval-status.json` and `approval.png`.
- An earlier harmless `pwsh` echo test also received `allowed-once`, but DSH's
  own Windows sandbox then failed with `SetNamedSecurityInfoW` / Win32 5 while
  granting workspace access. No Windows ACL or DSH security setting was changed.
  This establishes approval delivery, not successful sandboxed shell execution.
- Windows `build:dir` and package-content verification passed with version 0.6.6
  and local auto-updates disabled. No version bump, tag, public release, relay
  deployment or installed-desktop replacement was performed.
- Android now preserves the DSH answer encoding, plan details and persistent-
  action gate. Debug assembly and all **13 JVM tests** passed. Android lint passed
  with zero errors and 30 warnings (`.smoke/dsh-final-android.log`); physical phone DSH round trips and
  macOS/Linux live tests remain unperformed. Existing installed companions need
  an updated APK for the new optional question fields; no APK was published.

Local logs, captures and synthetic acceptance helpers remain untracked in
`.smoke/`. DSH account credentials and real conversation contents were not copied
into the repository or test artifacts.

## 2026-11-01 — Android 0.6.6 in-app updater replacement

The owner explicitly requested in-app Android updates and replacement of the
existing 0.6.6 download without changing its visible version. Android versionName
stays 0.6.6 and versionCode advances from 6 to 7. The original signing identity
and application ID are retained. The existing `v0.6.6` tag and Windows release
assets must remain unchanged; the Android manifest and release notes identify
the newer Android source commit independently.

Devices now contains an App updates card with explicit check, download, cancel
and install actions. It scans up to 20 stable GitHub releases, skips desktop-only
and prerelease entries, and downloads only from bounded HTTPS GitHub endpoints.
GitHub asset digests, a new `android-update.json`, streamed SHA-256/size checks,
native APK package/version/min-SDK and current signing certificates must agree.
Packages are checked again before installation. Only a read-only URI under a
dedicated APK cache is granted to Android's installer. Initial source permission
and installation confirmation remain Android-controlled. Verified downloads
restore after process recreation, including source-permission changes that can
restart the app. Pairing credentials, companion traffic and decisions are not
used by the updater. `scripts/generate-android-update-metadata.js` and the release
guide cover future signed APK publication.

Local verification passed: desktop tests (258 pass, one existing Windows skip),
all 13 Android JVM tests, Firebase-configured debug/test and minified release
builds, both lint variants with zero errors, all six new updater instrumentation
tests and all 10 notification/background-cache regressions. The updater tests
exercise the final original-key signed APK, corrupt packages, wrong signers,
redirect boundaries, interrupted downloads and retry, cache restoration,
FileProvider scope, large text and actual system-installer confirmation.
Run the no-Activity notification suite in a fresh instrumentation process:
combining it after a MainActivity UI test retains the application's already
loaded repository and invalidates that synthetic fixture's startup assumption.

The final APK signature matches the existing public APK and its Firebase release
configuration, package, version and ZIP alignment checks passed. APK SHA-256:
`7d58343ad07fcff242a5d24f6ec46d7193287dbbd7899603b430aad2ad94b792`.
Published the replacement APK, `android-update.json` and updated checksums on the
existing `v0.6.6` release from Android source
`eba4f6e601d0f9e49dfd67356dc92fa43f2af47e`. Main mobile/relay CI `41294478005`
passed both jobs. Downloaded the public replacement and metadata again: their
GitHub digests, all five checksum entries, source/build/package fields, APK size
and original v2/v3 signing certificate agree. The signed release also upgraded
the emulator from versionCode 6 to 7 and launched successfully. All existing
Windows/license asset IDs and digests match the pre-replacement release; the
desktop tag still points to `f8edab1`. No Windows rebuild, tag movement, relay
deployment or physical-phone installation was performed.

Existing 0.6.6 users must install this replacement APK once to obtain the update
entry. Future checks/downloads happen in Devices → App updates. OEM-specific
source permission and real-phone network/installation remain owner acceptance
checks. The original 0.6.6 publication entry below records the superseded
versionCode 6 APK and its original checksum.

## 2026-11-01 — 0.6.6 Windows and Android publication

The owner authorized packaging and publishing both endpoints for combined
feature testing. Version 0.6.6 includes desktop implementation `8b13f45` and
Android implementation `c0f52cd`: a wider, click-through island shadow and
notification-triggered encrypted full-message caching. Android versionCode is 6;
the release retains its existing package ID, Firebase configuration and
original signing identity for an in-place upgrade preserving pairing.
The existing relay remains compatible and needs no redeployment. macOS/Linux
preview downloads stay at 0.6.3.

Local release checks passed: clean dependency installation; desktop tests
(257 pass, one existing Windows skip); all six protocol tests; normal and
update-enabled Windows package verification; NSIS installer and regenerated
final-byte update metadata; native-input island checks against the 0.6.6 packaged
resources; all 10 Android JVM tests; debug/test and minified release assembly;
debug/release lint with zero errors; and all 10 notification/background-cache
instrumentation tests on the API 34 emulator. APK signing, 16 KiB ZIP alignment,
package/version checks and intended release Firebase configuration passed.
The signing certificate matches the downloaded public 0.6.3 APK. The signed
0.6.6 APK also installed over the emulator's 0.6.0 release with `adb install -r`.
APK SHA-256: `9b404beb4be9f85fbb5b6d7807fa3064300f1ffb3d917b6ef00a923529e766d1`.

Published `v0.6.6` at `f8edab1`. Windows stable workflow `41291224365` passed
update-enabled packaging, final-byte metadata, silent install/uninstall and
publication. Main mobile/relay workflow `41291215375` passed both jobs. Redundant
same-commit branch checks were cancelled in favor of main checks.

Downloaded all seven public assets and verified their GitHub SHA-256 digests,
all four `SHA256SUMS.txt` entries, and the installer's SHA-512, size, version and
filename against `latest.yml`. The public APK equals the locally signed bytes;
its downloaded signature verifies with the original certificate. LICENSE and
NOTICE match the repository. GitHub Latest resolves to non-draft, non-prerelease
`v0.6.6`. Bilingual release notes and the labeled Android preview APK are attached
to the same release; desktop update metadata and blockmap were preserved when
adding Android's checksum. Installer SHA-256:
`36484057e7f72b98a333235be390773b77d8e4b722915b2779a4a39fc28a0595`.

Physical phone/watch FCM timing and OEM/Doze background scheduling still need
owner acceptance. No relay deployment or macOS/Linux preview publication was
performed. The owner's desktop and physical phone have not been replaced.

## 2026-11-01 — Wider island shadow and transparent-area mouse passthrough

The owner reported that the island's transparent margin blocked clicks on the
window underneath, then requested a wider shadow with click-through behavior.
The shadow now uses a 40 px outer blur (previously 28 px), with 16/40/48/40 px
top/right/bottom/left gutters. Compact content remains 300 x 52 DIP; expanded
content limits are preserved by adding the new gutters to the outer window and
including the renderer's computed padding in its measurements.

`src/island-mouse-passthrough.js` performs main-process hit testing against the
visible rounded island in DIP and switches `setIgnoreMouseEvents` only when the
hit state changes. Mouse movement is forwarded on Windows/macOS; a visible-only
50 ms cursor poll also recovers without forwarding (including Linux and an
elevated Windows foreground app). Resize/move events keep the hit region aligned
during bounds animation and display changes. Dragging retains mouse capture until
release; blur/hide clear capture, and hide/destroy stop polling. No renderer IPC
or approval/companion/protocol behavior was added or changed.

Verification: all desktop tests passed (257 pass, one existing Windows skip).
Five new regression tests cover rounded geometry, CSS/content-size agreement,
forwarded movement, cursor fallback/resize/display/hide/disposal, and drag capture.
Windows native-input checks on this machine passed with actual clicks on a
synthetic background window through eight compact/expanded shadow/corner points;
native expand, copy, collapse, drag-release, hidden-to-visible recovery and
non-focus-stealing initial display also passed. The local ignored harness and
dark/light captures are under `.smoke/island-click-through*`.
The Windows directory build and 0.6.5 package verification passed; the same
native-input checks also passed against its packaged `app.asar` resources.
macOS/Linux, additional DPI/multi-monitor configurations and elevated Windows
foreground apps remain physical-platform acceptance checks.

No version bump, public release or replacement of the owner's running desktop
is included. Use the new local build or a future desktop release for this change.

## 2026-11-01 — Android notification-triggered background message cache

The owner reported delayed phone message synchronization and requested syncing
the newest message when its notification arrives. Inspection confirmed that
`CompanionMessagingService` only decrypted/displayed a short preview, while full
event refresh ran only with the Activity started. `onStop` closed live sockets;
there was no notification-triggered detail fetch. Full encrypted event details
were already available from the existing relay events endpoint.

FCM handling now displays the notification first, then queues a unique one-time
WorkManager job for that PC/epoch/event/revision. Android 12+ uses expedited work
for high-priority FCM with ordinary-work fallback; older versions use ordinary
work. Jobs require connectivity and retry at most three times after the initial
attempt. They fetch only the corresponding event, paging if necessary, and verify
the existing binding, signature, recipient, summary, epoch and revision before
persisting full details in the encrypted cache. Work input contains only bounded
routing metadata; no body, preview, credential or remote-supplied URL is stored.

The worker shares the application's repository/mutex with the UI, preventing a
separate stale cache from overwriting newer events or revoked grants. Background
load preserves an already running foreground lifecycle. The job skips clock,
history and image queries, profile/push-token maintenance, discovery, socket
subscriptions and decision submission.
Background-cached events have no actionable clock; opening the app still refreshes
current status/authority. Existing notification deduplication remains in place.
Content-free `android_sync_queued/start/synced/retry/ignored` timing stages allow
follow-up measurement. The desktop, relay and protocol payloads are unchanged.

Verification: desktop tests passed (252 pass, one existing Windows skip), all six
protocol tests passed, and all 10 Android JVM tests passed. Debug APK, test APK and
minified unsigned release APK assembly plus debug/release lint passed (zero
errors; existing code/dependency notices remain). Android emulator tests passed:
four new cases cover the actual FCM callback -> WorkManager -> authenticated
paginated fetch -> verified encrypted cache -> fresh repository reload without
opening an Activity, newer terminal revisions and duplicate delivery, bad
signatures/wrong epochs/network errors/revocation, and foreground lifecycle/unknown
PC handling. The six existing notification safety tests also passed. The relay in
these tests is synthetic and loopback-only; no real pairing or user message data
is used.

No version bump, public APK release, relay deployment, desktop replacement or
phone installation is included. An updated Android APK is required to enable this
behavior on the owner's phone, with no re-pairing or desktop/relay update needed.
Real FCM receipt, expedited scheduling under Doze/HyperOS and phone/watch delivery
remain physical-device acceptance checks; emulator callback tests do not measure
those delivery delays.

## 2026-10-29 — 0.6.5 Windows release

The owner authorized publishing the verified notification delay fix as a stable
release. Version 0.6.5 includes implementation `52c0d4f` and version/documentation
updates only. Published `v0.6.5` at `aa34fe0`. Stable workflow `40947794871`
passed dependency install, desktop tests, update-enabled packaging, metadata
generation and silent install/uninstall checks. Implementation cross-platform
run `40947398172` and mobile/relay run `40947398098` also passed.
The implementation's local desktop suite passed (252 pass, one existing skip),
and all six protocol tests passed on the release version. The four real phone
samples and owner acceptance are documented below. Existing Android 0.6.3
remains compatible; no APK release or re-pairing is required for this fix.
No macOS/Linux preview tag is part of this Windows release.

Downloaded all six public release assets and checked their GitHub SHA-256
digests, the three SHA256SUMS entries, and the installer's SHA-512, size, version
and filename against `latest.yml`. GitHub Latest resolves to non-draft,
non-prerelease `v0.6.5`. Bilingual release notes explain the Windows fix and
continued Android 0.6.3 compatibility. Redundant same-code branch/main preview
runs were cancelled; the retained implementation checks and stable release
checks passed. The owner's installed desktop was not upgraded during this
publication task; the previously launched optimized diagnostic build remains
available, and normal stable installation/update is a separate step.

## 2026-10-29 — Notification timing and verified Windows delay fix

The owner reported roughly 5–10 seconds between seeing a Codex async question
and receiving its phone notification, and requested stage timing before tuning.
The diagnostic implementation adds bounded scalar timing records on desktop,
relay and Android, plus `scripts/analyze-notification-timing.js` and collection
instructions in `docs/REMOTE_SETUP.md`. It leaves all notification timers,
protocol payloads, approval behavior and database schemas unchanged. Logging is
fail-open and excludes question content, credentials and device identities.

Final desktop tests passed (252 pass, one existing skip); the three timing
tests include multiline Wrangler capture parsing. Relay typecheck and
20 tests passed. Android debug Kotlin compilation and unit tests passed. The
Windows directory build and 0.6.4 package verification passed. Android release
assembly and lint passed; the diagnostic APK in ignored
`dist/companion-timing/Vibe-Halo-Mobile-0.6.3-timing.apk` (removed in the
2026-11-05 cleanup) preserved the existing release certificate and
package/version identity for data-preserving replacement.
Relay production-config dry-run passed. After replacing the USB cable, the
owner's Xiaomi 15 connected and the signed APK installed successfully with
`adb install -r`, preserving pairing. The diagnostic relay was deployed as
`3004b322-c017-4492-8159-686b7d00794f` (prior version
`bec0dd7c-6823-43ea-a0d7-83ef3db5a121`), retaining production bindings, variables,
secrets and notification timers. No new stable tag or updater release was made.

Four real async questions were captured. The second exposed 15,547 ms between
desktop event-ready and publish-start. `IslandController.refresh` synchronously
rebuilds the tray, whose integration status refresh expires after 30 seconds;
Windows executable detection then spawned `where.exe` repeatedly on Electron's
main thread. A separate same-machine discovery benchmark took 17,686 ms.
Windows now directly enumerates current-directory/PATH entries and PATHEXT,
with a one-second shared directory listing cache, preserving application-path
fallbacks. The same discovery benchmark took 129 ms. Tests cover quoted and
case-insensitive PATH/PATHEXT, absent files, directories and invalid names.
POSIX discovery is unchanged.

After switching to `dist/timing-optimized/win-unpacked/Vibe Halo.exe` (removed
in the 2026-11-05 cleanup), samples 3/4 took 265/391 ms from source JSONL time to local socket submission. Their
relay event-stored-to-push-due intervals were 1,896/1,732 ms; FCM request durations
were 84/93 ms; Android receipt-to-result durations were 61/64 ms. The owner
confirmed sample 4 was noticeably faster. The relay's 1.5–2 second LAN-ack
grace remains unchanged. Raw captures and the report are in ignored `.smoke/`.
The optimized desktop remains running for testing; the installed stable desktop
and its next normal startup are still 0.6.4 without this fix until a new release.

Source JSONL time is not Codex UI render time, FCM acceptance is not device
receipt, and Android notify-return time is not banner/watch appearance.
Cross-host clocks differ (some Android times precede relay acceptance), so the
figures above are strictly same-host intervals, not measured network latency.
Wrangler WebSocket logs may only flush on socket closure; see setup notes.

## 2026-10-29 — 0.6.4 Windows desktop publication

The owner authorized a new desktop release to test async Codex notifications on
the phone. Version 0.6.4 contains the verified async reminder implementation
below and version/documentation updates only. Published `v0.6.4` at commit
`cca1ff6` through the existing Windows stable update channel. Android remains 0.6.3, with no APK rebuild,
relay deployment or re-pairing. macOS/Linux preview links remain at 0.6.3.

Local release checks passed: `npm ci`; desktop tests (248 passed, one existing
Windows skip); all six protocol tests; normal package verification; stable
update-enabled package verification; NSIS installer generation plus regenerated
blockmap, `latest.yml` and SHA-256 checksums. Both directory builds use the
unchanged locked dependencies. Stable workflow `40932094994` passed, including
update configuration checks and silent install/uninstall verification. The
underlying feature's cross-platform run `40931155996` and mobile/relay run
`40931156021` also passed. Redundant same-commit feature checks and the release
commit's duplicate main preview run were cancelled; no preview tag was created.

Downloaded and verified all six public stable assets against GitHub SHA-256
digests, all three SHA256SUMS entries, and the installer's SHA-512/size against
`latest.yml`. GitHub Latest resolves to `v0.6.4`, non-draft and non-prerelease.
Published LICENSE and NOTICE text match the tagged source (normalizing the
Windows checkout's LICENSE line endings). Bilingual release notes link Android
0.6.3 and explain that only Windows desktop needs updating.

The owner's installed desktop was left unchanged so the owner can exercise its
update flow. Physical phone/watch background delivery remains owner acceptance
after updating the desktop.

## 2026-10-29 — Codex async questions and phone notifications

The owner requested phone notifications for Codex mid-turn questions. The
read-only session monitor now recognizes `request_user_input_async`, its `title`
and string-option schema, and the immediate `accepted: true` acknowledgement.
The acknowledgement does not resolve a question. Exact user-role
`send_user_message_question_reply` records resolve questions by file, call ID
and question index; multi-question requests wait for every answer. Parsing,
question/option display and answer lengths are bounded. Truncated forms cannot
be marked answered from only the displayed subset. Malformed replies, unrelated
messages and other sessions cannot resolve the pending request.

Async reminders survive Stop and unrelated UserPromptSubmit hooks. The monitor
is scanned before lifecycle cleanup so replies already written to disk are
handled first. Sync reminders retain their existing cleanup rules. Desktop and
phone delivery are tracked independently: desktop reminders may be disabled,
and phone dismissal does not cause re-delivery on the next scan. Phone input
events use the existing encrypted notification/detail protocol with no answer
authority. Async events use the remaining recovery window (at most 30 minutes)
instead of the ordinary two-minute mobile input expiry. Timeout is recorded as
expired, not answered.

Verification:

- Desktop tests: 248 passed, one existing Windows platform skip. New coverage
  includes ack-before-answer, partial/multi-question replies, wrong identities,
  incomplete JSONL, recovery without flashing answered history, bounded forms,
  expiry, independent local/phone delivery and preserved FIFO entries.
- Protocol tests: all six passed. The remote integration test decrypts the
  actual notification preview and event detail, exercises cloud event.upsert
  publication and revision deduplication, and verifies resolution while desktop
  reminders are disabled. It uses synthetic identities and an in-memory socket.
- Read-only replay of nine real local async requests from October 22, 25 and 26
  detected all nine and matched all nine replies; no phone notifications were
  sent and no conversation text was saved to the repository.
- Windows directory packaging and packaged-resource verification passed at
  `dist/codex-async-input/win-unpacked` (removed in the 2026-11-05 cleanup).
  All four changed production modules matched the ASAR contents; the packaged
  monitor passed a synthetic mobile-only request/ack/reply smoke check.

No Android update, relay deployment, protocol migration or re-pairing is needed.
Hook commands/trust are unchanged. This is a source change only: no version
bump, tag, public release or installed-desktop replacement. Real phone/watch
background push, notification removal and installed-client acceptance remain
pending after updating the desktop; encrypted payload tests and historical
replay do not substitute for physical-device delivery.

## 2026-10-22 — 0.6.3 desktop and Android publication

The owner authorized publishing desktop and Android together. Published
`v0.6.3` (Windows stable plus original-key Android APK) and `preview-0.6.3`
(seven desktop preview packages), both at verified release commit `c10773b`.
This includes the chat-title fix and revised phone status layout described below.
Android versionCode is 5; the minified APK retains the original signing
certificate and production Firebase configuration. Windows follows the existing
stable update channel; macOS/Linux follow the existing preview channel.

Release-branch cross-platform run `39757433340` and mobile/relay run
`39757433335` passed before merging the exact commit. Stable publication run
`39758317600` and preview publication run `39758316821` passed. Redundant feature
and main checks were cancelled to free runners; the verified release-branch and
tag runs were retained. Windows CI verified update configuration and performed
a silent install/uninstall before publication.

Local release checks passed: `npm ci`; desktop tests (239 passed, one existing
Windows skip); all six protocol tests; normal and update-enabled package
verification; NSIS plus regenerated blockmap/update metadata. The production
Firebase Android release build and lint passed (zero errors, 27 existing
warnings). The signed APK passed original-certificate comparison against the
public 0.6.2 APK, package/version checks and ZIP alignment. Its intended Firebase
values, default relay origin, LICENSE, NOTICE and third-party notices were
verified in the artifact. The preceding 17 emulator UI regressions and final
four-case header/card rerun are recorded in the implementation entry below.

Public verification matched all four stable checksum entries and seven preview
checksum entries to GitHub asset digests. The downloaded stable installer matches
SHA-256/SHA-512/update metadata; the downloaded APK equals the locally signed
artifact. Published LICENSE/NOTICE match source, GitHub Latest resolves to
`v0.6.3`, and preview remains a prerelease without update metadata. Bilingual
stable notes explain the title fix, status layout and two-endpoint upgrade.

Update both desktop and Android to 0.6.3. No relay redeployment, database
migration or re-pairing is required; previously synced titles are not backfilled.
The installed desktop and physical phone remain for the owner to upgrade.
Physical phone fonts, background delivery and watch behavior remain device
acceptance checks.

## 2026-10-22 — Codex chat titles and phone record status layout

Codex completion titles previously came only from the transcript's initial
`session_meta`, which can lack the Desktop chat name. The project-directory
fallback then exposed generated workspace folder names as record titles. Stop
hooks now prefer an explicit payload title, then the exact session's latest
nonempty `thread_name` in the bounded (2 MiB tail) local `session_index.jsonl`,
then transcript metadata. Other clients do not read the Codex index. Missing,
malformed or unreadable indexes retain the existing fail-open fallback. Named
plans also retain their chat title; localization no longer overwrites an explicit
title when `cwd` is absent. Hook commands and approval trust are unchanged.

Phone details now lead with the actual title, without the generic Record details
heading or Title and type card. Per the owner's revised layout, the compact
rounded status badge replaces the completion category text directly below the
title. List cards show a matching colored dot and short status label: green for
completion/allowed/answered, red for explicit failure/rejection/disconnection,
amber for pending/timeout, and neutral for closed/native handling. Completion
cards use Task as their category so an explicitly failed record is not described
as a successful completion. Explicit `failed`/`error` history outcomes are shown
as failures; assistant prose is never used to guess success or failure. Existing
Stop events still mean the client finished its turn, not independently verified
task success. No network schema or decision authority changes are involved.

Existing synced event titles are not backfilled: their stored DTOs do not retain
the source session ID needed for a reliable rename. New records require the
updated desktop; the new layout requires the updated Android app. The relay does
not need redeployment, and pairing can be retained. This is a source change only:
no version bump, tag, public release, installed desktop replacement or physical
phone update.

Verification:

- Desktop: 239 passed, one existing Windows platform skip; protocol: 6 passed.
  The title regression covers newest exact-session matching, renames, malformed
  and partial lines, bounded reads, missing files, other-client isolation,
  localization, mobile records and encrypted notification previews. An existing
  config-discovery test now isolates executable detection from host-installed
  clients; its first run otherwise selected the local Copilot executable.
- Windows directory packaging and packaged-resource verification passed under
  `dist/history-title/win-unpacked` (removed in the 2026-11-05 cleanup); its
  unpacked hook independently resolved the owner-referenced chat's expected
  title from the real local index.
- Android: 9 JVM tests and all 17 selected history/setup/rich-content emulator
  cases passed. The four new header/card cases cover badge placement below the
  title, status semantics, list markers, and English dark mode at 200% font size.
  All four were rerun successfully after the final short-English-label polish.
  Debug/test APKs and the minified unsigned release APK built; debug/release lint
  finished with zero errors and the existing 26/27 warnings respectively.
  App-window screenshots avoid an unrelated emulator System UI ANR overlay;
  final header/list screenshots are retained under ignored `.smoke/`.

Physical phone appearance, vendor fonts and an installed two-endpoint upgrade
remain owner acceptance checks; emulator results do not replace those checks.

## 2026-10-21 — 0.6.2 relay rollout and publication

The owner authorized production deployment and desktop/Android publication for
physical watch acceptance. The relay was deployed to the existing production
Worker as version `bec0dd7c-6823-43ea-a0d7-83ef3db5a121`; existing D1/DO resources,
secrets, bindings and registration limits were retained, with no schema migration.
The preceding Worker version was `62b2944b-c2a1-4a5f-bc2c-132fec41c68b`.

Production checks passed for health, signed synthetic PC/mobile pairing,
`data-v1` preference negotiation, invalid-delivery rejection, authenticated WSS,
event replay deduplication and LAN acknowledgement. No real phone push token was
used. The synthetic binding and PC were revoked afterward; the first test cleanup
attempt hit the expected loss of mobile authority after binding revocation and
was completed separately. This check does not prove physical FCM/watch delivery.

Desktop and Android versions are 0.6.2; Android versionCode is 4. The minified
release APK includes the existing Firebase project configuration and retains the
0.6.1 signing certificate. Signature, package/version and ZIP alignment checks
passed. Local desktop tests passed (236 plus one platform skip), protocol tests
passed (6), relay runtime tests passed (19), TypeScript/dry-run packaging passed,
and Windows stable directory-package/update configuration verification passed.
Android release build and lint passed (zero errors, 27 warnings); prior notification
emulator regressions are recorded below.

Published `v0.6.2` (Windows stable plus original-key Android APK) and
`preview-0.6.2` (seven desktop preview packages), both at release commit `80e491d`.
Stable workflow `39684465823`, preview workflow `39684465694` and main mobile
checks `39684456828` passed. Redundant branch/main desktop checks and branch mobile
checks for the same commit were cancelled to free runners; tag and main mobile
checks were retained. Windows CI verified packaged resources and a silent
install/uninstall. Public stable assets were downloaded and checked against
SHA-256/SHA-512/update metadata; the APK matches the locally signed artifact,
LICENSE/NOTICE match source, and GitHub latest resolves to `v0.6.2`. All seven
preview checksums match their GitHub asset digests. Existing installed desktop
and physical phone were left for the owner to upgrade.

Users must update both desktop and Android, then open Android online once so it
advertises the new delivery mode. Existing pairing can be retained. Physical
background FCM, LAN/cloud overlap, watch vibration count and readable previews
remain owner acceptance checks after upgrading.

## 2026-10-21 — Suggestion filtering, shared notification deduplication and previews

The owner's repeated watch alerts correlated with a normal Codex completion
followed by a separate `{"suggestion": ...}` completion in the local encrypted
journal. Exact single-field suggestion string/null responses are now excluded
before completion delivery and session-reminder clearing. The filter is Codex-only;
prose, fenced examples and multi-field JSON remain visible. A genuine result with
the identical one-field shape cannot be distinguished with the available hook
metadata and is also filtered. No hook command/trust changes are needed.

Updated Android clients advertise `data-v1` delivery on opening online. The relay
then uses high-priority data-only FCM, so both cloud and LAN pass through one
synchronized notification publisher and persistent event deduplication. Revisions,
retries, dismissal and process restart cannot create a second alert for a retained
event marker. Legacy auto-display cards are recognized; old clients keep their
previous push contract. Up to 1,000 markers are retained with individual eviction.

Phone/watch titles identify the client. Short task/project, tool-operation and
question previews use recipient-encrypted, signed envelopes with a separate
signature purpose and exact event/binding metadata checks. Common inline credential
patterns are masked; previews are not plaintext in relay storage or FCM. LAN
derives previews from verified encrypted details. Both paths retain private,
read-only notifications and existing PC decision authority.

Verification on Windows and the local Android emulator:

- Desktop suite: 236 passed, one existing Windows platform skip; protocol: 6 passed.
- Relay: 19 runtime tests passed, including capability negotiation, data-only
  payloads, bounded ciphertext, recipient isolation, event replay and LAN ack;
  TypeScript check and dry-run Worker packaging passed.
- Android: JVM tests passed; debug/test and minified unsigned release APKs built;
  debug/release lint reported zero errors (26/27 warnings).
- All 6 NotificationSafetyTest cases passed on the emulator, including concurrent
  delivery, revision/dismissal replay, legacy Firebase cards, preview text and
  binding/signature/event validation. NotificationPersistenceTest passed in two
  separate processes with an explicit force-stop between seed and replay.
- Windows directory build and packaged-resource verification passed under
  `dist/notification-preview/win-unpacked` (removed in the 2026-11-05 cleanup).

Source changes only: no version bump, public release, production relay deployment,
installed desktop replacement, or phone update. Rollout needs the compatible relay,
desktop and APK, followed by opening the phone app online once. No database migration
or re-pairing is needed. Production background FCM, physical phone/watch vibration
count and vendor background restrictions remain owner/device acceptance gates;
emulator tests do not establish those delivery guarantees. Already in-flight legacy
auto-display pushes cannot be intercepted by the new app-level deduplication.

## 2026-10-12 — 0.6.1 release and owner acceptance

The owner accepted phone Markdown/image viewing using the supplied Windows
directory build and original-key-signed 0.6.0 test APK, then authorized a new
public release. This is practical acceptance of that test setup; separate
production LAN/cloud-path coverage, Xiaomi background delivery and non-Windows
real-client checks are not implied by it.

Published Windows stable and three-platform preview 0.6.1 plus the original-key
Android companion (versionCode 3). Both endpoints need this update for image
sync. Existing records are not backfilled. No relay redeployment is needed.
Local release checks passed: npm ci; desktop 233 passed / one Windows platform
skip; all 6 protocol tests; normal and update-enabled package verification;
Windows NSIS plus regenerated blockmap/update metadata; Firebase-configured
minified Android release and lint. The 0.6.1 APK has the same SHA-256 signing
certificate as the prior 0.6.0 companion and passed alignment/version checks.
Used separate Windows output directories because the owner's accepted test build
remains running.

Both immutable tags point to release commit
`fa90655ef4d865036b898e1bad2f38030b2cba88`. Cross-platform and companion checks
passed on the release branch and main. Stable run `38259801192` passed update
configuration and silent install/uninstall checks, then published
[v0.6.1](https://github.com/DaliBerr/Vibe-Halo/releases/tag/v0.6.1) as non-draft,
non-prerelease Latest. The original-key APK, bilingual notes and mobile checksum
were attached without changing the desktop installer, blockmap or latest.yml.
Preview run `38259800932` published
[preview-0.6.1](https://github.com/DaliBerr/Vibe-Halo/releases/tag/preview-0.6.1)
with Windows x64, macOS arm64/x64 DMG/ZIP and Linux x64 AppImage/deb.

Public verification matched all four stable and seven preview checksum entries
to GitHub asset digests. Downloaded the stable installer and checked its SHA-256,
SHA-512 and size against the published manifest/update metadata; downloaded the
APK and confirmed it equals the locally signed bytes. Downloaded LICENSE/NOTICE
matched source text (checkout line-ending differences normalized). The previous
public 0.6.0 APK signing certificate also matches 0.6.1. Preview has no update
metadata and remains a pre-release; Latest still resolves to stable v0.6.1.

## 2026-10-12 — Phone Markdown, Codex cards and encrypted image snapshots

Android record bodies now render CommonMark plus tables and strikethrough with
native Compose text (no WebView or HTML execution). Inline/fenced code, lists,
headings, quotes and links are styled; local-file links retain readable labels.
Standalone Codex inbox, code-comment, archive, created-thread, automation and
follow-up directives become read-only cards. Fenced/inline examples stay literal.
Fixed Markdown links at the start of a completion being mistaken for JSON.

New completion/plan records capture up to four explicitly linked project-local
raster images. The PC rejects URL/UNC/out-of-project references and symlink
escapes, bounds source size/pixels, then snapshots a 480-pixel preview and a
2048-pixel / 256 KiB maximum static full view. safeStorage-encrypted snapshots
survive source removal and PC restart within the 24-hour / 16 MiB cache bounds.
Existing authenticated query transports carry signed/encrypted 24 KiB chunks;
record ownership, current local scope and event epoch are checked, and the phone
validates chunk metadata, final hash, MIME and dimensions before decoding.
Android uses an 8 MiB memory cache and supports tap-to-open, pinch/pan,
double-tap, zoom/reset buttons and retry placeholders. This task explicitly does
not backfill old records, fetch remote images or change approval authority.

Verification on Windows / Android API 34 emulator:

- Desktop: 233 passed, one existing Windows platform skip; protocol: all 6 passed.
- Android: all 9 JVM tests passed; debug/test and minified unsigned release APKs
  built, debug/release lint completed with zero errors (26/27 warnings).
- 13 UI/history/onboarding instrumentation cases passed. The separate real
  Electron-to-Android encrypted snapshot test passed through CompanionRepository,
  including deleted originals and wrong digest/epoch rejection. The final rerun
  of all three rich-content UI cases and the transfer case also passed.
- Native Electron PNG/JPEG decode, resize and compression smoke passed; Windows
  directory packaging and package verification passed. CommonMark/image-size
  runtime dependencies and Android generated notices are included.
- Visually inspected Chinese Markdown/Codex cards, preview/full-image views,
  and dark/large-text fallback screenshots in ignored `.smoke/rich-*.png`.
  Android ICU rejects unescaped closing braces in patterns accepted by the JVM;
  fixed that compatibility issue after emulator testing exposed it.

`scripts/media-image-smoke.cjs` and the opt-in local-only
`scripts/mobile-media-smoke-host.cjs` / `MediaTransferTest` make the image checks
repeatable; commands and bounds are documented in REMOTE_SETUP/REMOTE_PROTOCOL.
The local endpoint exercises the encrypted cloud-query shape, not production
Worker delivery. Physical-phone gestures/network acceptance, deployed cloud/LAN
image delivery and non-Windows desktop codecs remain unverified. Both desktop
and Android must be updated for images; no relay deployment, version bump,
release signing, release tag or public release was performed.

## 2026-09-18 — Relay capacity and resilience

Owner requested 100 active PC admission slots, maximum 2 phones per PC, within
Free-tier constraints. This changes the existing Worker, not the desktop/Android
release. The 100 setting counts registered active identities, not concurrent
foreground throughput. Notification-first light usage is the intended envelope;
200 phones polling every 30 seconds all day exceed Workers Free by themselves.
See REMOTE_SETUP for account-wide limits, budgeting assumptions and operator gates.
No paid plan, Load Balancer or cross-account quota workaround is introduced.

Retain PC-keyed hibernating DO shards. Replace duplicate device sockets, cap each
shard at PC + 2 phones, jitter session renewal to 60–75 minutes while retaining DB
revocation checks, avoid identical replay writes and idle 10-minute alarm loops.
Drain 4 push jobs with concurrency 2; retain bounded jittered retries and cap
terminal outbox rows. Edge guards run before DB auth; persistent limits stop
writing once exhausted. 429/503 responses carry Retry-After. Add content-free
operational error codes and sampled traces. Additive migration 0004 indexes hot
D1 authentication/capacity paths without changing identities, grants or bindings.

Local coverage includes 100-PC admission/racing final slot, 2-phone cap and slot
reuse, longer-session revocation, duplicate socket replacement, idle/deadline
alarms, bounded push batches and exhausted counters, plus existing cryptographic
and cross-PC isolation tests. All 18 relay runtime tests passed, as did typecheck,
dry-run packaging and the desktop suite (227 passed, 1 platform skip).

Production Worker `vibe-halo-relay` now runs version
`62b2944b-c2a1-4a5f-bc2c-132fec41c68b` with MAX_PCS=100 and
MAX_BINDINGS_PER_PC=2. Exported the existing D1 database to an ignored local backup
before applying additive migration 0004. Retained the relay origin, secrets,
namespace and database. Public synthetic acceptance verified enrollment, two-phone
binding, rejection of a third phone, capacity reuse after revocation, jittered
session TTL and an authenticated WSS ping/pong. The synthetic PC was revoked;
post-checks show 1 real active PC, no over-limit PC bindings, and both new indexes.
Private backup and synthetic test files remain ignored, not in the repository.

No desktop/Android binary rebuild or release tag is necessary for this server-only
change; verification used local runtime tests plus the deployed public endpoint.
The prior Worker version is `4a586e89-fd8b-4c55-b266-27f8d1f21747`; rollback also
restores its older admission settings. Added indexes are compatible with old code.
Account-wide usage remains workload-dependent; neither synthetic acceptance nor
admission tests establish a measured 100-device production throughput SLA.

## 2026-09-18 — 0.6.0 published

The owner explicitly requested a version bump, public README simplification,
CI/CD and publication, superseding the earlier local-only delivery restriction.
Desktop and Android version names are now 0.6.0; Android versionCode advances to 2
and retains the existing release signing identity and application ID. No protocol
version, device identity, pairing or history migration is introduced by this bump.

The bilingual public READMEs are shortened to downloads, features, quick start,
development entry points and license attribution. Detailed material lives in
`docs/GUIDE.md` and `docs/GUIDE.zh-CN.md`; companion setup now describes the actual
default relay behavior. Windows uses the stable release workflow; macOS/Linux
remain previews, and the original-key-signed Android APK is labeled preview.
Xiaomi background locking, vendor battery/autostart behavior and lock-screen
phone/watch delivery still require physical-device acceptance. CI does not
replace those checks. The owner has authorized publication with these boundaries.

Candidate CI exposed macOS runner hostnames longer than the 48-character device
name limit. Corrected the rename test to expect the bounded system name; production
name handling already enforced the limit.

Published immutable `v0.6.0` and `preview-0.6.0` at code commit
`7c50485d043fd5ae5f1893df0129a77ce29ed80e`, after fast-forwarding main.

- Local checks: 227 desktop tests passed, 1 Windows platform skip; all 6 protocol
  tests passed. Normal and update-enabled Windows package verification and NSIS
  build passed. Android release build/lint and retained-key signing passed;
  versionCode 2 / versionName 0.6.0 installed over the emulator app and launched.
- Candidate [cross-platform CI](https://github.com/DaliBerr/Vibe-Halo/actions/runs/35352925218)
  and [mobile/relay CI](https://github.com/DaliBerr/Vibe-Halo/actions/runs/35352937291) passed.
  Initial macOS test failures were corrected before tagging; obsolete runs were cancelled.
- [Windows stable publication](https://github.com/DaliBerr/Vibe-Halo/actions/runs/35353720548)
  and [preview publication](https://github.com/DaliBerr/Vibe-Halo/actions/runs/35353719738) passed.
  Main's repeated [cross-platform](https://github.com/DaliBerr/Vibe-Halo/actions/runs/35353715335)
  and [mobile](https://github.com/DaliBerr/Vibe-Halo/actions/runs/35353715343) checks also passed.
- [Stable release](https://github.com/DaliBerr/Vibe-Halo/releases/tag/v0.6.0) is Latest,
  public and non-prerelease. It includes the installer, blockmap, latest.yml,
  licenses, signed Android APK and checksums. The public Windows installer was
  downloaded and its SHA-256, SHA-512, version and size matched published metadata.
- [Cross-platform preview](https://github.com/DaliBerr/Vibe-Halo/releases/tag/preview-0.6.0)
  contains 7 installers/archives; all 7 published checksum entries match GitHub's
  asset digests. It has no stable updater metadata.
- Android APK SHA-256: `e09b18980973734e3063a36254d904cbcce35ae6e050231fef140c4a92995339`.
  Its certificate SHA-256 remains
  `4771d9bec52ebed7895873037cb67e97d369c52572f7bb45e4441117106d3106`.
  No signing secrets or service-account files were committed or published.

This post-publication record is documentation-only and does not change the tagged
application. Remaining physical-device checks are listed above; no new relay
migration or deployment was needed for this release.

## 2026-09-18 — Synced-event history parsing and pairing-first wizard

Fixed the real-phone report of protocol JSON in recent-event history. Android's
optString had stringified the nested summary object, and plain completion/plan
toolInputText was skipped. History now uses a typed HistoryView for both synced
events and computer records, accepts only actual text fields, parses known tool
arguments/question arrays, and shows title/type, source, content and result cards.
Legacy and cached records are normalized on read without clearing data. Unknown
structures and missing answers have explicit fallback labels; a resolved request
does not imply approval or an answer. Active approval review remains unchanged.

Replaced the scrolling setup checklist with a persisted one-step-at-a-time wizard:
pairing, notifications, recent-app locking, battery settings. Pairing is embedded
with fixed action controls, required before first entry, and verified pairing /
notifications advance automatically. Other steps can be deferred. Existing paired
upgrades still enter the app directly; reopening setup does not revoke that access.
Notification checks include permission, global enablement and primary channels;
resume refreshes standard battery optimization/background restriction signals.
OEM lock/autostart/power policy remains unverified, never inferred from visiting
settings or the old manual-confirm flags. Removed manual completion controls.

User explicitly selected no additional permissions: recents uses the user's
gesture/navigation key; black instructions are in-app, and system pages get a
standard Toast with OS-controlled styling. Battery setup opens application details,
not Xiaomi's hidden powerkeeper activity. No accessibility/overlay permission,
relay API, migration, desktop binary or production configuration change is needed.

Verification: root 227 tests (226 passed, existing Windows POSIX skip), Android
debug/release builds and lint, 13 instrumentation tests including the real nested
event envelope, legacy data, question arrays, missing/malformed content, lifecycle
refresh, upgrade gate and small-screen navigation. Screenshots and logs are in
.smoke/history-wizard-* and .smoke/wizard-*. Signed release installed over the
existing emulator application using the original certificate (SHA-256 starts
4771d9bec52ebed7). No phone/device data reset or remote CI/CD was performed.
Physical Xiaomi 15 settings/toast behavior and locked-phone/watch notification
delivery remain user acceptance. Continue on codex/mobile-foundation; the wider
companion acceptance gates still block merging this branch to main or publishing.

## 2026-09-17 — Device names, first-run setup and readable Android history

Implemented the user-approved plan on codex/mobile-foundation. Device display
names follow system names by default (installed PC: RETARD), support local rename
and reset, and sync signed monotonic profiles without modifying identity keys,
pairing transcripts or existing grants. Android migrates the old Android default
to the system name; existing custom names persist. Queued profile changes survive
offline operation and restart. Desktop/phone peer lists verify the pinned sender
key before using profile metadata. Pairing screens can show the latest profile.

Android first launch now shows four separate setup steps: notifications, locking
in recent apps, battery/background settings and pairing. The first three can be
deferred; one completed pairing is needed to enter the application. Existing
active bindings bypass this first-run gate on upgrade; Devices reopens setup.
Xiaomi/HyperOS settings have intent fallbacks and explicitly manual confirmation
for states the OS cannot report. No background-residency guarantee is made.

Replaced slogans with functional labels, reused desktop Halo artwork for launcher
and in-app branding, added adaptive/monochrome notification icons, and collapsed
device connection details. History separates 24-hour synced events from computer
history. Cards show content, client, PC, project/session context, result and time;
details show questions/answers or bounded excerpts instead of JSON. Optional
history viewVersion 2 preserves old client response shapes; Android converts valid
legacy responses and falls back to summaries for malformed/truncated text. Active
decision and persistent-scope review requirements remain unchanged.

Deployed additive D1 migration 0003 and Worker version
4a586e89-fd8b-4c55-b266-27f8d1f21747 at the existing relay. No credentials, bindings,
limits or notification routing fields changed. Local verification: root 227 tests
(226 pass, existing Windows POSIX skip), relay typecheck plus 11 tests, Firebase
debug/release builds and lint, Android setup/history/layout/notification tests,
and public CompanionFlowTest including bidirectional rename, immutable pairing,
readable encrypted history, cloud/LAN decisions and revocation. UI screenshots
cover Chinese/English, large text and the signed release's light/dark setup.
Desktop packaged approval smoke and real settings-window rename/reset passed;
the installed desktop and signed APK deliverables were updated without CI/CD.

Two environment findings were resolved during acceptance. Emulator DNS timed out
despite IP connectivity; restarting Small_Phone with explicit 1.1.1.1/8.8.8.8 DNS
restored the successful public flow. The release emulator also contained a binary,
invalid-UTF-8 companion cache last modified 2026-09-16 18:20 UTC, before this task.
Its encrypted bytes were preserved in .smoke/release-cache-inspect and the exact
emulator file was renamed with a corrupt-20260916-preserved suffix. No physical
phone data was touched. Added a non-destructive load-error/retry screen so invalid
saved data cannot leave the new initial-loading gate spinning indefinitely.

Evidence logs/screenshots use .smoke/device-ui-*, .smoke/setup-*,
.smoke/history-zh.png and .smoke/release-setup-*.png. Synthetic cloud PCs were
revoked, the bridge was stopped, and test forwards were removed. Actual installed
PC pc_16d9239a-dd96-4093-bb58-3af861b11c04 and its active phone binding remain;
the user's enabled control preference is preserved. Physical Xiaomi 15 device-name,
HyperOS settings and locked-phone/watch delivery remain user acceptance. No tag,
store release, remote CI/CD or main merge: the wider companion acceptance gates
below still apply.

## 2026-09-17 — Input-reminder display and single-language notifications

User report: the Codex three-choice test in task 01a0af32-3e83-7260-8fc1-135ed47b9a3d
reached phone/watch but was not seen on the PC island. Installed logs show the
request was detected and input-request-compact was queued at 11:48:37 UTC, then
resolved at 11:50:26. Those historical logs record requested UI state, not proof
of physical visibility or the display used at that moment.

Found and fixed a reproducible mixed-DPI placement error: native Windows window
rectangles are physical pixels, while Electron display rectangles are DIP. A local
real-window test on the 100% + 150% display arrangement selected the wrong monitor
with the old calculation, and the source monitor after screenToDipRect conversion.
Compact input text and expanded three-choice read-only rows both rendered, with
zero renderer errors. Codex answers still belong in the original Codex interface.

Cloud FCM previously concatenated Chinese and English and grouped input/approvals
under one generic message. Now the authenticated phone preference includes an
optional validated zh-CN/en-US locale; language changes queue a persisted preference
and sync online, including when following the system language. The previous enabled
preference is preserved, and revisions stay monotonic. Legacy clients without a
synced locale receive Chinese until upgraded. Foreground and background copy now
distinguishes approval, in-app answer, original-client input/choice, plan and completion.
Notifications still contain only short classification text and the same six routing
fields, with no command/question contents, decision actions or inline replies.

Verification: root 224 tests (223 pass, existing Windows POSIX skip); relay type
check and 10 tests; Firebase debug/release builds and lint; dedicated release APK
signature verification; Android NotificationSafetyTest 2 tests; opt-in real-FCM
setup and language-sync tests. Actual background SDK notifications (ID 0) received
English "Choice or answer needed" after en-US sync, then Chinese "任务已完成" after
zh-CN sync. Physical watch mirroring is still for the user to verify after updating.

Worker version 139d683d-f449-4afc-90d7-fd18e2080d6a deployed at the existing origin.
No schema migration or credential rotation. Windows package and local approval
smoke passed; the installed desktop matches the fixed build. Signed APK and Windows
installer were refreshed in `dist/companion-preview/`; those binaries were
removed in the 2026-11-05 cleanup. Synthetic public root/bridge are
cleaned up after the check; actual user bindings are preserved. No remote CI/CD or
release tag; the wider companion acceptance gates below still apply.

## 2026-09-17 — Automatic companion connection; separate service administration

The user explicitly replaced controlled PC enrollment with default automatic
connection, removed administrator codes from the application, and requested local
verification without remote CI/CD. This supersedes the default-off/enrollment-code
product choices in the historical entry below; remote control still defaults off.

- Desktop startup asynchronously registers a signed device identity against the
  default relay, without blocking local Hooks on a network request. Failed initial
  registration retries with backoff and the same persisted identity. An explicit
  disable survives restart, and a late registration response cannot re-enable it.
- Desktop onboarding has no relay-address or enrollment-code inputs. Android selects
  the same default service; only the phone pairing code and matching fingerprints
  are needed. Self-hosted Android origin is under an optional setting; desktop
  first setup accepts VIBE_HALO_RELAY_ORIGIN. Existing origins/grants are preserved.
- Service operations stay in services/relay/scripts/admin.mjs, outside app packages:
  status, open-registration, close-registration, revoke-pc. No public admin endpoint
  or operator credentials were added. Public registration retains rate limiting,
  a transactional active-PC cap, identity-conflict checks and revoked-device denial.
- Migration 0002_self_service_registration.sql applied to the existing isolated D1.
  Worker version 55b66a15-35ec-4508-aecc-149d60baabff deployed at the existing public
  origin. FCM configuration and resource limits remain unchanged. This is a direct
  deployment needed for local public-service tests, not a CI/CD workflow run.
- Local root suite: 223 tests, 222 passed and the existing Windows POSIX skip.
  Relay type check and 10 runtime tests pass, including two distinct PCs racing
  for the last capacity slot, idempotent retry at capacity, closure and revocation.
- Updated Firebase Android debug and minified release builds/lint pass; release APK
  signed using the existing dedicated key and installed in the API 34 emulator.
  CompanionFlowTest passes against the public relay after code-free PC enrollment:
  fingerprint pairing, encrypted cloud decision, pinned LAN fallback, exact forms,
  timeout clock and revocation. Requests/waiters are synthetic, not real coding UI.
- Packaged Windows whitelist and local approval smoke pass. Real Electron/safeStorage
  UI test connects automatically, shows no admission/address inputs, has no renderer
  errors or horizontal overflow, keeps control off, and persists disable/re-enable.
  The installed desktop was updated in place; its local encrypted state confirms
  enrolled=true, enabled=true, controlEnabled=false with the expected relay.
- Signed Android onboarding visually verified: pairing-code field only by default,
  optional self-hosted settings collapsed. A transient emulator System UI ANR was
  dismissed using the earlier Android Studio task guidance; app UI recovered.
- Both synthetic public PC roots were revoked, and bridge/ADB forwards were stopped.
  The actual installed desktop identity is preserved. Updated deliverables were
  placed in `dist/companion-preview/`. The 2026-11-05 cleanup removed the
  binaries; the usage instructions and hashes remain there.

No remote CI/CD, store upload or release tag was requested or run. Physical phone,
watch/cellular and real-client acceptance from the earlier task remain open; the
larger companion branch is not merged as a production-accepted feature.

## 2026-09-16 — Android companion implementation and local acceptance

Baseline: `ee3338dee7e0e15711cae55eb6a49ced84a6567d` on main; implementation branch
`codex/mobile-foundation`. The accepted v1.0 implementation plan was based on an
older upstream revision; existing local changes were preserved. Separate M1 fixes
are `a844c84` and `dcf2776`. Desktop version remains 0.5.9; no release/tag is implied.

Implemented: independent PC settings/identity/grants/journal/LAN service, shared
strict decision gate and protocol crypto, Worker/D1/hibernating SQLite DO relay,
controlled enrollment, pairing, scoped revocation, bounded FCM outbox, Android
Compose UI and Keystore identity, pinned LAN/cloud routing, encrypted approvals,
forms, receipts, reminders, original read-only history, English/Chinese UI and
notification-only Android integration. Scope changes require re-pairing. Node
Hooks keep their original loopback listener and 120/130/150-second relationship.

Operational and security documentation is consolidated in
[REMOTE_SETUP.md](docs/REMOTE_SETUP.md), [REMOTE_PROTOCOL.md](docs/REMOTE_PROTOCOL.md)
and [REMOTE_DECISIONS.md](docs/REMOTE_DECISIONS.md), rather than duplicate status
files. New independent CI builds/lints Android and checks the relay/shared protocol.

Verified locally on Windows with Node 24.14.0, Electron 41.10.2, Studio 2025.2.1,
JBR 21.0.8 and the API 34 Small_Phone emulator:

- Root `npm test`: 219 tests, 218 passed, one existing POSIX-only Windows skip.
- `npm run test:protocol`: 6 passed, generated validators current.
- Relay TypeScript check and Vitest: 8 passed in local workerd/D1/DO. Dry-run
  deploy bundle succeeds. Test workerd compatibility is capped at 2026-08-22 by
  its bundled runtime; deployment compatibility remains 2026-09-16.
- Android debug/instrumentation and minified unsigned release builds plus both
  lint variants pass. R8 9.1.43 handles Kotlin 2.4 metadata; older AGP's synchronous
  resource-provider warnings and two compatible deprecated FCM token API warnings
  do not fail the build. Gradle distribution checksum is pinned.
- Emulator instrumentation verifies Node-to-Kotlin-to-Node JWS/JWE Unicode round
  trip, key reuse, tamper rejection and identical canonical pairing transcripts.
- Full emulator flow verifies PC/phone fingerprint confirmation, cloud allow,
  wrong LAN certificate rejection, LAN deny after disconnecting PC cloud WSS,
  LAN WSS event hint, closed-answer rejection, valid single/multi-select/Unicode
  form delivery through the actual registry codec, receipts and binding revocation.
  The requests and waiter are synthetic; this is not a real coding-client UI run.
- NotificationManager instrumentation checks no actions/RemoteInput/full-screen
  intent, immutable detail navigation, tag/revision deduplication, terminal cleanup
  and forged action metadata rejection. Tests wait for asynchronous system publish
  and cancellation instead of assuming notify() is an immediate display receipt.
- Compose instrumentation checks all 12 action buttons remain scroll-accessible
  at a short 320×420 layout with 200% text, and unbound context remains disabled.
- Windows package whitelist verifies all new runtime modules; isolated packaged
  startup, synthetic local approval and bounded quit pass. Packaged companion
  imports, real Windows safeStorage encryption, sandbox preload and settings
  rendering pass with no renderer error or horizontal overflow. Android English
  home and PC Chinese settings were visually inspected.
- Maintainer enrollment-code script ran against local D1 without printing its
  code. A candidate-source scan matched none of the actual local test peppers or
  token encryption key; ignored runtime/config/signing files remain excluded.

M0/M1 local foundations are verified. M2–M5 have local protocol/emulator and real
public foreground/background transport evidence. Sustained M3 CPU/hibernation,
real-client M4 and physical M5/M6 acceptance remain open. M7 builds/docs/local
regressions are prepared; **the whole feature is not declared production accepted**.
The user restored Cloudflare login and supplied Firebase project `vibe-halo`
Android configuration and a matching service-account JSON in Downloads. A debug
Android app `com.vibe.halo.mobile.debug` was additionally registered in that same
project through Firebase's Management API, preserving the user's release app
`com.vibe.halo.mobile`. No paid plan, store upload or desktop release tag was made.

Public relay: `https://vibe-halo-relay.z1593316231.workers.dev`, deployed version
`ccac0b0e-bb24-41cd-941a-0ae8c459f111`. New isolated D1 database
`912b3b29-35b1-46f8-93df-64b013315e22` has migration `0001_identity.sql`; existing
account projects were not changed. Production config is the ignored sibling
`services/relay/wrangler.production.jsonc`, while the committed template remains
unconfigured. Three independent relay secrets and three FCM service fields were
provisioned as Worker secrets; FCM is enabled. Relay secret recovery is Windows
user-DPAPI encrypted at
`C:\Users\15933\.vibe-halo\companion-deployment\relay-secrets.dpapi.json`
(an earlier ignored `.smoke` copy is retained). Service credentials remain in
the user's original Downloads JSON and Worker secrets, never Git or APKs.

The API 34 emulator passed `CompanionFlowTest` against this real HTTPS Worker:
controlled PC enrollment, fingerprint pairing, cloud approval and encrypted
receipt, followed by forwarded pinned LAN decisions/forms after PC cloud
disconnect, and revocation. `/healthz` returned 200. The public test PC was then
root-revoked with the admin script; remote D1 reports zero active PCs and zero
active bindings. The synthetic host and its current ADB forwarding were removed.
This is real public foreground transport, but still a synthetic client waiter,
not a cellular phone, real multicast discovery or long-run free-tier metrics.

Real FCM background delivery was then observed on API 34 after instrumentation
exited and the app returned to Home. D1 contains an encrypted active push token;
the system showed a Firebase auto-displayed notification (`id=0`, event tag,
`approvals` channel, PRIVATE visibility). Its visible generic bilingual body has
no approval/reply action; tapping opened the correct encrypted event detail.
Evidence includes ignored `.smoke/fcm-background.png` and the target-app system
notification record. This is actual Google delivery, not the mock provider test.

The dedicated signed/R8 release APK was also installed as `com.vibe.halo.mobile`
and paired through its actual UI, comparing the displayed fingerprint before PC
confirmation. Release FCM delivery was observed while the display was Dozing,
and again with `cmd deviceidle force-idle deep` reporting IDLE. An approximately
one-minute-old notification opened with about 64 seconds remaining instead of
restarting at 120; tapping Deny produced exactly one PC `deny` result. A later
20-minute-old notification opened read-only with disabled decision buttons and
the original PC timeout/native fallback. After explicit package force-stop,
no notification appeared for a new event during a 50-second observation window;
no phone decision was submitted. The app was reopened and forced idle removed.
The earlier `am kill` was combined with Doze, so independent OS reclamation is
still not claimed. Final cleanup again reports zero active PC domains and
bindings; the synthetic server and known test forwards are stopped. Target
phone/watch/cellular behavior and sustained production budget measurements remain
open.

That delayed-open test found stale cached event time restarting the apparent
120-second countdown. Fixed with nonce-bound encrypted/signed `clock.read`,
PC epoch validation, a five-second sample RTT bound and a 60-second monotonic
clock lease. Time cannot move backwards within an epoch; foreground refresh now
uses current PC time even for an old cached event. Four Android unit tests and
the updated public emulator flow (deliberate delayed first fetch) pass. A fifth
desktop protocol test checks read scope, skew-tolerant clock challenge and wrong
request-ID rejection. Actual decision deadlines still belong to the PC. Terminal
notification reconciliation also cancels Firebase's auto-display ID, verified
alongside the app's foreground notification ID in instrumentation.

Local test deliverables were collected in ignored `dist/companion-preview/`:
the Firebase-configured debug APK, minified release APK, Windows x64 NSIS
companion preview and SHA-256 checksums. The 2026-11-05 cleanup removed the
binaries and retained the checksum list and guide. The installable
`Vibe-Halo-Mobile-0.1.0.apk` used the release Firebase app and a dedicated RSA-3072 signing key, with verified APK
v2/v3 signatures. Key and DPAPI-encrypted password are retained outside temporary
files at `C:\Users\15933\.vibe-halo\android-signing\`; preserve them for updates.
Certificate SHA-256 is
`4771d9bec52ebed7895873037cb67e97d369c52572f7bb45e4441117106d3106`.
No debug signing key is used for the release. CI initializes the current Android
SDK explicitly and avoids the removed legacy `tools` package.

Cross-platform packaging at `40097ce` passed Windows, macOS ARM64/x64 and Linux,
including each platform's packaged startup smoke. The first Ubuntu XWayland UI
smoke exited without enough diagnostics; rerun `35108422568` passed all compact,
expanded, plan/history screenshots and the approval-click flow. PNGs and log
artifacts are now retained, and the expanded island/history detail PNGs were
visually inspected. The initial failure remains unexplained rather than being
represented as a proven production rendering fix. A later Intel macOS run
`35108605727` demonstrated that fixed-delay smoke exit can destroy the history
IPC before a slow renderer loads. Smoke jobs now await all capture/action work,
retry empty/unloaded frames and fail after a bounded timeout. Four regression
tests cover delayed completion, task failure, timeout and empty-frame retries.
Production approval deadlines and ordinary quit behavior are unchanged.

Cross-platform CI `35109995360` and mobile CI `35109995336` at `9a1280c` both pass.
Clock/FCM changes at `020e8f8` also pass cross-platform CI `35112663455` and mobile
CI `35112663377`. The final Android UI follow-up `3f586b3` explicitly labels
expired/ended records and does not imply that every terminal record lost context.
Final source `3f586b3` passes cross-platform CI
`https://github.com/DaliBerr/Vibe-Halo/actions/runs/35115775577` and mobile CI
`https://github.com/DaliBerr/Vibe-Halo/actions/runs/35115775735`. The final signed
APK includes the matching release Firebase app ID, clock challenge and explicit
terminal-state strings (verified in packaged DEX). SHA-256 of the installable
release APK is `96fe6dc4a3ec09a4b6d81e24972c19395d90508503159987ddb61c5608707acd`;
the full binary checksum list and Chinese physical-test guide are in ignored
`dist/companion-preview/`. The corresponding local binaries were removed in
the 2026-11-05 cleanup. Subsequent handoff-only commits did not change binaries.
The branch remains pushed but unmerged while the plan's real-client/physical
acceptance and production budget gates remain open; no tag or app-store release
was created.
Android CI passes relay/protocol checks plus debug, instrumentation
APK and R8 release builds and both lint variants on Ubuntu. The cloud CI builds
the instrumentation APK; actual instrumentation execution is the local emulator
evidence above.

### T01–T68 classification (2026-09-16)

“Pass” below is limited to the stated local evidence. “Unverified” explicitly
retains physical, production-service or real-client portions; a mock provider
response is never counted as FCM/watch delivery. No item is silently omitted.

| ID | Status | Evidence / remaining boundary |
| --- | --- | --- |
| T01 | Pass | Root regressions and isolated packaged Windows local approval/quit. |
| T02 | Pass | 19-adapter registry/codec fixtures; existing verification levels preserved. |
| T03 | Pass | Non-head intent rejected without changing either waiter. |
| T04 | Pass | Encrypted LAN/cloud gateway duplicate executes once; shared receipt cache. |
| T05 | Unverified | First-winner store/gateway races pass; simultaneous taps on two physical phones not run. |
| T06 | Pass | Local-first/remote-first fixture cannot resolve the next request. |
| T07 | Unverified | Native-first disconnect regression passes; no new live ZCode UI session was exercised. |
| T08 | Pass | Absolute expiry checked before delayed timer callback. |
| T09 | Pass | Stale epoch rejected; restored journal pending records expire. |
| T10 | Pass | Strict closed forms/unknown options/duplicate multi-values; emulator valid and invalid form round trip. |
| T11 | Pass | OpenCode once/reject codecs and full-scope persistent gate; Claude suggestion codec fixtures. |
| T12 | Pass | Registry and remote fixtures keep Codex input/passive integrations read-only. |
| T13 | Pass | No close/background decision call; foreground sockets close and local actionable clocks invalidate. |
| T14 | Unverified | Shutdown tests and packaged normal quit pass; real updater installation during network loss not rerun. |
| T15 | Pass | Observer/write error and lost receipt tests retain honest unknown/accepted semantics and idempotency. |
| T16 | Pass | Atomic concurrent claim, consumed code rejection, expired grant and bounded rate checks. |
| T17 | Pass | Pre-PC-confirmation phone cannot authenticate to business APIs; emulator checks waiting confirmation. |
| T18 | Pass | Pinned key/signature/transcript checks and tamper tests; names are not authority. |
| T19 | Pass | Cross-PC domain API denial and per-binding encrypted history authorization. |
| T20 | Pass | Unbound PC access rejected by relay and final PC decision gate. |
| T21 | Pass | Role/route allowlists and default-denied persistent grant tests; no remote management endpoint. |
| T22 | Pass | Wrong keys/purposes/headers/ciphertext plus stale digest/PC/epoch/revision fixtures. |
| T23 | Pass | Same decision ID with changed plaintext/ciphertext conflicts; stale signed intents rejected. |
| T24 | Pass | Revoked WSS session rechecked; revoked binding cannot reuse old token/cache. |
| T25 | Unverified | Local revocation closes emulator LAN access; delayed cloud revocation of a physically offline PC still needs field testing. |
| T26 | Pass | Concurrent nonce consumes once; fresh challenge/session and same persisted PC grant retry paths. |
| T27 | Pass | Refuses unavailable/basic_text storage; damaged credentials are not overwritten. Windows DPAPI exercised. |
| T28 | Pass | Candidate-source secret scan, package whitelist and APK asset/manifest review; only synthetic test traffic. |
| T29 | Pass | Shared schema/tree/UTF-8 limits and oversized Worker enrollment body rejection. |
| T30 | Pass | Role-checked PC WSS publishing and phone signature trust; unsupported stream operations reject. |
| T31 | Unverified | Emulator forwarded pinned HTTPS/WSS succeeds; actual Wi-Fi multicast discovery not a forwarded-loopback test. |
| T32 | Unverified | Real public FCM auto-display verified on a background API 34 emulator; target phone/lock-screen Wi-Fi acceptance remains separate. |
| T33 | Unverified | Public relay foreground path passes; still requires configured FCM and cellular phone. |
| T34 | Unverified | Cloud fallback and wrong TLS rejection exercised; AP isolation/mDNS blocking/OS LAN denial need real network tests. |
| T35 | Unverified | Endpoint-bound sessions and monotonic cache implemented; physical IP/IPv6/network-switch matrix pending. |
| T36 | Pass | Actual TLS client rejects a wrong PC SPKI; LAN uses separate signed session, never cloud bearer. |
| T37 | Pass | Emulator LAN read/decision/form works after the PC cloud stream is deliberately disconnected; no offline wake claim. |
| T38 | Unverified | SQLite persistence/hibernation APIs compile and local DO tests pass; public cold reconstruction/hibernation measurement pending. |
| T39 | Unverified | Bounded retries/capacity failures tested locally; actual free-plan quota exhaustion not induced. |
| T40 | Pass | Mock HTTP v1 429/503/UNREGISTERED, encrypted token revision handling and bounded maintenance paths; delivery unverified. |
| T41 | Unverified | Local dedup/ACK and both foreground/FCM notification-ID cleanup verified; delayed duplicate FCM versus LAN race matrix remains pending. |
| T42 | Pass | Terminal revision suppresses old foreground reminder; stale detail cannot regain authority. Background SDK display remains best effort. |
| T43 | Unverified | Signed emulator APK receives during forced deep idle; explicit force-stop suppresses new display for 50 seconds with no decision. Independent OS reclamation and physical-device matrix remain pending. |
| T44 | Unverified | Signed release opens a 20-minute-old notification read-only; delayed cached-event countdown fixed with fresh PC clock challenge. Physical cold-start/new-intent lifecycle matrix pending. |
| T45 | Unverified | Permission/channel checks implemented; actual DND, denied permission and unreachable provider matrix pending. |
| T46 | Unverified | No-GMS physical environment unavailable; UI distinguishes unconfigured Firebase from foreground capability. |
| T47 | Unverified | No physical target watch/companion forwarding settings available. |
| T48 | Unverified | Short generic Chinese/English templates and Unicode crypto pass; actual watch truncation/emoji pending. |
| T49 | Pass | NotificationManager inspection plus manifest/intent code checks: no decision/reply action or unprotected decision receiver. |
| T50 | Unverified | Matching release/debug Firebase apps verified and real debug delivery works; deliberate project/package mismatch matrix not exercised. |
| T51 | Pass | Main projects Stop/input events before local busy/UI gates; original desktop priority tests pass. |
| T52 | Pass | Queue watermark/revision fixtures and bounded staged snapshot reconciliation; emulator reconnect succeeds. |
| T53 | Pass | Bounded encrypted journal/cache and receipt capacity/expiry fixtures; old pending records do not revive. |
| T54 | Pass | 2 PCs × 3 phones in D1/DO fixtures with selected-binding revocation and separate PC authority. |
| T55 | Pass | Desktop, shared protocol, Worker Vitest and Android instrumentation run independently. |
| T56 | Pass | Windows/macOS ARM64/x64/Linux packaging and isolated startup passed CI; local Windows NSIS and Android debug/release builds pass. Physical desktop/client acceptance is separate. |
| T57 | Unverified | Real device signature/FCM service-auth and first push succeed; sustained CPU/DO billing and quota budget measurement remain pending. |
| T58 | Unverified | Local and public D1 migrations/deployments pass; rollback with live records not performed. |
| T59 | Pass | Controlled enrollment idempotency/reused code/active-PC cap and malformed-body rejection. |
| T60 | Pass | Device/session role and signed challenge device/origin/purpose tampering rejected. |
| T61 | Unverified | 15-minute auth renewal and separate FCM identity implemented; real background expiry plus delivery pending. |
| T62 | Unverified | Same-install Keystore reopen tested and backups excluded; real reinstall/key-loss/other-device migration pending. |
| T63 | Pass | Relay 2-PC test removes one binding without invalidating the other; Android cache removal is per computer. |
| T64 | Pass | Actual Node ↔ Android Keystore/Nimbus JWS/JWE with Chinese/emoji/newline and tamper rejection. |
| T65 | Pass | Full transcript fingerprint, grant equality, key-purpose/header checks and changed-scope rejection. |
| T66 | Pass | 2-PC × 3-phone fixtures; configured active-PC cap and bounded request/rate limits reject excess work. |
| T67 | Pass | Debug/release build and manifest/asset review: no iOS/APNs, user OAuth, accessibility or notification listener; no service private key. |
| T68 | Pass | PC-local persistent opt-in, full unredacted preview, explicit phone confirmation and original action ID required. |

## Current Scope

Vibe Halo is a Windows, macOS, and Linux Electron dynamic-island interface for AI coding clients. Version 0.5.9 raises Codex `request_user_input` reminders in ordinary/default as well as Plan mode, using bounded in-memory Session origin data to correct the reminder to the source display without taking focus. It also codifies ZCode 3.10.1's concurrent native/Hook approval behavior: the first decision wins and the cancelled connection is removed idempotently. Exact current-turn Codex Auto-review requests remain with the native reviewer, with conservative island fallback whenever that version-sensitive context cannot be verified. Approval, question, best-effort Codex native-answer, and Codex/ZCode plan records are retained for 30 days/200 items under a 16 MiB cap; ordinary completion and bypassed Auto-review requests are excluded.

- Dynamic-island approvals: Codex, ZCode, Qwen Code, Copilot CLI, Claude Code, CodeBuddy, Hermes, and OpenCode.
- Exact interactive answers: ZCode `AskUserQuestion`, Claude/CodeBuddy Elicitation, and Hermes clarify.
- Native approval reminders: Kimi Code, Qoder, and QoderWork.
- Completion/status notifications: Gemini CLI, Antigravity, Cursor Agent, Kiro, CodeWhale, Pi, OpenClaw, Reasonix, and the approval clients.
- Codex and ZCode plan-mode turns receive a distinct, client-aware plan-ready title and compact summary; completed plan output is shown when the Hook supplies it, with a localized fallback otherwise.
- Codex Auto-review detection is exact-turn and fail-safe: only a matching `turn_context` with an interactive policy and `auto_review` reviewer bypasses the island; missing or unknown data keeps the existing approval flow.
- Codex `request_user_input` remains a read-only reminder because Codex does not expose a stable command-hook answer protocol; default, Plan, and unknown modes all remain eligible for the reminder.
- ZCode 3.10.1 on Windows presents native and Hook approval concurrently; the first explicit decision wins, while older versions can remain Hook-first.

The application now includes an optional, default-disabled Android companion with encrypted remote approvals. It does not contain desktop pets, a user-configurable theme system, or the old Clawd on Desk multi-agent state machine. Existing system light/dark appearance is supported.

## Architecture

- `src/agent-registry.js`: 19 client descriptors, bounded normalization, option allowlists, forms, and exact decision codecs.
- `src/integration-manager.js`: executable/config detection, incremental JSON/JSONC/TOML/plugin installation, first-state backups, health, repair, per-client overrides, and safe removal.
- `hooks/vibe-halo-hook.js`: self-contained command hook selected with `--agent` and `--event`; it performs bounded, read-only exact-turn Auto-review detection before runtime lookup, and stdout is restricted to sanitized client protocol responses.
- `hooks/integrations/`: managed OpenCode reverse bridge, Hermes plugin, Pi extension, and OpenClaw plugin.
- `src/server.js`: authenticated `127.0.0.1` gateway with a 256 KiB request limit and adapter routing.
- `src/approval-store.js`: semantic decisions, `agentId`-isolated deduplication, connection fan-out, and the shared FIFO.
- `src/session-origin-store.js`: bounded six-hour in-memory mapping from exact client/Session IDs to source process chains for display placement; it is never persisted or exposed to renderers.
- `src/completion-event.js`: bounded `Stop` normalization and Codex/ZCode plan-mode classification using the documented Hook permission mode.
- `src/main.js`: service wiring, auto-scan, diagnostics, tray integration manager, and notification lifecycle.
- `src/platform-adapter.js`: platform/config paths, stable Hook runtime, process detection, login startup, notifications, package kind, and window-backend diagnostics.
- `src/update-manager.js`: release-build gating, background update checks/downloads, bounded status, and explicit restart installation.
- `src/i18n.js`: complete `en-US`/`zh-CN` catalogs, system locale resolution, bounded interpolation, and renderer string projection.
- `src/shutdown-coordinator.js`: idempotent ordered shutdown that returns pending decisions to native client flows before update installation.
- `src/island-controller.js` and `src/renderer/`: current-item IPC validation, dynamic actions, overflow menu, interactive forms, sizing, focus, and animation.
- `src/history-store.js` and `src/history-events.js`: fixed-schema event capture, sensitive-field redaction, 128 KiB record bounds, retention/capacity pruning, atomic encrypted/plaintext persistence, and corruption fallback.
- `src/history-window-controller.js`, `src/history-preload.js`, and `src/history-renderer/`: isolated right-side history window, bounded list/detail IPC, fixed-region copy controls, filtering, localization, multi-display placement, and five-second pointer-leave fade.

## Safety Invariants

- Only an explicit current option ID can create a client decision. Close, disconnect, timeout, disabled approval, invalid data, and encoding failure use that adapter's native/no-decision output.
- The local service listens only on `127.0.0.1`, uses a fresh process token, and never sends raw client payloads or bridge secrets to the renderer.
- Integration changes are incremental, backed up separately per client, and remove only Vibe Halo-owned entries. Explicit client-level hook disabling is preserved.
- OpenCode uses a random loopback reverse bridge with a 32-byte bearer token, bounded pending IDs, replay protection, and a local-only target.
- Renderer navigation/new windows are blocked; Node is disabled and context isolation stays enabled.
- History never stores runtime/bridge tokens, authentication headers, cookies, PID chains, or original protocol payloads. The history renderer cannot choose paths or arbitrary clipboard text and cannot replay client actions.

## Verification Status

### Mobile implementation started — 2026-09-16

- Brief: user-provided mobile implementation plan v1.0; accepted product choices
  and conservative Q5 scope are in `docs/REMOTE_DECISIONS.md`.
- Baseline HEAD: `ee3338dee7e0e15711cae55eb6a49ced84a6567d`; clean worktree,
  fetched origin and fast-forward check found main current. Compared with the
  plan's `fd3e48f` baseline, only AGENTS/HANDOFF documentation differs. Work is
  isolated on `codex/mobile-foundation`.
- Environment: Windows, Node `24.14.0`, npm `11.9.0`, Java `25.0.3`; Android SDK
  platform `android-36`, build tools `35.0.0`/`36.1.0` found. Gradle, Kotlin CLI
  and adb were not on PATH. No Android device, Firebase, Cloudflare or Keystore
  round trip was verified. Do not treat these as completed M0 gates.
- Baseline `npm test`: 181 tests, 180 pass, 1 POSIX-only skip, 0 failures.
- First safety change: desktop decision/close handlers use DecisionService;
  user decisions check FIFO, exact option and the absolute deadline before
  resolving. Strict forms reject extra questions, closed-option violations,
  single-select multiple values, duplicates, oversize values and dangerous keys
  before finalize. Store timeout/disconnect/shutdown fallback stays separate.
- After safety change `npm test`: 188 tests, 187 pass, 1 POSIX-only skip,
  0 failures. New service and real IPC tests cover stale requests, timer delay,
  native-first cancellation and invalid answers without waiter completion.
- This is staged implementation, not a working mobile feature. No remote
  listener, cloud connection, device enrollment, Android APK or FCM notification
  has been enabled. M0 external verification and M2–M7 remain outstanding.

#### M1 foundation checkpoint

- Safety checkpoint commit: `a844c84`. The next checkpoint adds the protocol and
  simulated remote decision boundary; it remains on the development branch
  because the mobile feature and its security gates are incomplete. No push,
  main merge, version bump, release tag or external deployment was performed.
- Added three versioned JSON schemas, TypeScript declarations, a synthetic
  Chinese/emoji/newline fixture, and committed standalone validators generated
  with Ajv `8.20.0`. Ajv was already resolved at this version in the lockfile;
  the change makes it an explicit pinned development dependency without changing
  any resolved dependency versions. The installed packaging tools are Electron
  `41.10.2` and electron-builder `26.15.3`, not the lower package.json ranges.
- Added queue event IDs, process epoch, absolute expiry, business revision and
  sequence watermark. Detached internal pages and whitelisted, byte-bounded
  network summaries remain separate. The initial projector supports approvals
  and exact questions; input/Stop/plan projection and the unified journal await M3.
- Default-disabled internal remote gate checks verified-principal authorization
  callbacks, PC/binding/mobile/revision, FIFO/epoch/context/deadline, scopes,
  details and answers. Bounded receipts handle duplicate/conflicting IDs and
  uncertain post-finalize errors. This callback is simulated in tests; it does
  not implement device authentication, JWS/JWE, LAN or Cloudflare.
- Final local `npm test`: **204 tests, 203 passed, 1 POSIX-only skip, 0 failed**.
  `npm run test:protocol`: **6 passed**, including generated-source freshness.
  Earlier intermediate syntax-check failure during refactoring was fixed before
  these final runs. Logs: `.smoke/mobile-foundation-tests.log` (untracked).
- `npm run build:dir` and `npm run verify:package --
  dist/win-unpacked/resources 0.5.9` passed on Windows x64; that local build was
  removed in the 2026-11-05 cleanup. The asar contained the
  service, projector and protocol runtime; relay/Android sources, schema/test
  tooling and known credential filenames were excluded. The local package kept
  auto-update disabled. Build log: `.smoke/mobile-foundation-build.log`.
- Packaged isolated action smoke returned `resolved`, captured the history list
  and detail, and exited with code 0. The action intentionally resolves before
  the island capture timer; a separate non-action smoke captured the expanded
  island and exited with code 0. Visual inspection confirmed readable history
  detail and visible approval controls. Seven packaged runtime files also match
  current source bytes. Test directories are `.smoke/mobile-foundation` and
  `.smoke/mobile-foundation-ui`; real user settings and Hook configuration were
  not used. This is synthetic desktop validation, not a real mobile/client round trip.
- Dependency audit reports 7 existing high-severity package findings (Electron,
  xmldom, brace-expansion, fast-uri, js-yaml, tar and undici). No resolved versions
  changed in this checkpoint; a dependency/security update remains separate work.
  Audit output stays in `.smoke/mobile-audit.json`, not source control.

Plan matrix coverage at this checkpoint:

| IDs | Evidence and remaining boundary |
| --- | --- |
| T01–T02 | Original desktop regressions and 19-adapter contracts pass; Windows packaged synthetic actions/UI pass. Other platforms and new real-client runs not performed here. |
| T03–T10 | Local/simulated FIFO, duplicate, winner, disconnect, timeout, epoch and strict-answer tests pass. Physical LAN/cloud and multi-phone races still await transports. |
| T11–T15 | Existing codecs/reminder contracts and shutdown regression pass; incomplete/persistent remote actions are rejected and uncertain results tested. Persistent opt-in, mobile lifecycle and Hook-write receipt tracking remain unimplemented. |
| T19–T23, T29 | Internal authorization/context/replay and malformed-message simulations pass. Actual device authentication, signatures, encryption and cross-space HTTP/WSS authorization remain unverified. |
| T24–T28, T30–T50 | Not verified end to end; require M2 identity, remote infrastructure, Android and physical devices. Synthetic local revocation tests do not establish cloud revocation. |
| T51–T54 | Journal, complete business stream, snapshot/delta replay and multi-device caches still pending; current queue pages are bounded and expose a watermark. |
| T55–T56 | Isolated test discovery and Windows package contents verified; macOS/Linux builds not executed in this run. |
| T16–T18, T57–T68 | Pairing/enrollment, deployment/load, Android/Keystore/JOSE and watch acceptance remain pending. T68 only verifies default rejection; no persistent opt-in is enabled. |

Next implementation work: complete M0 Node↔Kotlin JOSE/Keystore feasibility and
version freezing; then M2 secure credentials, local binding confirmation,
challenge/session authentication and revocation. Build the authenticated cloud
vertical slice with synthetic data before transmitting real details, then M3
notification/journal and M4–M7. Missing physical/service acceptance must be
reported explicitly, not replaced with these simulated tests.

### Prior desktop verification

- Recorded live acceptance on 2026-08-30: the installed 0.5.8 discovered and downloaded 0.5.9, then explicitly restarted through the built-in updater. The application-ready log and installed executable confirmed 0.5.9; the installed Hook matched the repository SHA-256. The user confirmed an ordinary-mode Codex question appeared, and logs confirmed expansion and resolution after answering. ZCode native-first and island-first clicks after this upgrade remain pending manual acceptance; automated cancellation tests and installed 3.10.1 source/config inspection do not establish that final UI result.
- Automated suite: 181 tests on Windows (180 passed, one POSIX-only process test skipped), including ordinary/Plan/unknown Codex input reminders, Codex Hook/JSONL Session namespace matching, bounded Session origin isolation and expiry, source-display correction without focus, ZCode native-winner connection cancellation, exact-turn Codex Auto-review routing, history persistence/redaction, localization, package contents, and every existing 19-adapter/platform/update regression. The POSIX process-runner test executes on macOS/Linux CI.
- Automatic-update suite: independent release/update and signing gates, unsigned/signed public update configs, scheduler state, download/install transitions, sanitized errors, ordered fail-open shutdown, retained external signing staging/injection, and final-byte metadata regeneration.
- Windows: Codex/ZCode retain existing real-client validation. Normal packages remain update-disabled; the update-enabled unsigned `Vibe-Halo-Setup-0.5.5-x64.exe` passed package verification plus silent install/uninstall. The local artifact is 102,840,149 bytes with SHA-256 `20388D5D2B655B35554B71FD7F1C3F0C98C829FD7F53C58096AF1B56CF9DFED2`; 0.5.5 also corrects the CI-only PowerShell parser failure found by the unpublished `v0.5.4` run.
- Windows 0.5.6 local acceptance: the update-disabled unsigned `Vibe-Halo-Setup-0.5.6-x64.exe` is 102,856,176 bytes with SHA-256 `B0E6417D4C60792184D21B0AA7F568B5E8B9A5E36DC30129E235E360AE237CAE`. Package-content verification passed, and isolated Electron smoke runs captured the live island, history list, and approval detail simultaneously. A second launch reloaded encrypted history, increased the retained count, and exposed no example command plaintext in the envelope.
- Windows 0.5.8 local acceptance: the update-disabled unsigned `Vibe-Halo-Setup-0.5.8-x64.exe` is 102,856,735 bytes with SHA-256 `162182EFEF78C100E43D6B3FCF3D2E2208E2987855591AA9DED9843C7172FFDC`. `build:dir`, packaged-content verification, and NSIS construction passed with version 0.5.8, x64 metadata, bundled licenses/NOTICE, and updates disabled in the local package.
- Windows 0.5.9 local acceptance: the final update-disabled unsigned `Vibe-Halo-Setup-0.5.9-x64.exe` is 102,858,413 bytes with SHA-256 `F24F97A53E082B032995F7CC7ABCB31E05013BD483AE9FAE87703FE845225DE4`. Packaged-content verification confirmed the new Session origin module, version, licenses/NOTICE, and disabled local updater. Isolated packaged smokes resolved an approval through the renderer, captured the expanded island plus history list/detail, and exited cleanly.
- macOS/Linux: first release is limited to CI contract, package, stable-runner, and isolated startup smoke tests. No real-client round-trip claim may be made until tested on physical installations.
- Codex: an isolated Codex CLI 0.147.0-alpha.6.6 acceptance used a real `on-request + auto_review` turn and confirmed the production Hook was invoked, returned no decision before contacting Vibe Halo, and left the native guardian to approve the action. The running desktop app also returned exact Codex `allow` and `deny` protocol results for user-reviewed requests; stale/unknown turn-state isolation is covered by dedicated fixtures.
- ZCode 3.10.1: inspection of the installed Windows client confirms that its native permission broker and `PermissionRequest` Hook now race concurrently. Automated HTTP cancellation coverage verifies native-first cleanup, stale-decision rejection, and a clean subsequent FIFO request; island-first allow/deny keeps the existing exact codec. The managed Hook remains a structured `cmd.exe` process with explicit arguments and a waiting, no-new-window PowerShell launcher. Older ZCode releases can remain Hook-first; Vibe Halo does not use the private app-server RPC.
- Cursor 2.2.44: auto-detected; installed Hook `stop` and `beforeSubmitPrompt` protocols verified against the running app, including same-session notification cleanup.
- Claude configuration: backup and incremental merge verified; installed Elicitation hook and answer round-trip verified manually. No runtime claim is made when the Claude executable is absent.
- Qwen, Copilot, Gemini, OpenCode, OpenClaw, and other local configuration traces: valid JSON, first backup, incremental merge, health, and third-party preservation verified. Runtime status remains contract-only when no executable is available.
- Kiro is detected from its initialized home but intentionally remains uninstalled when its agent configuration directory is absent.

## Development and Release

```powershell
npm install
npm test
npm start
npm run build:dir
npm run build
```

- Electron 41, CommonJS, native HTML/CSS/JavaScript, one transparent live-island window, and one optional transparent history window.
- Preview artifacts: Windows x64 NSIS; macOS 12+ arm64/x64 DMG and ZIP; Linux x64 AppImage and deb for Ubuntu 22.04/24.04 and Debian 12.
- Linux prefers X11/XWayland; `VIBE_HALO_NATIVE_WAYLAND=1` forces a diagnosed degraded native-Wayland mode.
- macOS runs as an accessory application without Dock presence or Accessibility/Screen Recording permissions.
- The stable POSIX launcher lives at `~/.vibe-halo/bin/vibe-halo-hook-runner`; remove all integrations before deleting the app on macOS/Linux.
- `preview-0.5.9` and `v0.5.9` were published on 2026-08-30 from commit `fd3e48f`, after cross-platform CI passed. The preview includes all platform packages and `SHA256SUMS.txt` but no stable update metadata. The Windows stable release includes the installer, blockmap, `latest.yml`, checksums, LICENSE and NOTICE. Its installer SHA-256 is `B88E4B8B141474FE8BE8FDF0FAFCFA7D8783F6D816A0C7442EAA00F3E53CBD51`. macOS packages are ad-hoc signed only, without Developer ID signing or notarization, and macOS/Linux auto-update stays disabled.
- Windows local and preview artifacts remain update-disabled. The stable `v*` workflow defaults to an unsigned, update-enabled NSIS release and regenerates `latest.yml` and the blockmap from final bytes. Setting repository variable `VIBE_HALO_SIGNPATH_ENABLED=1` restores the retained three-stage SignPath path.
- Version 0.5.5 is the manually installed updater bootstrap. The live 0.5.5 → 0.5.6 update check, download, explicit restart installation, and encrypted-history persistence acceptance passed on Windows.
- Keep `LICENSE`, `NOTICE.md`, and upstream attribution in every release.
- `dist/`, `node_modules/`, `.smoke/`, logs, and contributor-local `AGENTS.local.md` are not committed.
- After moving source or installing a different build, run integration repair and review changed Codex Hook commands in `/hooks`.
