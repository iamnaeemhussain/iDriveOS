# iDriveOS user guide

A tour of what you can change and where. In the app: **Settings** (gear icon)
has ten sections in its left menu: Themes, Home-screen Designs, Widgets & bar,
Apps, Navigation & Maps, Online integrations, Display & Appearance, System &
Device, Backup & restore, About iDriveOS — plus Trial & Pro, which announces
the licensing update (everything is included until then; the home screen is
never locked).

## Themes (app colors)

**Settings → Themes** has five app-wide themes — Clean Minimal (the free
default), Glass & Layered, Dark Cinematic, Premium, and Modern Hybrid — on
top of the day/night brightness mode. Themes are independent from the
home-screen **Design**: changing the theme never resets your Design, and
changing the Design never resets your theme. Your own accent/card colors
(Settings → Display & Appearance) always win over both.

## Designs (home-screen layouts)

Twelve factory Designs (Graphite, Cloud, Track, Route, Neon, Emerald,
Zenith, Mosaic, Ring, Boardwalk, Cockpit, Horizon), each with its own layout,
tones, map colors and wallpaper. Switch in **Settings → Home-screen Designs**
or from the Designs gallery. **Save your own** from the gallery: it stores the
current page plus the app colors, and stays in the gallery under "Yours".

### Arranging and editing tiles

**Settings → Home-screen Designs → Arrange** (or the arrange button). Drag
tiles to move them; tiles can show/hide, resize within their limits, and never
overlap or leave the screen. Tap a tile's **gear** to customize:

- **Card color and opacity per tile** — just this tile's card, nothing else.
- **Clock size and bold** — 80/100/125% of the size that fits.
- Speedometer/gauge appearance (style, color, max, ticks, numbers, redline,
  center image) lives in the gauge panel, same as before.
- **Reset this tile** removes those per-tile choices and returns the tile to
  factory behavior.

**Add widget** offers maps, music, radio, clock, weather, trip, gauges, tires,
app shortcuts, other apps' widgets, and the five system tiles below.

### Layout profiles

**Settings → Widgets & bar → Layout profiles**: save the layout of *all* your
pages under a name, then re-apply it with one tap (with an Undo right there).
Rename and delete from the same list. **Factory layout** resets to a single
page with the recommended template (also undoable). Profiles only store the
layout — colors and the app Design are untouched.

## New system widgets

- **GPS** — latitude/longitude now (decimal, or degrees/minutes/seconds from
  the gear menu), plus accuracy and altitude when available. Needs location.
- **Compass** — heading in degrees with the cardinal point; the ring turns
  with you. Screen-rotation aware (landscape head units included). Shows
  "no compass" on hardware without the sensor.
- **Battery** — screen battery percentage, charging state and source
  (AC/USB/wireless), and temperature when the device reports it.
- **Greeting** — a big greeting: your own text (gear menu), or the
  time-of-day greeting with your name when you set one (Display & Appearance
  → Your name).
- **Connections** — Wi-Fi network name (or off/unconnected) and Bluetooth
  state with paired-device count; each row can be hidden in the gear menu.

## Apps: drawer, recents, favorites

- The **drawer** lists every launchable app: search at the top, category
  chips (Games, Audio, Video, Photos, Social, News, Productivity,
  Accessibility, Other) when present, and **Recents** on top — the last apps
  you opened from the drawer, the bar, or a tile.
- Long-press an app (or tap **Choose**) to pin it to the bar favorites, add
  it to the home screen as a tile, hide it from the drawer, or open its
  system settings. Favorites and bar order are managed in
  **Settings → Widgets & bar** and **Settings → Apps**.

## Backup & restore

**Settings → Backup & restore** writes a single zip (settings + your files,
with photos/design/profile images). Importing on another device restores
everything except: other apps' live widget bindings (saved widgets come back
as placeholders to re-pick — their ids belong to the old install), a couple of
per-install markers, and cached weather. License state is never inside a
backup (the licensing update keeps it that way, so a backup can't clone Pro).

## Known limitations

- The launcher icon uses the final iDriveOS logo (the glass "iD" mark on deep
  navy). If your launcher offers icon shapes or themed icons, Android tints a
  monochrome version of the same mark automatically.
- Upstream's sealed "catalog 2" 3D cars aren't available in this build (they
  need the upstream author's server keys). The open catalog works as before.
- Some downloadable assets (language packs, wallpapers, map packs) still come
  from upstream hosts in v1 and will be re-hosted under iDriveOS later.
- Optional pieces that need the vehicle bus (OBD gauges/workshop, TPMS) only
  appear with their module on (System & Device → Modules) and a source
  connected — as with any launcher, they degrade gracefully without one.

## License

iDriveOS builds on the open-source LiteDash launcher and is distributed under
the **GNU GPL-3.0** (see the project's LICENSE and NOTICE files for upstream
credit and the full change record). The Trial & Pro licensing update will be
documented there when it lands.
