# NOTICE — iDriveOS attribution and upstream pin

## Upstream base (pinned)

- Project: **LiteDash** by Irving Guerra — https://github.com/IrvingGuerra/litedash
- Pinned version: **1.15.13**
- Pinned commit: `f54bd7fa20c244e5f8f2860e7a53013e456ba9f9`
  ("chore(translations): textos de Novedades")
- Imported for Phase 3 (identity-only) on 2026-12-29.

## License

iDriveOS code in this repository is distributed under the **GNU General
Public License v3.0** (see [LICENSE](LICENSE)), as a derivative work of
LiteDash. The upstream LiteDash name and logo are **not** covered by that
license (per upstream README); iDriveOS uses its own name and a placeholder
icon pending the final logo.

## What was NOT imported from upstream

Excluded from the Phase 3 import (upstream-only infrastructure/assets, not
part of the Android app build): `site/` (marketing website), `brand/`,
`redireccion/`, `firebase-redirect/`, `.firebase/`, `firebase.json`,
`.firebaserc`, `wrangler.toml`, `functions/` (upstream Cloudflare
car-key/route functions), `.github/workflows/pages.yml`, and upstream
`README.es.md`. `firestore.rules` was kept in-tree as reference only.
These remain available in the upstream repository above.

## Phase 3 changes made on top of the pinned tree (complete list)

1. `app/build.gradle.kts`: `applicationId` → `com.idriveos.carplay`
   (namespace unchanged); GitHub-flavour `UPDATES_URL` → this repo's releases.
2. `settings.gradle.kts`: `rootProject.name` → `idriveos`.
3. `version.properties`: `VERSION_NAME` → `1.0.0`.
4. `app/src/main/res/values/strings.xml`: `app_name` → `iDriveOS`.
5. Launcher icon placeholder: new deep-navy background color
   (`idriveos_navy`) + electric-blue accent (`idriveos_accent`) in
   `colors.xml`; adaptive-icon backgrounds repointed; foreground replaced
   with `idriveos_mark_placeholder.xml` (recolor of the upstream glyph
   shape); legacy density `webp` mipmaps regenerated as navy placeholders.
   **Placeholder only — final iDriveOS logo to be supplied separately.**
6. `.github/workflows/release.yml`: artifact/title names `litedash` →
   `idriveos` (legacy `LITEDASH_*` signing env-var names retained).
   `.github/FUNDING.yml`: upstream funding link removed.
7. `README.md`, `CONTRIBUTING.md` rewritten for iDriveOS; this `NOTICE.md`
   added. Upstream `CHANGELOG.md`/`CHANGELOG.en.md` kept unchanged as
   historical record.

No feature logic, layouts, storage keys, or internal package names were
changed in Phase 3.

## Third-party credits (carried over from upstream)

