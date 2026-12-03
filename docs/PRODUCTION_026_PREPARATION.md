# Production candidate 0.2.6

The production candidate is separate from the Amazon-installed private LAT 0.2.6. No public app submission, paid catalog promotion or production purchase is authorized by preparing these artifacts.

## Configuration

- Version 0.2.6/code 8, minimum Android API 26, compile/target API 36. SDK downloading is enabled for licensed build environments.
- `tools/build_lat.ps1` creates the beta-only LAT candidate. `tools/build_production.ps1` creates the production candidate using a separate explicit verification URL. Both use the existing owner key outside Git and restore temporary process environment settings.
- Production endpoint: `https://carmaintro-amazon-production-verification.lanraybanks.workers.dev/verify-amazon`. Its configuration is `server/wrangler.production.jsonc`; it does not replace the sandbox or LAT Worker.
- The existing Amazon shared key was configured as a server-only Secret with explicit owner authorization. The temporary encrypted local transfer file was deleted. No developer shared key belongs in the app or Git.
- Production readiness requires the Cloudflare rate-limit binding. Its 60-request/60-second counters are per Cloudflare location, not a strict global quota. A missing binding fails closed. Observability logging is disabled.
- Live health, invalid receipt rejection, malformed input, wrong method and unknown route checks passed; see `../deliverables/reports/production-verifier-preflight.json`. There has been no real production purchase.

## Resale priority

The vehicle selector menu is now anchored directly to its button. A physical Fire screenshot records the corrected placement. Android 16 testing also exposed a full-screen preview height defect: a tablet taskbar could obscure the final spoken-feedback control. The dialog now explicitly applies safe drawing insets and uses the corrected Compose measurement implementation. The final isolated 0.2.6 QA build passed ten tests each on Fire API 28 and an AOSP Android 16 tablet emulator, covering report accessibility, report recreation, resale export, backup migration and backup UI lifecycle. Exact artifact/source hashes and scope are in `../deliverables/reports/production026-native-validation.json`. Initial test runs needed display-rotation and density corrections in the harness and were interrupted by emulator System UI ANR dialogs. No failed run is counted as a pass.

Both final signed candidates with Compose UI 1.8.3 passed `python tools/check_release_candidates.py`; hashes and configuration checks are recorded in `../deliverables/reports/production026-release-candidate-artifacts.json`. The local inset build passed 40 JVM tests and Android lint with no errors. Hosted validation of the subsequent Compose correction passed on source `97cf769fb08fba85e5f064ead99e48273a875dd6`: [run 46938979361](https://github.com/lanray07/Carmaintro/actions/runs/46938979361). Later evidence/helper commits require their own CI check.

Further Android 16 checks showed that insets alone were insufficient with Compose UI 1.7.6: the final spoken-feedback control still fell below the visible dialog. Inspection of Google's published source artifacts showed that 1.7.6 derived full-screen dialog height from `Configuration.screenHeightDp`, whereas 1.8.3 uses the window's measurement constraints. The BOM was advanced to `2025.06.01` (UI 1.8.3) for this specific correction, with runtime version verification added to the signed-artifact check. Both native regression runs then passed. This is a targeted compatibility update, not a claim that every dependency is current.

`tools/check_lat_install.py` now accepts `--serial` and `--uploaded-apk` to compare an Amazon installation's executable DEX and compiled resources with the signed upload, independently of Amazon's container resigning. The current 0.2.5 installation matched its archived upload, and a deliberately mismatched upload was rejected. For the distributed update, use `--expected-version-code 8 --uploaded-apk deliverables/android/archive/0.2.6/Carmaintro-LAT.apk`. The check does not establish purchase or data-retention success.

## Release state and remaining gates

1. Signed artifact checks and hosted validation of the Compose correction passed. Each subsequent push still needs its own CI result. The final LAT rebuild encountered a transient Windows DEX file lock; the retry passed without changing app data or weakening checks.
2. Private LAT 0.2.6 was submitted with explicit owner export certification and is now Test in-progress. The owner approved the £0 delivery and terms; the Amazon-distributed update, Premium restore, cold-start recovery, authenticated record-retention and encrypted backup roundtrip passed on physical Fire/API 28. Fresh resale PDF/CSV exports also passed. See deliverables/reports/LAT_026_RELEASE_VALIDATION.md. No documents were present in the live snapshot.
3. Owner-controlled off-device signing recovery and a restore check using secure local input; see `SIGNING_RECOVERY.md`.
4. The owner-approved production counter clarification is now published and verified; see `PRIVACY_PRODUCTION_UPDATE.md`. Applicable regional legal/disclosure assessment remains separate from publication approval.
5. Human translation/automotive terminology review, approved localized marketing assets, speech success, screen-reader and broader device checks, applicable legal review, and the remaining master-brief workflows described in `KNOWN_LIMITATIONS.md`.
6. Explicit owner authorization for public production app submission and paid catalog promotion, followed by exact distributed production checks.

## SDK references

- [Android 16 SDK setup](https://developer.android.com/about/versions/16/setup-sdk)
- [Android 16 large-screen behavior](https://developer.android.com/about/versions/16/behavior-changes-16)
- [Amazon compatibility requirements](https://www.developer.amazon.com/docs/app-submission/device-filtering-and-compatibility)
- [Cloudflare rate-limit binding](https://developers.cloudflare.com/workers/runtime-apis/bindings/rate-limit/)
- [Compose UI releases](https://developer.android.com/jetpack/androidx/releases/compose-ui)
- [Google Maven UI 1.7.6 sources](https://dl.google.com/dl/android/maven2/androidx/compose/ui/ui-android/1.7.6/ui-android-1.7.6-sources.jar) and [UI 1.8.3 sources](https://dl.google.com/dl/android/maven2/androidx/compose/ui/ui-android/1.8.3/ui-android-1.8.3-sources.jar), inspected locally under the ignored QA output directory.
