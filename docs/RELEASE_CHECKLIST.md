# Release checklist — current evidence, 2 December 2026

Checked items cover their stated scope only. The full master brief and public production release are not complete.

## Completed checks

- [x] Database v1-to-v2 migration and encrypted portable backup/restore regressions.
- [x] Original adaptive/themed icon and premium listing icons.
- [x] Structural localization: 230 source strings, 22 regional targets, 17 languages; native worldwide UI/PDF regression fixtures. Human wording review remains pending.
- [x] Resale release fixtures: three actual native PDF/CSV pairs, 21 pages, privacy, mixed-currency totals, selected photo, schedule units, evidence links and repeated disclosure checks.
- [x] Physical Fire API 28 regression: 13 passing tests; report and actual sandbox-restore targeted checks also passed.
- [x] JVM tests, Android lint, 48 Node verifier/Worker tests and three delivery privacy checks passed locally.
- [x] Approved one-time SKU and GBP 4.99 base price with Amazon regional equivalents.
- [x] Actual App Tester purchase, fulfillment, restore, cancellation and revocation; new client environment binding verified by a real sandbox restore.
- [x] Test-only IAP submission Approved; private LAT track is Test in-progress.
- [x] Owner signing key, signed LAT APK, signature verification and byte-identical Amazon download verification. Key/password stay outside Git.
- [x] Dedicated LAT Worker with real server-only Amazon shared key; separate sandbox/LAT/production modes, live preflight and mode-isolation tests.
- [x] Owner-approved tester consent/age and export certification, with a Carmaintro-specific tester group.

Evidence: `deliverables/reports/LAT_RELEASE_VALIDATION.md`, `AMAZON_SANDBOX_VALIDATION.md`, `lat-artifact-verification.json` and `resale-release-qa/validation.json`.

## Still required

