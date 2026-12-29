# Contributing to iDriveOS

iDriveOS is a GPL-3.0 derivative of LiteDash — see [NOTICE.md](NOTICE.md)
for the pinned upstream base and attribution. (The upstream project's own
`CONTRIBUTING.md` was not imported verbatim: its contributor terms are
specific to the upstream maintainer and do not apply to this repository.)

## Working rules (carried over from upstream practice)

1. Work in short-lived branches from `main`:
   `feat/<module>-<topic>` or `fix/<module>-<topic>`.
2. Before proposing changes, run:

   ```bash
   ./gradlew assemblePlayDebug lint test
   ```

   For visible changes, attach screenshots at 1024×600 landscape plus
   portrait (head units vary).
3. New modules/features ship **off by default**, and off costs nothing:
   no initialisation, no receivers/services, no permission prompts.
4. No polling: read sensor/vehicle/network data only while it is shown.
5. Code, files and folders in English; UI strings in Spanish **and**
   English (`values/` + `values-en/`). Comments may be Spanish or English.
   Persisted names already shipped (preference keys, catalog JSON fields)
   keep their spelling — access them via the existing constants.
6. **Never** commit keystores, `key.properties`, admin secrets, signing
   keys, database credentials, or license-server secrets.
7. Note user-visible changes in the iDriveOS changelog process for the
   release phase (upstream `CHANGELOG.md` history is kept unchanged).
