# Carmaintro 0.2.7 release checks — 3 December 2026

## Resale correction and validation

Generated preview pages now expose their actual drawn public text to Android accessibility semantics, rather than only the page number. Page boundaries, selected fields and disclosures come from the PDF renderer's filtered snapshot. A local companion must match the PDF hash and page count; invalid/missing companions yield no borrowed text. Exported PDFs remain untagged, and imported documents do not gain text extraction or narration.

- Physical KFTRWI/API 28: **12 tests passed**, including the page-text privacy/current-page regression, five 200% text/orientation/compact-layout cases, report recreation, native export, two migration/backup cases, backup UI lifecycle and localized store capture.
- AOSP Android 16/API 36 tablet emulator: **11 tests passed**, covering the same suite except store capture. The emulator was stopped after completion.
- **40 JVM tests**, Android lint (**0 errors, 38 warnings**), **48 server/Worker tests**, **3 delivery tests**, and structural localization (**230 strings, 22 regional targets / 17 languages, zero placeholder errors**) passed.
- Three fresh native PDF/CSV pairs (**21 pages**) passed privacy exclusions, mixed currencies, selected photo, evidence references, page bounds, repeated disclosures, schedule units and new per-page text/hash checks. All three PDF byte streams match 0.2.6. English/Arabic/Japanese contact sheets and representative Poppler Arabic/Japanese pages were inspected; PyMuPDF's small complex-font thumbnails are not used alone to certify glyph rendering.
- **88 real localized screenshots** regenerated from 0.2.7. Completion metadata binds the installed QA APK, version/device/API and each image hash. Negative probes rejected old versions, wrong APK hashes, incomplete sets and modified capture hashes. Captures and translated wording remain drafts, without human marketing/language approval.

The initial new-test fixture mistakenly enabled provider inclusion while asserting its absence; it was corrected before the final full passing runs. An initial semantics-property compilation error was also corrected. Neither failed attempt is counted as a pass.

Evidence: `production027-native-validation.json`, `production027-capture-validation.json`, `resale-release-qa/validation.json`, `../store-assets/native-drafts/capture-provenance.json`, and `../sample-reports/production027-fire`.

## Signed candidates and prepared forms

Both 0.2.7/code 9 APKs passed owner-certificate, non-debuggable, public-key, minimum/target API, Compose runtime and separated verification-host checks. See `release-candidate-artifacts.json`. The older 0.2.6 signed files remain outside Git in the archive, with their original manifest preserved as `production026-release-candidate-artifacts.json`.

Amazon's production draft accepted the production APK/code 9 and displayed **Last saved**; it retains 12 Fire tablets and zero TV/automotive selections. Screenshot: `production027-draft-upload.png`. The private upcoming **Resale accessibility 0.2.7** draft also accepted the separate LAT APK/code 9, copied from Test 1 rather than the production draft. Only the existing Carmaintro tester group is selected; export certification is unchecked pending owner approval. Screenshot: `lat027-draft-upload.png`.

Production draft release ID: `amzn1.devportal.apprelease.ed8dba9a53bb4ca881d199798f81619d`.

Private LAT draft release ID: `amzn1.devportal.apprelease.37510cb7746a4a63a569f3282f318c81`.

No new purchase, public submission or test-IAP promotion occurred. Upload acceptance is not Amazon review approval. A production download-back event did not arrive, so no download-back hash match is claimed. Reviewer instructions are prepared locally; unsaved instructions did not persist through reload while certification remained unchecked.

The live production verifier repeated readiness, malformed-input rejection, wrong-method and unknown-route checks, and rejected a deliberately invalid synthetic receipt. No genuine production purchase was attempted. See `production027-verifier-preflight.json`.

## Remaining owner and release work

After reviewing R2, the owner requires free subscriptions only. R2 was left inactive; Workers Free was verified and a private recovery KV namespace created without public access or Worker binding. The owner created the encrypted bundle locally. Upload/download hashes matched; restoration from that downloaded copy produced a byte-identical keystore, valid recovered store password and the expected PrivateKeyEntry/certificate. Temporary restored signing files were removed. No unencrypted signing material or passphrase was uploaded. This closes the off-device backup/current-account recovery check; separate-machine recovery remains untested. See `signing-recovery-validation.json` and `docs/SIGNING_RECOVERY.md`.

Private LAT export certification/submission and exact distributed 0.2.7 update/restore/data-retention checks remain pending. The actual installed application remains LAT 0.2.6. Human language/marketing review, actual speech/screen-reader coverage, applicable legal/brand assessment, outstanding master-brief workflows and explicit final public release/catalog authorization remain separate. Hosted CI verifies each push independently of these local checks.
