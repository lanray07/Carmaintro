# Production preparation 0.2.7 / code 9

This candidate follows the verified private LAT releases. On 3 December 2026 the owner approved public production submission and Amazon export certification. Amazon now reports App Submission Under Review for code 9; the promoted one-time Premium entitlement reports Approved at GBP 4.99. Public availability and genuine production purchasing remain unverified. See deliverables/reports/PRODUCTION_027_SUBMISSION.md.

## Resale accessibility correction

Previously, generated report previews exposed only a page number to Android accessibility services because each page was a rendered bitmap. The renderer now records the text it actually draws, per page, from the existing filtered `ReportSnapshot`. Headers, selected public fields, split long descriptions and the repeated disclosure follow the PDF's page boundaries. The preview exposes the current page's text alongside its localized page number.

The local companion is bound to the PDF's SHA-256 and page count. Missing, malformed, oversized or mismatched companions yield no text rather than borrowing content from another PDF. Original document contents and database/private fields are never queried by this path. The companion remains in the generated report cache and follows its existing expiry cleanup; PDF/CSV sharing sends only the selected export. This does not add PDF/UA tagging, imported-PDF text extraction, report narration or a claim of successful VoiceView/TalkBack testing.

## Store assets

`StoreScreenshotTest` now emits a completion manifest with the installed QA APK hash, version, device/API and each capture's hash. Packaging compares these with current source/build metadata and rejects incomplete, stale, duplicate or modified capture sets. Its obsolete hard-coded 0.2.5 requirement has been removed. Captures are actual localized app UI with fictional records; human terminology and marketing approval remain separate.

## Distribution and signing recovery

The owner approved private LAT 0.2.7 and export certification on 3 December. Resale accessibility 0.2.7 (release amzn1.devportal.apprelease.37510cb7746a4a63a569f3282f318c81) was submitted once and now reports Test in-progress, retaining signed LAT code 9, 12 Fire tablets, no TV/automotive selections and only the existing Carmaintro tester group. The Fire Appstore offered Update and installed code 9 in place. Installed DEX/resources match the upload. Manual purchase restore and automatic cold-start Premium recovery passed. Authenticated backups before/after update and after actual restore have identical archive contents; two vehicles and one service remained. A fresh two-page resale PDF and one-row/ten-column CSV saved successfully. See deliverables/reports/LAT_027_RELEASE_VALIDATION.md. Previous signed APKs remain outside Git for provenance.

The production track's previously empty draft accepted the separately signed 0.2.6 production APK on 3 December. Its manifest showed code 8 / target API 36, with 12 Fire tablets, zero Fire TV and zero automotive selections. It was subsequently replaced with the final separately signed 0.2.7 production candidate; the console confirms Version Code 9 and Last saved. See production027-draft-upload.png. Reviewer instructions are prepared in `AMAZON_REVIEWER_GUIDE.md`; the console did not retain unsaved instructions after reload while export certification was unchecked. No export certification, public submission or IAP promotion was accepted.

The owner reviewed R2 and requires free subscriptions only. R2 was not activated. Workers Free was confirmed active, and a dedicated private KV namespace was created without a Worker binding or public endpoint. The owner-entered encrypted bundle was uploaded/downloaded with matching hashes, restored from that remote copy, and verified for byte-identical keystore, valid recovered store password and the expected PrivateKeyEntry/certificate. Temporary restored signing files were removed. See `SIGNING_RECOVERY.md` and `deliverables/reports/signing-recovery-validation.json`. Separate-machine recovery has not been tested.

## Remaining gates

- Local validation is complete: 12 Fire and 11 API 36 native tests, 40 JVM tests, lint with zero errors, 48 server checks, three delivery checks, 230 strings / 22 locale targets, 88 current captures, and final signed LAT/production artifact verification. Hosted CI verifies each resulting push independently of these local checks.
- Private LAT submission, distributed update/restore/data retention and resale exports are complete for the existing account and recorded fixture. No documents or schedules were present in that distributed snapshot; broader isolated native regressions are documented separately.
- Approved localized marketing/terminology, successful audio and screen-reader/device coverage, applicable legal/disclosure and brand review. The signing backup/current-account restore gate is complete; the owner retains responsibility for the independent recovery passphrase.
- Amazon production review/public availability and genuine production purchasing/restore after availability. Public submission and the existing Premium entitlement promotion were completed with owner authorization on 3 December.

The full original master brief remains incomplete as recorded in `KNOWN_LIMITATIONS.md`. Passing the stated checks does not certify complete production readiness.
