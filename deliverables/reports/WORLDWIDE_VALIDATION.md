# Worldwide localization and resale workflows — 28 November 2026

The development milestone is verified on the connected KFTRWI Fire tablet, API 28. It is not a production/store readiness certification.

| Check | Result |
|---|---|
| Debug APK and instrumentation APK | PASS |
| Unsigned release APK assembly | PASS, 2m 53s; not signed, installed or store-qualified |
| Android lint | PASS, no errors; dependency and other warnings remain |
| JVM tests | PASS, 23 tests |
| Device tests | PASS, 11 tests; final run 125.204 seconds |
| Amazon verifier and Cloudflare adapter | PASS, 27 Node tests using mocked upstream receipts |
| Source delivery exclusions | PASS, 3 tests covering private environment files, signing material and runtime caches |
| Localization structure | PASS, 227 strings and 2 plurals across 22 regional targets |
| Native PDF generation/rendering | PASS, all 22 locales, 3–4 page structured-record fixtures |
| PDF privacy and page bounds | PASS, all 22 locales; private VIN, registration, invoice and notes excluded |
| UI journeys | PASS, dashboard and sharing controls in all 22 locales; Arabic RTL asserted |
| QA captures | 44 actual device screenshots under `screenshots/worldwide-qa` |
| Photo handling | PASS, bounded decode, corrupt input fallback and JPEG EXIF rotation |
| Document replacement | PASS, record link/photo reference preserved; stale replacement rejected |
| Saved sharing choices | PASS, serialization roundtrip and sensitive defaults remain off |
| Cloudflare live checks | PASS, health 200/ready false, unconfigured verification 503, method 405, unknown route 404 |
| Amazon App Tester / Live App Testing | BLOCKED by app-specific Amazon configuration |

Representative first and last pages for every locale were visually reviewed using the contact sheets in `worldwide-pdf/`. Full-size Arabic and Turkish pages and selected Arabic/Hindi/Japanese UI captures were inspected. Traditional Chinese was also rendered with Poppler. This is visual layout review, not linguistic approval. Middle pages have automated native rendering/privacy/bounds checks; they have not all received line-by-line human review.

Visual review found and fixed a Turkish document privacy notice orphaned on its own page, a clipped Japanese navigation label and screenshot capture occurring during native dialog fade-in. The final device suite and captures were regenerated after those fixes.

PDF fixtures are under `output/pdf/worldwide/`, including the device-generated manifest. They deliberately repeat localized work text to stress pagination and use fictional records. These are QA fixtures, not finished marketing examples. Local build/device logs are excluded from Git; reproducible test code, manifests and review artifacts are committed.

## Implemented in this milestone

Remaining language drafts, region-specific English US/Latin American Spanish wording, strict full-catalog validation, extended privacy-filtered CSV, explicitly loaded sharing presets, document replacement preserving links, transaction-safe photo selection, bounded EXIF-aware image decoding and synchronized vault-key creation. Cloudflare hosting was deployed using the user's approved CLI fallback after browser automation initialization failed.

## Amazon configuration search

No Carmaintro-specific public key was found in the project, downloaded files, attachments or the searched app-project/document locations. Other apps have public keys, which do not establish a Carmaintro association. No matching Amazon environment variable or shared-secret configuration was found in the inspected standard project configuration locations. Targeted connected Drive searches returned no matching files. The deployed Worker's secret list is empty. Browser automation initialization failed in both available runtimes, so an Amazon developer-console session could not be inspected.

The hosted endpoint is ready for configuration at `https://carmaintro-amazon-verification.lanraybanks.workers.dev/verify-amazon`. Amazon's approved catalog SKU, app-specific public key and server secret remain necessary. The app cannot take payment in its current configuration. No keys from another app were copied, no Amazon secret was fabricated, and no actual purchase/restore success is claimed.

Human translation review, broader devices/accessibility/voice QA, finished store screenshot compositions, final commercial limits, signing and submission review remain release requirements. Full voice commands/assistant, camera/OCR and comprehensive vehicle comparisons remain enhancements documented in `docs/KNOWN_LIMITATIONS.md`.
