# LAT release validation — 28 November 2026

## Completed

- Created and submitted private LAT track **Resale Report QA 2026-11-28**. Amazon advanced from Test submitted to **Test in-progress**.
- Submitted `carmaintro_premium_lifetime` to TEST only; Amazon reports **Approved**. No public production submission or promotion was made.
- Created the owner-authorized signing key outside the repository and built version 0.2.0 / code 2. Signature verification passed. The final signed APK downloaded back from Amazon matches SHA-256 `B1973446C29D9233A96E5D8729601DE547E538981DD88FE0FCDAA5F2E088616A`.
- Created a private Carmaintro-specific tester group with one owner-designated account. The owner confirmed tester consent, adult age and export certification before these attestations were accepted.
- Deployed a dedicated LAT verifier with the real Amazon shared key stored as a Cloudflare Secret. The temporary credential transfer file was removed. Live health/mode/invalid-receipt checks passed; no successful LAT receipt is claimed.

## Fixes and evidence

The previous verifier rejected all beta receipts, which would prevent LAT unlocking. Explicit sandbox/LAT/production modes now select the correct Amazon RVS route and receipt flags. The client also binds the response environment to the build. All **43 Node tests passed**, including the mode/transaction flag matrix, redirects and fail-closed cases.

Catalog/restore refresh now has a 30-second recovery timeout, so missing callbacks do not leave the panel indefinitely busy. Cancelled receipts cannot grant access and are not needlessly verified again. Debug diagnostics contain callback status/counts only, never account IDs, receipts or upstream URLs. A local retry initially timed out because App Tester's SDK module had not been reopened after its catalog reload; opening that module resolved the setup issue. The current app then restored and verified a real sandbox entitlement successfully with the new environment binding.

The resale PDF omitted the distance unit on maintenance schedules. It now carries the vehicle's unit in the snapshot and renders locale-aware values such as **60,000 km**. The new native fixture covers long work descriptions, two separate currencies, a selected photo, 80 evidence links and excluded private/provider/invoice/quote data. English, Arabic and Japanese **PDF/CSV pairs passed all 21 pages** of privacy, page bounds, footer consistency, image, currency and evidence checks. Contacts and representative full pages were visually inspected; Arabic footer repetition is checked as rendered pixels because logical text extraction is unreliable for its shaping. This is not linguistic certification.

All **13 physical Fire device regression tests passed** on the final debug app (132.864 seconds), plus the targeted native report fixture and actual sandbox restore checks. JVM tests, lint, localization (227 strings / 22 target locales) and three packaging privacy checks passed locally. The signed LAT artifact has signature/upload-integrity evidence; it has not yet been installed or functionally tested through Amazon's distribution path.

`tools/validate_resale_release.py` checks the committed native fixture pairs in CI. Source fingerprints require regenerating fixtures after renderer, fixture or relevant locale changes; this does not turn static CI checks into device tests. QA render dependencies are pinned.

## Remaining blocker and release work

The owner supplied a working TEST 1 invitation link (ASIN B0HQ134RHY), and Amazon install access is confirmed. The existing tablet installation was still the development build. A local database snapshot was saved outside the repository; Vehicle, LogEntry, Schedule and Attachment each contained zero rows. That empty package was removed and Carmaintro was downloaded from the Fire Appstore Library.

The actual Amazon-distributed build passed the repeatable read-only preflight (`tools/check_lat_install.py`, `lat-installed-preflight.json`): Amazon installer, non-debuggable, LAT endpoint present, sandbox endpoint absent, this app's public key and sandbox mode disabled. APK signature verification passed; Amazon's distributed signing certificate is SHA-256 `8e35b165d5a1dc14c10820cee25ed2c24e9c543ceb2f059b9f5bc93baa672297`. The distributed APK hash differs from the submission because Amazon signs its delivery.

On that build, Amazon returned the GBP 4.99 catalog price. Restore before purchase completed with no entitlement granted. Opening checkout and cancelling with Back returned control, cleared busy state and did not grant Premium. The checkout displayed GBP 4.99 and Verify and Pay, without a visible zero-cost LAT notice. The owner subsequently approved the displayed purchase terms and up to GBP 4.99. Checkout completed and the installed 0.2.0 app displayed verified Premium for the current Amazon account. Manual Restore also completed with verified Premium. This exercises the actual LAT verifier successfully; the actual billed amount was not independently confirmed. A cold process restart then timed out on its first refresh. The unchanged app recovered Premium on manual retry. SDK timing/error signals are retained in `lat-cold-start-diagnostics.txt`; raw SDK logs remain private. Invitation tokens, order IDs, billing identifiers and local backups are excluded from public evidence.

No public production release readiness is claimed. Remaining work includes LAT purchase/restore and failure matrix, final Premium limits/enforcement, owner signing-key backup, published owner-approved privacy policy, terminology/accessibility review, supported device/large-font/portrait testing, voice service validation and final localized store assets. Existing known limitations remain in `docs/KNOWN_LIMITATIONS.md`.


## Cold-start recovery update

Version 0.2.1 / code 3 adds one automatic retry when an account/catalog/receipt refresh times out after 30 seconds. The retry changes the request generation to reject stale callbacks; a second 30-second timeout remains a recoverable failure. Only read-only SDK refresh APIs are retried, never purchase. Receipt/environment verification is unchanged. The extracted watchdog has four passing deterministic tests: warm-up recovery, bounded persistent failure, superseded timers and synchronous completion during retry. These tests validate scheduling policy, not the Amazon SDK itself; a fresh Amazon-distributed update must pass cold-start validation before claiming the device defect resolved.

All 27 JVM tests and Android lint passed locally for this change. The upcoming private LAT draft is `amzn1.devportal.apprelease.991b3c7ea0e14a93b66625e430577a4f`, copied from Test 1 with the same authorized tester group. Its submission and device outcome are recorded below as they become available.


The 0.2.1 update is now **Test in-progress** on the same Test 1 channel. The Amazon draft download matched the signed owner APK. The tablet Appstore displayed 0.2.1 but its Update/Download controls stalled; redelivery was corrected to the connected tablet by matching its identifier. An initial redelivery used the retail page's default ninth Fire rather than the connected seventh Fire; no purchase was made. The empty 0.2.0 installation was removed to test a fresh Amazon reinstall. The download still stalled, so the tablet was restarted. USB debugging now requires owner authorization after that restart. Installation/restore validation of 0.2.1 remains pending; purchase and manual-restore screenshots here refer to 0.2.0. The account, privacy settings and Amazon security protections were not changed.
