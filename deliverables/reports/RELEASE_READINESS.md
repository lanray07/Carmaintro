# Carmaintro release readiness — 27 November 2026

> Historical milestone evidence below. Current worldwide/report/Cloudflare results are in [WORLDWIDE_VALIDATION.md](WORLDWIDE_VALIDATION.md). This table does not describe every newer change.

Latest 28 November update: private LAT 0.2.3 added the approved Premium policy and accessible resale-preview layout, with 40 JVM and 22 physical QA tests passing. The actual Amazon-distributed build verified the existing entitlement and passed additional-vehicle, PDF/CSV saving and share-chooser checks. The 0.2.4 regional speech-label correction passed seven targeted physical cases; its signed private LAT submission is Test in-progress. See [PREMIUM_ENFORCEMENT_VALIDATION.md](PREMIUM_ENFORCEMENT_VALIDATION.md) and [LOCALIZATION_024_QA.md](LOCALIZATION_024_QA.md). Public production remains unsubmitted; human language/accessibility review and the other documented release requirements remain open.

Subsequent 0.2.4 distributed checks passed: in-place update, seven preflight checks, two cold starts, two manual Restores and retained fictional vehicles/service history/saved exports. See [LAT_024_RESTORE_RETENTION.md](LAT_024_RESTORE_RETENTION.md). GitHub pushes now work, but hosted CI dispatch is rejected with HTTP 422, “Actions has been disabled for this user”. The full local CI commands passed; hosted CI is not certified. See [CI_RECOVERY_024.md](CI_RECOVERY_024.md).


**Overall status: BLOCKED. The full master brief is not complete and this build is not ready for Amazon submission.**

The delivered scope is a native, offline-first, report-first development milestone. It provides real local records and a working resale-document workflow. It is not a finished commercial application. `docs/KNOWN_LIMITATIONS.md` lists remaining implementation separately from external dependencies.

## Verified milestone

- Kotlin / Compose application with adaptive navigation, vehicle creation/edit/archive/delete, categorized dated records, original vector branding and local Room persistence.
- Decimal-safe recorded expenses with separate currencies, period filters, category breakdowns, cost-per-observed-distance, full-to-full fuel calculations and charging rates.
- Explicit date/mileage maintenance schedules; recorded status always distinguished from mechanical condition.
- AES-GCM attachment vault using Android Keystore; local import/open/delete paths.
- Resale PDF from selected stored records: cover, ownership overview, chronology, odometer exceptions, coverage, provenance on every page, optional costs, schedules, vehicle photo and document index. Sensitive identifiers, prices, filenames and photos are opt-in. Private notes are excluded.
- Report totals derived from included rows, including after filtering. Currency precision and HALF_UP rounding are explicit.
- Native PDF preview with full-page/zoom modes, page loading states, accessible page labels, bounded bitmap allocation and explicit save/share. CSV uses the same selected record rows and neutralizes spreadsheet formulas.
- English and French resources, manual/device language selection, development-time translation staging, placeholder/plural validation and a target-locale matrix.

## Evidence and artifacts

Source workspace: `D:/App Projects/Carmaintro`.

Collected files are inventoried with actual byte sizes and SHA-256 hashes in `deliverables/DELIVERABLES_MANIFEST.csv`. Portable source excludes local SDK configuration, environment secrets, caches and signing keys.

