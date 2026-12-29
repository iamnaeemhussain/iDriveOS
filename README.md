# iDriveOS

**iDriveOS** is an Android Automotive launcher (home screen) for car and
motorcycle head units, tablets and phones — being rebranded and extended from
the open-source **LiteDash** launcher.

- **Application ID:** `com.idriveos.carplay`
- **Version:** `1.0.0` (Phase 3 identity import; see below)
- **License:** GPL-3.0 — see [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md)
- **Upstream base:** LiteDash v1.15.13 (pinned, see NOTICE.md)

## Status — Phases 3–6, 8, 9 done; Phase 7 (licensing) deferred; delivery next

This repository contains the pinned LiteDash source tree plus the completed
phases (see [NOTICE.md](NOTICE.md) for the per-phase record): Phase 3 identity
import, Phase 4 visible rebrand + five app themes, Phase 5 Designs hardening
+ editor (per-tile card color/opacity, clock appearance, named layout
profiles, restore defaults), Phase 6 new info tiles (GPS, compass, device,
greeting, connectivity) + drawer recents/categories, Phase 8 settings
reorganization into ten sections + backup sanitization, and Phase 9
performance/compatibility throttles for the new tiles. **Licensing
(72-hour trial, online paywall, backend) is deferred** to a later update at
the project owner's request; the Trial & Pro settings section is a
placeholder card until then. Phase 3 identity changes were:

- `applicationId` changed to `com.idriveos.carplay` (internal Kotlin packages
  intentionally stay `com.irvingguerra.litedash.*` to preserve saved data;
  Android does not require package = applicationId)
- App name changed to **iDriveOS**; launcher icon from the final logo
  (glass/monochrome "iD" mark on deep navy #0B2447; source art in
  `brand/idriveos-logo.png`, generated densities committed under
  `app/src/main/res/mipmap-*`)
- Version reset to `1.0.0`
- GitHub-flavour updater repointed to this repository's releases
  (`iamnaeemhussain/iDriveOS`) so iDriveOS never "updates" itself into LiteDash
- Upstream marketing site, brand assets and hosting/server infrastructure
  (`site/`, `brand/`, Firebase/Cloudflare configs) **not** imported — see
  NOTICE.md for the excluded list and rationale

Internal identifiers, class/file names, log tags and a few upstream service
URLs intentionally still carry the old names. **Licensing (trial/paywall/
backend) is specified, not yet implemented** — everything currently works
without a license; premium gating arrives with that phase.

### Known limitations

- All Phase 4–9 changes were made without a local Android toolchain (no JDK/
  SDK in the build sandbox): the first compile/`test`/`lint` run on a real
  machine may surface small issues to fix up. Run `./gradlew assemblePlayDebug
  lint test` before relying on a build.
- Sealed "catalog 2" 3D cars from upstream are unavailable in a fork build
  (they require the upstream author's server-held keys). The open catalog path
  is unchanged.
- Anonymous stats/reports still target the upstream Firestore project until
  they are repointed or disabled in the licensing/settings phase.
- Some downloadable assets (language packs, wallpapers, map packs) are still
  served from upstream hosts in v1; they will be re-hosted under iDriveOS in a
  later phase.
- The GitHub updater points at this repo, which has no iDriveOS releases yet.

## Build

Requirements (same as upstream): **JDK 17** and the **Android SDK with
platform 37**. Two flavours of the same code (`play` = Google Play,
`github` = direct APK with its own updater) share the same application ID
and version.

```bash
./gradlew assemblePlayDebug       # Google Play flavour, debug
./gradlew assembleGithubRelease   # GitHub APK
./gradlew lint test               # checks (also run by CI on PRs)
```

Release signing is read from `key.properties` (not committed) or the
`IDRIVEOS_STORE_FILE` / `IDRIVEOS_STORE_PASSWORD` / `IDRIVEOS_KEY_ALIAS` /
`IDRIVEOS_KEY_PASSWORD` environment variables (the legacy upstream
`LITEDASH_*` names are also accepted). Without them, builds fall back to the
debug signing config.
**Never commit a keystore or signing credentials.**

Minimum Android version is 6.0 (API 23). The launcher targets landscape and
portrait head units, tablets and phones, including 1024×600 screens.

## Upstream credit

iDriveOS is based on [LiteDash](https://github.com/IrvingGuerra/litedash) by
Irving Guerra, used under GPL-3.0. Pinned base commit, full credit list
(OpenStreetMap, OBDb-derived recipes, OpenRadioFM, Radio+, and protocol
documentation credits) and the Phase 3 change list are recorded in
[NOTICE.md](NOTICE.md). The LiteDash name and logo are not covered by the
GPL (per upstream). Maps © OpenStreetMap contributors.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). In short: modules ship **off** by
default and cost nothing while off, no polling (read data only while it is
shown), and run the lint/tests above before proposing changes.