- Maps © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors.
- Factory tire-pressure recipes over OBD (`feature/obd/.../FactoryTires.kt`)
  are derived from [OBDb](https://github.com/OBDb), CC BY-SA 4.0, adapted.
- FM radio control on NWD/Hengchen units (`NwdRadio.kt`, `HcnRadio.kt`) is
  based on information from OpenRadioFM (Apache-2.0) and Radio+ (MIT).
- NWD headlights/power/equalizer/Bluetooth signals follow names documented
  by CleanLauncher (code is upstream's own).
- Bluetooth music on QF units follows the protocol documented by
  Astra H Launcher (GPL-3.0; code is upstream's own).

## Licensing work specified but NOT yet implemented

The approved Phase 2 specification (72-hour server-anchored trial,
online-only license activation with single-device binding, in-app paywall,
premium-features-only lock) is **not** part of this codebase yet. It is
planned for the licensing phase, with a separate server component that must
never embed secrets in the APK. GPL boundary/legal review notes belong to
that phase's deliverables. One recorded amendment: already-activated Pro
devices recognize a server-signed token offline for up to 24h after the last
successful online verification; activation itself remains online-only.

## Phase 4 changes on top of the pinned tree (branding + themes)

1. **Visible rebrand:** every user-visible "LiteDash" string in string
   resources (ES + EN, app + `feature/music` + `feature/player` + updater)
   changed to "iDriveOS" (159 occurrences), plus targeted visible literals
   (About title, own-image credit, backup notice, report headers). Internal
   identifiers, class/file names, log tags, network User-Agents and URLs to
   keep-for-v1 upstream services were intentionally left unchanged.
2. **Splash:** `themes.xml` window/status/navigation background →
   `idriveos_navy` (style name kept internal).
3. **Five app themes** (`core/ui/.../AppThemes.kt`): Clean Minimal (free
   default; background blue-tinted only, opacity scale 1.0), Glass & Layered,
   Dark Cinematic, Premium, Modern Hybrid (premium-flagged; selectable now,
   gating arrives with the licensing phase). Persisted as `app_theme_v1`;
   applied in `themeColors` **before** user accent/card colors and the home
   Design's stored colors, so neither ever resets the other. Card opacity is
   scaled per theme at the `CardLook` call site. Picker added to
   Appearance → Theme & brightness (premium note shown; no enforcement yet).
4. Unit tests: `core/ui/.../AppThemesTest.kt` (stored round-trip, defaults,
   premium flags, precedence, palettes).

## Phase 5 changes on top of the pinned tree (Designs hardening + editor)

1. **All 12 Designs preserved:** internal IDs and templates untouched. New
   `ModelTest.designTemplatesFitTheFineGrid` verifies every Design template
   on the runtime fine grid of each test screen: pieces fit, never overlap,
   unique ids, no pieces lost when scaling (wide Boardwalk measured directly
   on the fine grid, as upstream already did). App themes (Phase 4) and home
   Designs remain independent: neither resets the other.
2. **Per-tile card color/opacity:** `WidgetFlags` gains `tcard=AARRGGBB` and
   `talpha=0-100` tile data flags (defaults never written, so old layouts are
   unchanged). `Home.TileContent` now dresses each tile via `withCards` +
   a scaled `CardLook` only when the tile carries its own values; nothing
   stored = exactly the previous look. Controls live in the existing
   Customize-widget and Customize-gauge panels (`TileCardRows`), excluding
   types without their own widget card (car/road/image/host widget/app
   window/phone screen/map). New `Colors.withCards` is public in `core:ui`.
   "Apply gauge style to all" preserves each tile's own card flags.
3. **Clock appearance:** `csize=80|100|125` and `cbold=1` tile options in
   the clock widget options; `ClockTile` takes `sizeScale`/`bold` (size
   still clamped by the date/weather room and width rules, never smaller
   than the previous minimum). Speedometers/gauges already had full
   appearance panels upstream (`GaugeLook`); Phase 5 adds the card rows
   there and preserves card flags on apply-to-all.
4. **Restore defaults:** per-tile button strips the Phase 5 flags (and the
   clock's size/bold) leaving all other tile data untouched
   (`WidgetFlags.strip`).
5. **Named layout profiles:** all home pages saved/restored as one unit
   (`DashboardState.snapshotPage/snapshotAll/applyAll/factoryPage`, fitted to
   the current grid per page, page count adjusted, image per page kept).
   `LayoutProfiles.kt` stores them as JSON (`layout_profiles_v1`, same
   `PageSnapshot` JSON shape as My Designs) with a panel
   (Settings → Appearance → Home → Layout → "Layout profiles"): save
   current (named), apply (with in-panel Undo), rename, delete (confirmed),
   and factory-layout reset (single recommended-template page, also with
   Undo). Profiles store host-widget ids as-is for same-device use; the
   backup phase must sanitize or exclude `layout_profiles_v1` on export so
   a backup cannot carry device-specific widget bindings (same pending
   question for the pre-existing `my_designs` key).
6. Unit tests: `ModelTest.designTemplatesFitTheFineGrid` (dashboard module)
   and `app/.../TileCardFlagsTest.kt` (flag round-trips, damaged values,
   strip semantics, clock flags).

## Phase 6 changes on top of the pinned tree (widgets + app launching)

1. **Five new home tiles** (append-only types in `TileTypes`, specs in
   `Tiles.kt`, grouped under Navigation/Information in Add-tile, icons in
   `iconOf`): GPS coordinates (`gps`: decimal or DMS via `dms=1`, accuracy
   and altitude when the fix carries them; last-known seed + live updates
   through the existing cheap-provider path, graceful no-permission and
   waiting states), compass (`compass`: rotation-vector or
   accelerometer+magnetometer, remapped for landscape screens, smoothed
   needle, localized cardinal points), device battery (`device`: percent,
   charging source AC/USB/wireless, full/plugged/discharging, temperature),
   greeting (`greeting`: own text via `gtxt=` or the time-of-day greeting
   with the driver name; bare by default in templates like Clock), and
   connectivity (`connectivity`: Wi-Fi SSID/enabled state and Bluetooth
   on/off + bonded count, each row hideable). All rendering lives in
   `InfoTiles.kt` and degrades without permission/sensor/radio instead of
   failing. Manifest gains `BLUETOOTH` (≤API 30) and `BLUETOOTH_CONNECT`
   declarations; reads are guarded, nothing is requested from a tile.
2. **Recents:** `AppRepository.onOpened` (feature/apps) fires on every
   successful open (drawer, bar, tiles, split-screen opener); the app
   records keys into `recent_apps_v1` (`Recents.kt`, newest first, deduped,
   max 12 — no usage-stats permission). The drawer shows a Recents strip
   in the default view; removed apps drop out automatically.
3. **Drawer categories:** `App.category` carries the system
   `ApplicationInfo.category` (API 26+, -1 when undeclared/older). The
   drawer filters by category chips (Games/Audio/Video/Photos/Social/
   News/Productivity/Accessibility/Other), showing only categories present
   in the installed list; search and hidden-app handling unchanged.
   Favorites (dock pinning, bar block) and full-text search already existed
   upstream and were kept as-is.
4. Unit tests: `app/.../InfoFormatTest.kt` (coordinate formats, cardinal
   rounding, shortest-angle smoothing, battery percent guards, recents
   merge/cap).

## Phase 8 changes on top of the pinned tree (settings + backup) — Phase 7 deferred

The licensing phase was explicitly deferred by the project owner ("skip
Phase 7 for now… move to next phase"). The settings menu therefore includes
the planned license section as an honest placeholder card only; no gating,
trial, or activation code exists yet (Phase 4/5 premium flags remain the
hooks). Settings were reorganized from the upstream sections (Car /
Appearance tabs / Apps / Navigation / Workshop / Tires / Wheel / Modules /
Phone / System) into the planned ten plus license:

1. **Themes** — `ThemeBrightnessSettings` (mode + iDriveOS app themes).
2. **Home-screen Designs** — design picker entry, layout/templates/profiles
   actions, per-page background (`DesignHomeSettings`, split from the old
   Home tab).
3. **Widgets & bar** — app-bar settings (`BarSettingsTab`, previously a tab
   inside Appearance) plus layout shortcut buttons. Per-widget options stay
   on each tile's gear panel.
4. **Apps** — `AppsSettings` unchanged. **Navigation & Maps** —
   `NavigationSettings` unchanged (map-download requests now land in
   System & Device for permissions).
5. **Online integrations** — weather module switch (extracted as
   `WeatherModuleRow`, also used by Modules) + phone-link settings.
6. **Display & Appearance** — interface/card settings, language & units,
   and the non-layout home settings (intro, driver name, parked mode,
   idle-return, set-as-home) via `DisplaySettings`/`DisplayHomeSettings`.
   The old Appearance tab host (`Appearance()`/`AppearanceTab`) was removed;
   deep links that used tab memory now resolve through the Home panel->
   section mapping (`Panel.Appearance`/`Panel.Language` -> Display).
7. **System & Device** — tabbed: Vehicle (`CarSettings`), Modules +
   Permissions (`Modules`), Wheel, Workshop (only with OBD on), Tires
   (only with a TPMS source). Module rows jump to their tab; the Workshop/
   Tires tiles open the section on the matching tab (`startDeviceTab`).
   The idle-return-home prompt stays out of this whole section (extends the
   previous Workshop/Tires carve-out; `HomeAfterIdleTest` updated).
8. **Backup & restore** — `BackupCard` in its own section (removed from the
   About tab). **About iDriveOS** — About + updates + stats, Android
   shortcuts and Report tabs unchanged (`SystemSettings` gained
   `only`/`includeBackup` parameters; report deep links via tab memory
   still work). **Trial & Pro** — placeholder card announcing licensing in
   the next update.

Every existing settings composable was reused; nothing was rewritten except
the `HomeSettings` split and the weather-row extraction. All persisted
preference keys are unchanged by the regrouping.

**Backup sanitization (closes the Phase 5 note):** `Backup.write` now runs
`sanitizeForBackup`, which strips host-widget ids (`w=`) from the layout
strings stored inside `layout_profiles_v1` and `my_designs` JSON
(`HostWidgets.forDesign`: provider + hint only, i.e. pending widgets on
restore). Damaged JSON passes through untouched. Recent-apps keys are safe
to travel (uninstalled apps simply drop out of the drawer strip).

Unit tests: `app/.../BackupSanitizeTest.kt` (profile pages and My Design
layouts lose `w=`, damaged/foreign content untouched);
`HomeAfterIdleTest` updated to the new section enum.

## Phase 9 changes on top of the pinned tree (performance + compatibility)

No-behaviour-change pass over the Phase 5/6 additions, aimed at low-end head
units (minSdk 23 unchanged; no SDK, orientation, or resolution changes):

1. **Sensor/location/battery budgets for the new tiles:** compass listens at
   `SENSOR_DELAY_NORMAL` (not GAME; same choice upstream `Daylight` makes);
   GPS tiles request updates at 2 s / 1 m instead of 1 s / 0 m; the
   connectivity tile polls every 5 s on the IO dispatcher instead of 3 s.
   All listeners/receivers are released on dispose. Compass cardinal letters
   now scale with the dial size so the minimum 2×2 tile stays legible.
2. **Compatibility audit of new code:** every post-API-23 call is guarded —
   `ApplicationInfo.category` (API 26+, read inside the existing
   `Build.VERSION_CODES.O` branch in `feature/apps`), FUSED location provider
   (already SDK-gated upstream in `cheapProviders`), `BluetoothManager`
   (API 18+), rotation-vector sensors (API 18+), `WindowManager` display
   rotation (deprecated but present on all levels, wrapped in runCatching),
   `ContextCompat.registerReceiver(..., RECEIVER_EXPORTED)` for the battery
   broadcast. Degradation is designed-in: no permission/sensor/radio simply
   renders the tile's unavailable state.
3. **Layout bounds:** new tile minimums (GPS/Device/Greeting/Connectivity
   4×2, Compass 2×2 fine cells) keep single-line values on 1024×600-class
   grids; DMS strings fit a 4-cell width at subtitle size. Existing template
   bounds are covered by `ModelTest` (incl. the Phase 5 fine-grid design
   test) across the 7"/9"/10"/11"/wide/vertical/phone grid matrix.
4. **Not verifiable here:** frame-time/startup benchmarks require a device
   (the upstream `:benchmark` module is untouched and ready). Run it on the
   lowest-end target unit during Phase 10; if the compass or GPS tile shows
   up in profiles, the delays above are the first knobs.
5. README status refreshed (it still said "Phase 3 of 10").

## Phase 10 changes on top of the pinned tree (testing + delivery)

Final verification and delivery pass. No behavior changes except where
noted; the sandbox has no JDK/Android SDK, so Gradle verification remains
the owner's first step (commands in [BUILDING.md](BUILDING.md)).

1. **Resource parity sweep:** ES↔EN string keys compared (EN intentionally
   omits 10 default-locale-only keys: `app_name`, language names, unit
   symbols — upstream design, safe fallbacks). Zero format-specifier
   mismatches across 1,146 ES strings; plurals differ only by the upstream
   ES-only `many` quantity (EN falls back to `other`). Every `R.string` /
   `R.plurals` / `R.array` / `R.drawable` reference in all modules resolves
   (initial hits were aliased library `R` imports and `android.R`
   framework drawables). All resource XML parses clean.
2. **Leftover-reference sweep:** no references remain to the removed
   settings sections, `Appearance()`/`AppearanceTab`, or the old
   `HomeSettings`; no user-visible "LiteDash" remains in string resources
   (the `litedash.dev` service URLs intentionally stay for v1). Brace
   balance verified with a string/comment-aware scanner on all 25 Kotlin
   files touched in Phases 5–10. Strings orphaned by the settings regroup
   were deliberately kept: downloadable language packs key off them, and
   lint runs with `warningsAsErrors = false`.
3. **Release readiness:** no keystore or secret is committed (signing is
   env/`key.properties`-driven with a debug fallback, as upstream);
   `.gitignore` covers keystores and local config. `signingValue` now also
   accepts `IDRIVEOS_*` env names (legacy `LITEDASH_*` still works).
   Version stays single-sourced in `version.properties` (`1.0.0`, computed
   versionCode). `applicationId` is `com.idriveos.carplay`; the
   `namespace` intentionally remains the internal package.
4. **New unit tests:** `BackupSanitizeTest` (Phase 8). Phase 5/6 tests stand
   as delivered (`TileCardFlagsTest`, `InfoFormatTest`,
   `ModelTest.designTemplatesFitTheFineGrid`, `AppThemesTest`); the full
   upstream suite (~212 tests) should be run with `./gradlew test`.
5. **Documentation:** `CHANGELOG.md` / `CHANGELOG.en.md` gained the iDriveOS
   1.0.0 entry (phases summarized; full upstream history below it untouched);
   `BUILDING.md` (developer build/signing guide); `docs/INSTALL.md` and
   `docs/USER-GUIDE.md` (non-developer guides: install, home-app setup,
   permissions in plain words, themes/designs/editor/profiles, new widgets,
   drawer recents/categories, backup rules, known limitations).

**Outstanding, by design:** Phase 7 (licensing client + backend) is deferred
to the next update per the owner's instruction — spec recorded in the Phase 2
plan summary in this file's earlier sections' context, hooks (`IDriveTheme.
isPremium`, Trial & Pro placeholder section) ready. First local build may
surface small compile fixes; none are expected to be structural.

## Final logo (post-Phase 10)

The owner supplied the final logo (`brand/idriveos-logo.png`, 1024×1024 RGBA
with transparency: the glass "iD" monogram with cyan edge light). It replaced
the Phase 3 placeholder everywhere identity is shown:

- **Adaptive icons:** `@mipmap/ic_launcher_foreground` (transparent PNG,
  logo fitted to 58% of the 108dp canvas so it stays inside the safe zone)
  over the existing `@color/idriveos_navy` background, generated for
  mdpi–xxxhdpi (108–432px).
- **Themed icons (API 33+):** `@mipmap/ic_launcher_monochrome` — the logo's
  alpha silhouette in white; the system tints it.
- **Legacy launcher icons:** `ic_launcher{,_round}.webp` regenerated for all
  densities: logo at 76% width centered on navy #0B2447.
- Removed the placeholder vectors (`ic_launcher_foreground.xml`,
  `ic_launcher_monochrome.xml`, `idriveos_mark_placeholder.xml`). The
  upstream seasonal holiday mark (`ic_launcher_mark_holiday`) was left
  untouched; nothing in the fork references it.
- Android 12+ splash screens draw the adaptive icon automatically; earlier
  versions keep the navy window background.
