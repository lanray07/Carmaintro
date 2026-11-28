# Android builds

- `debug/Carmaintro-debug.apk`: development build for Amazon App Tester; sandbox verifier. Not a store submission.
- `lat/Carmaintro-LAT.apk`: owner-signed version 0.2.4 / code 6, a regional speech-label follow-up to the policy/accessibility release. Uses the separate LAT verifier and requires an invited Amazon tester account. See the current release evidence for submission and installation status.
- `Carmaintro-source.zip`: source, public Amazon app key, exported tester catalog, reports and original icon assets. Private keystore, DPAPI password, server secrets and prior device catalog are excluded.
- `archive/`: historical unsigned development binary, retained locally for reference; not the current LAT artifact.

Public production publishing remains pending. See `docs/SIGNING_AND_LAT.md` and `deliverables/reports/LAT_RELEASE_VALIDATION.md` for exact scope and outstanding checks.