| Item | Status | Evidence / practical limit |
|---|---|---|
| Native source project | PASS | Compiled source and portable source archive under `deliverables/android/` |
| Debug APK | PASS | `deliverables/android/debug/Carmaintro-debug.apk`; installed/launched on the connected Fire tablet |
| Unsigned release APK | PASS | `deliverables/android/release/Carmaintro-release-unsigned.apk` |
| Production-signed release | BLOCKED | Owner-controlled signing configuration and release qualification required |
| Build and Android lint | PASS | Completed Gradle runs; final collection command logged in `FINAL_BUILD_AND_TESTS.log`; lint warnings are retained, not suppressed |
| JVM tests | PASS | 16 test cases; exact counts in test XML and `test-summary.json` |
| Device tests | PASS | Five tests on KFTRWI/API 28: persistence/archive, encrypted vault, native multipage PDF, English journey, French journey |
| Device coverage | PASS | Only the observed KFTRWI, API 28, build PS7331.4463N, landscape 1920×1200 configuration |
| Additional devices, portrait, large fonts, screen readers | NOT TESTED | Requires a broader compatibility/accessibility matrix |
| Mileage/unit arithmetic | PASS | Exact mile/km and US/Imperial gallon factors; zero-distance and documented-exception handling implemented |
| Full odometer correction/replacement workflow | NOT TESTED | Input validation exists; complete replacement/import/lifecycle scenarios remain |
| Fuel and EV arithmetic | PASS | Valid full-to-full intervals, partial fills, charging cost per kWh and insufficient-data handling |
| Recorded running costs | PASS | £245.80 total; £2,949.60 annualised estimate; £0.30725 unrounded per mile; currency isolation |
| Full economic ownership workflow | NOT TESTED | Depreciation/economic helpers are tested; finance/valuation entry and comparison dashboards are incomplete |
| Maintenance thresholds | PASS | Explicit date OR mileage and missing-interval behavior tested; no manufacturer intervals invented |
| Background reminder delivery | NOT TESTED | Opt-in WorkManager implementation exists; device power/permission/delivery scenarios remain |
| Garage quote comparison engine | NOT TESTED | Quotation records exist; structured scope comparison and price-difference interface are incomplete |
| Resale PDF generation/privacy/pagination | PASS | Seven-page standard and French PDFs, ten-page stress PDF, rendered PNGs and content validation under `pdf-validation/` |
| Report count/total consistency | PASS | Standard samples: 34 × £180 = £6,120. Stress sample: 35 × £180 = £6,300. Regression test covers filtering |
| PDF and CSV save through SAF | PASS | Actual saved files retrieved and reopened; `export-qa/verification.json` and saved confirmation screenshot |
| PDF share chooser | PASS | Android ChooserActivity opened from the generated file URI; no recipient selected |
| Delivery to an external recipient | NOT TESTED | No message or external transfer performed |
| Vehicle-photo and full evidence flows | NOT TESTED | Implemented opt-in path; representative image/EXIF/corrupt-media and complete document relationship tests remain |
| Official vehicle data | BLOCKED | No authorized integration or account/license configured; core app needs none |
| OCR | NOT TESTED | Not implemented; no OCR results or confirmations are simulated |
| Voice unavailable fallback | PASS | No recognition activity on the tested Fire tablet; editable touch entry remained functional |
| Successful speech recognition | BLOCKED | Tested device lacks a recognition provider; other providers/devices/locales need testing |
| TextToSpeech playback | NOT TESTED | Explicit feedback path exists; audible output and language availability require testing |
| Full voice assistant / generative AI | NOT TESTED | Not implemented; ordinary deterministic calculations are not marketed as an AI assistant |
| English/French resource and placeholder coverage | PASS | `deliverables/localization/coverage.json`; this is structural coverage, not human linguistic approval |
| Other target languages / RTL qualification | NOT TESTED | Not implemented/reviewed; no fully-supported-language claim |
| Human translation and safety terminology review | BLOCKED | Appropriate review required before release |
| Actual localized QA screenshots | PASS | Four captured scenes each in English and French, with device/version manifest |
| Eight approved store screenshots per locale | NOT TESTED | Finished store packages, phone variants and approved marketing compositions are not complete |
| Original icon/vector assets | PASS | Editable SVG, PNG icons, adaptive/monochrome resources and custom line icons |
| Full illustration/lifestyle/marketing asset package | NOT TESTED | Not complete |
| Amazon purchasing / restore / receipt verification | BLOCKED | SDK/catalog/backend integration and sandbox validation remain; no payment is taken |
| Privacy/security targeted checks | PASS | Snapshot privacy tests, vault encryption/decryption tests, no Internet permission or production secrets in source |
| Full security, legal and automotive release assessment | NOT TESTED | No claim of GDPR/UK GDPR compliance, vehicle certification or independently verified history |
| Brand, pricing, SKU and demand validation | BLOCKED | Provisional proposals; final trademark, marketplace and commercial review required |

## Reproduce

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest :app:testDebugUnitTest :app:lintDebug :app:assembleRelease --continue --console=plain --max-workers=2
python tools/localize.py
python tools/validate_reports.py
python tools/screenshot_manifest.py
python tools/package_delivery.py
```

The report validation script expects the documented deterministic device-generated fixtures. It normalizes font ligatures before text checks, verifies disclosure on every page, checks forbidden private test tokens and verifies fixture counts/totals. PDF PNGs and contact sheets are provided for visual review. The deliberately long-description fixture is a pagination stress case, not a claim about a real vehicle.

Final screenshot stabilization was verified separately in `FINAL_SCREENSHOT_QA.log` (five device tests passed). The application source/APKs were unchanged in that capture-only rerun. The final lint report contains no errors and retains 21 warnings (dependency updates, KTX/KAPT recommendations, an SDK guard and backup-rule guidance). They have not been hidden or treated as a full release-security approval. Merged APK permissions were inspected in `APK_PERMISSIONS.txt`: no Internet or microphone-recording permission is requested by the app.

Earlier failed builds and tests are retained as historical logs. They found and led to fixes for resource wiring, a source brace, JUnit method return types, asynchronous preview assertions, currency precision, filtered-report totals and preview image transitions. Use the final verified run and current XML results to assess delivery.

## Remaining release requirements

Complete specialist record workflows, recurring maintenance and renewals, backup/restore, structured quote comparison, full ownership/finance UI, all target-language resources and reviews, remaining voice/assistant workflows, billing integration, comprehensive device/accessibility/security tests, original marketing assets, approved store metadata and screenshots, legal/support identity, release signing and submission authorization.

No official registry lookup, fake garage confirmation, manufacturer-approved stamp, invented service interval, diagnostic safety score or resale-value guarantee is generated. No application has been submitted or published.
