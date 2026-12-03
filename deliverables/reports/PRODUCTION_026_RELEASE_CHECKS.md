# Carmaintro 0.2.6 release checks — 2 December 2026

## Completed

- Compile/target API 36, minimum API 26, version 0.2.6/code 8. The vehicle selector is anchored to its button.
- Corrected the full-screen resale preview's Android 16 height behavior using explicit safe drawing insets and Compose UI 1.8.3 / BOM 2025.06.01. Insets alone with UI 1.7.6 did not resolve the issue; the final control could remain behind the taskbar. The corrected build passed ten native tests each on physical KFTRWI/API 28 and an AOSP API 36 tablet emulator. These cover 200% text, English/German/Arabic, portrait/landscape, a constrained phone-size component, report recreation, native export, backup migration and backup UI lifecycle. They do not certify physical phones, screen readers, every Fire model or successful speech output.
- Fresh physical-Fire export fixtures: three native PDF/CSV pairs and 21 pages passed privacy exclusions, mixed currencies, selected photo, evidence references, page bounds, repeated disclosure and schedule-unit checks. Rendered English/Arabic/Japanese contact sheets were inspected; representative Arabic/Japanese pages were also rendered with Poppler. Linguistic review remains draft-level. Fixtures are under `deliverables/sample-reports/production026-fire`.
- Two final owner-signed APKs passed signature, version, public key, target SDK, Compose runtime version and separate verification-endpoint checks. See `production026-release-candidate-artifacts.json`; APKs remain outside Git under `deliverables/android/lat` and `deliverables/android/production`.
- The dedicated production Cloudflare verifier is deployed with the explicitly approved server-only Amazon Secret, required edge rate-limit binding and disabled application observability. Missing production rate-limit binding fails closed. Temporary credential transfer material was deleted. Live configuration/rejection probes passed; no genuine production purchase has occurred.
- The owner-approved privacy clarification is published at https://carmaintro-privacy.lanraybanks.workers.dev/privacy. Live HTML matches the canonical source, GET/HEAD return 200, and security headers passed. The full hosted notice is English; native summaries are localized drafts.
- 48 verifier/Worker checks and three delivery checks passed. Structural localization validates 230 source strings across 22 regional targets / 17 languages with no placeholder errors.
- GitHub Actions is enabled. Manual [run 46938979361](https://github.com/lanray07/Carmaintro/actions/runs/46938979361) passed on source `97cf769fb08fba85e5f064ead99e48273a875dd6`, including Gradle build/unit/lint/instrumentation compilation, localization, resale fixtures and server checks. Earlier preparation pushes also passed. Later evidence/helper commits require their own verification.

Evidence: `production026-native-validation.json`, `production026-resale-ui`, `production026-fire-resale/validation.json`, `production-verifier-preflight.json`, `privacy-production-update-verification.json` and `production026-release-candidate-artifacts.json`.

## Private LAT distribution

The owner explicitly approved private LAT 0.2.6 and Amazon's export/import certification. The final signed LAT APK was uploaded as the only APK/code 8, retaining 12 Fire tablets, zero TV/automotive selections and only the existing Carmaintro tester group. Amazon accepted **Production readiness 0.2.6** and now shows **Test in-progress**. Screenshots: `lat026-submitted.png`, `lat026-test-in-progress.png`. No public app submission, public paid-catalog promotion, new Premium purchase or entitlement reset occurred.

The owner approved the £0 delivery and displayed terms. The connected physical Fire was updated through Amazon's Appstore detail page to 0.2.6/code 8, target API 36. Its DEX/resources match the final signed upload. Automatic and manual Premium recovery, a cold process restart, complete authenticated update-retention snapshots and encrypted backup restore/re-export passed. Two vehicles and one service were retained; no documents were present. Fresh native resale PDF/CSV saves passed content checks and both PDF pages were visually inspected. Prior exported files remain unchanged. See `LAT_026_RELEASE_VALIDATION.md`, `lat026-installed-preflight.json` and `lat026-update-retention.json`. No new purchase or charge occurred.

`tools/check_lat_install.py` now supports explicit device selection, expected target SDK and installed DEX/resource comparison with the signed upload. The existing build passed the correct baseline, and an intentionally mismatched upload was rejected. The post-update command is:

```powershell
python tools/check_lat_install.py --serial <connected-device> --expected-version-code 8 --expected-target-sdk 36 --uploaded-apk deliverables/android/archive/0.2.6/Carmaintro-LAT.apk --output deliverables/reports/lat026-installed-preflight.json
```

## Remaining production gates

- Owner-controlled off-device signing recovery and an actual restore/certificate check. The encrypted recovery tool's fictional-data self-test passed; no off-device backup has been created. Destination and local secure passphrase input are required. See `docs/SIGNING_RECOVERY.md`.
- Eventual production-catalog activation, genuine production verification and explicit final public submission authorization.
- Applicable legal/disclosure assessment, final brand/trademark review, language/automotive terminology review, approved localized marketing assets, successful speech services, screen-reader and broader device testing, and outstanding master-brief scope recorded in `docs/KNOWN_LIMITATIONS.md`.

These results establish their stated checks, not complete production readiness or legal compliance.
