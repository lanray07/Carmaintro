# Production candidate 0.2.6

This candidate is separate from the Amazon-installed private LAT 0.2.5. No public app submission, paid catalog promotion or production purchase is authorized by preparing these artifacts.

## Configuration

- Version 0.2.6/code 8, minimum Android API 26, compile/target API 36. SDK downloading is enabled for licensed build environments.
- `tools/build_lat.ps1` creates the beta-only LAT candidate. `tools/build_production.ps1` creates the production candidate using a separate explicit verification URL. Both use the existing owner key outside Git and restore temporary process environment settings.
- Production endpoint: `https://carmaintro-amazon-production-verification.lanraybanks.workers.dev/verify-amazon`. Its configuration is `server/wrangler.production.jsonc`; it does not replace the sandbox or LAT Worker.
- The existing Amazon shared key was configured as a server-only Secret with explicit owner authorization. The temporary encrypted local transfer file was deleted. No developer shared key belongs in the app or Git.
- Production readiness requires the Cloudflare rate-limit binding. Its 60-request/60-second counters are per Cloudflare location, not a strict global quota. A missing binding fails closed. Observability logging is disabled.
- Live health, invalid receipt rejection, malformed input, wrong method and unknown route checks passed; see `../deliverables/reports/production-verifier-preflight.json`. There has been no real production purchase.

## Resale priority

The vehicle selector menu is now anchored directly to its button. A physical Fire screenshot records the corrected placement. Android 16 testing also exposed a full-screen preview inset defect: a tablet taskbar could obscure the final spoken-feedback control. The dialog now explicitly applies safe drawing insets. The revised isolated 0.2.6 QA build passed ten Fire tests covering report accessibility, report recreation, resale export, backup migration and backup UI lifecycle. The Android 16 final rerun remains pending at this checkpoint. Initial test runs also needed display-rotation and density corrections in the accessibility harness, and were interrupted by emulator System UI ANR dialogs. No failed run is counted as a pass.

Both revised signed candidates passed `python tools/check_release_candidates.py`; hashes and configuration checks are recorded in `../deliverables/reports/release-candidate-artifacts.json`. The fresh local build passed 40 JVM tests and Android lint with no errors. GitHub CI for the earlier preparation commit passed; the inset fix requires its own pushed revision check.

`tools/check_lat_install.py` now accepts `--serial` and `--uploaded-apk` to compare an Amazon installation's executable DEX and compiled resources with the signed upload, independently of Amazon's container resigning. The current 0.2.5 installation matched its archived upload, and a deliberately mismatched upload was rejected. For the distributed update, use `--expected-version-code 8 --uploaded-apk deliverables/android/lat/Carmaintro-LAT.apk`. The check does not establish purchase or data-retention success.

## Gates that remain

1. Final signed artifact verification and CI on the pushed source revision.
2. New private LAT upload, fresh owner export certification, then Amazon-distributed update, restore and data-retention checks. Local QA installation does not establish distributed LAT success.
3. Owner-controlled off-device signing recovery and a restore check using secure local input; see `SIGNING_RECOVERY.md`.
4. The owner-approved production counter clarification is now published and verified; see `PRIVACY_PRODUCTION_UPDATE.md`. Applicable regional legal/disclosure assessment remains separate from publication approval.
5. Human translation/automotive terminology review, approved localized marketing assets, speech success, screen-reader and broader device checks, applicable legal review, and the remaining master-brief workflows described in `KNOWN_LIMITATIONS.md`.
6. Explicit owner authorization for public production app submission and paid catalog promotion, followed by exact distributed production checks.

## SDK references

- [Android 16 SDK setup](https://developer.android.com/about/versions/16/setup-sdk)
- [Android 16 large-screen behavior](https://developer.android.com/about/versions/16/behavior-changes-16)
- [Amazon compatibility requirements](https://www.developer.amazon.com/docs/app-submission/device-filtering-and-compatibility)
- [Cloudflare rate-limit binding](https://developers.cloudflare.com/workers/runtime-apis/bindings/rate-limit/)