- [x] Amazon-distributed LAT installation verified on Fire API 28: Amazon installer, non-debuggable, correct public key, LAT endpoint and sandbox disabled. Catalog, empty restore and checkout cancellation passed; these do not establish successful purchase.
- [x] Actual LAT purchase, manual Restore, empty restore and checkout cancellation on the Amazon-distributed 0.2.0 app.
- [x] Amazon-distributed 0.2.1: seven installation/configuration checks, reinstall entitlement recovery, manual Restore and two cold process restarts with no additional purchase.
- [x] LAT 0.2.1 offline error/online recovery and scoped entitlement reset/revocation, with public evidence.
- [x] 0.2.2 isolated QA: 14 device tests, including report settings/preview recreation, 22 locale targets and backup/migration regressions.
- [x] Signed 0.2.2/code 4 uploaded, download-back hash matched and Test 1 shows Test in-progress.
- [x] Amazon-distributed 0.2.2: in-place update, seven preflight checks, one approved reacquisition, two manual Restores and two cold process restarts.
- [ ] Actual provider duplicate callbacks/multi-page receipt streams remain unforced; deterministic production-helper tests cover their boundaries.
- [ ] Deferred by owner: account-switch testing; Amazon Kids parent approval also remains untested because no profile is available. No additional test account is required to continue development.
- [x] Owner-approved Premium policy v1 and candidate enforcement, with four JVM policy tests and three physical free-path/database checks.
- [x] Amazon-distributed 0.2.3: existing entitlement recovery, additional vehicle, PDF/CSV picker saves and share chooser. Paid backup form opens; full LAT backup export remains untested. Publication remains pending.
- [x] Amazon-distributed 0.2.4: seven preflight checks, two cold starts, two manual Restores, retained fictional vehicles/service record and byte-identical prior PDF/CSV exports. Regional speech label verified.
- [x] 2 December, actual LAT 0.2.4 encrypted-backup export/restore/re-export: complete authenticated record snapshots identical; both profiles and service retained; prior resale PDF/CSV hashes unchanged. No documents were present. Candidate 0.2.5 fixes password keyboard suggestions and settings-item operation lifetime; physical regression and keyboard checks passed. See `deliverables/reports/LAT_024_BACKUP_ROUNDTRIP.md`.
- [x] Hosted validation resumed on 2 December 2026: [run 46909539555](https://github.com/lanray07/Carmaintro/actions/runs/46909539555) passed for the previously pushed 0.2.4 source. Each later push still requires its own result.
- [x] Independently passphrase-encrypted signing-key/password backup stored in private Workers Free KV, downloaded with matching hash, and restored using owner-entered secure input. Keystore bytes, recovered store password, PrivateKeyEntry and signing certificate verified. Separate-machine recovery is not tested; the owner must retain the passphrase independently.
- [x] Owner-approved policy published with Lanray and banksmi@mail.com; URL saved in Amazon and opened from the distributed Fire app. Billing IDs/receipts are disclosed as collected.
- [ ] Applicable regional legal/disclosure review.
- [ ] Human automotive terminology review, screen readers, large fonts, portrait and broader supported-device QA. Console-selected compatibility is not device-test certification.
- [ ] Successful speech input/TTS and language availability on supported devices; current Fire speech fallback is tested.
- [ ] Remaining master-brief workflows, complete approved localized marketing screenshots/metadata and final brand/trademark review.
- [ ] Production verification endpoint/environment, release entitlement policy and exact distributed release checks.
- [x] Explicit public production submission/publishing authorization on 3 December 2026; owner separately approved production export/import certification.

Do not promote the LAT app or test IAP to public production merely because local tests or CI pass.

- [x] Private LAT 0.2.5/code 7 submitted with owner-approved export certification, installed through Amazon, and verified for code/resource provenance, Premium restore, wrong-passphrase rejection, complete record-retention snapshots, encrypted restore/re-export and new resale PDF/CSV saves. No vault documents were present in the live snapshot; broader document/device coverage remains separate.

- [x] Dedicated production verifier deployed, server-only secret configured with owner approval, missing rate limiter fails closed, live rejection preflight passed. Real production purchase and public catalog activation remain pending. See PRODUCTION_026_PREPARATION.md.

- [x] 0.2.6/API 36/Compose UI 1.8.3: ten native regressions on physical Fire API 28 and ten on an AOSP API 36 tablet emulator, including 200% report text, portrait/landscape, RTL, reachable final actions, report recreation and backup lifecycle/migration. This does not certify every supported device or audible speech.
- [x] Final signed LAT/production candidates verified for owner certificate, version, public key, target SDK, Compose runtime and separate endpoints.
- [x] Owner-approved production rate-limit privacy clarification published; live source and HTTP/security-header checks passed.
- [x] Private LAT 0.2.6/code 8 submitted with explicit owner export certification and now Test in-progress. Only the existing Carmaintro tester group and 12 Fire-tablet selections were retained.
- [x] Amazon-distributed 0.2.6/code 8 in-place update, executable provenance, manual/automatic Premium restore, cold-start recovery, authenticated full-record backup roundtrip and native resale PDF/CSV saves passed. Two vehicles/one service retained; no documents present. Owner approved £0 delivery and terms. See deliverables/reports/LAT_026_RELEASE_VALIDATION.md.

Current detailed evidence: `deliverables/reports/PRODUCTION_026_RELEASE_CHECKS.md`.


## 3 December 2026 — candidate 0.2.7

- [x] Correct generated-preview accessibility: expose actual drawn public text per page, bind it to the PDF hash/page count, and fail closed on missing/mismatched text. Exported PDFs remain untagged; successful screen-reader/audio operation remains unqualified.
- [x] Twelve physical Fire tests and eleven AOSP API 36 tests passed, including current-page semantics/privacy, large text, orientation, report recreation/export and backup regressions. Forty JVM tests and lint passed (zero errors).
- [x] Fresh native resale fixtures: three PDF/CSV pairs, 21 pages, filtered semantics and PDF-hash binding validated; PDF bytes match 0.2.6.
- [x] Regenerated 88 actual localized captures from 0.2.7 across 22 targets. Provenance rejects stale versions, wrong APKs, incomplete sets and modified captures. Human/marketing approval remains pending.
- [x] Live production verifier readiness/rejection checks repeated without real customer receipts.
- [x] Private LAT 0.2.7/code 9 submitted with owner-approved export certification; Amazon reports Test in-progress. Existing tester group and 12 Fire tablets retained.
- [x] Amazon-distributed 0.2.7 in-place update, installed-code provenance, manual/automatic Premium recovery, authenticated backup restore/re-export and resale PDF/CSV saves passed. Complete snapshot contents unchanged: two vehicles, one service, no schedules/documents. See deliverables/reports/LAT_027_RELEASE_VALIDATION.md.
- [x] Free-only infrastructure constraint recorded; R2 left inactive. Workers Free confirmed and a private recovery KV namespace created without public access or Worker bindings.
- [x] Owner-entered passphrase, encrypted KV upload/download hash match and actual restore/certificate verification completed. Only encrypted data was uploaded; temporary restored signing files were removed. See deliverables/reports/signing-recovery-validation.json.

See PRODUCTION_027_PREPARATION.md and deliverables/reports/production027-native-validation.json.

## 3 December 2026 — public production submission

- [x] Owner-approved production export/import certification and 0.2.7/code 9 submission; Amazon shows App Submission Under Review. Existing 12 Fire-tablet selections retained.
- [x] Existing one-time Premium entitlement promoted; production catalog shows Approved at GBP 4.99.
- [ ] Amazon review outcome, public availability and genuine production purchase/restore validation.

See deliverables/reports/PRODUCTION_027_SUBMISSION.md. Submission does not complete the outstanding language, accessibility, device, legal/brand or broader master-brief work.
