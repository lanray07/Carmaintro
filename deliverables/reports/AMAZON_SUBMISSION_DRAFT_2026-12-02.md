# Amazon submission draft — 2 December 2026

## Saved in the console

- General information: Carmaintro, Transportation, approved public support email; 13 available language checkboxes matching implemented languages.
- Free app with optional one-time Premium entitlement; existing worldwide availability retained.
- Adult (18+) target audience; content-rating questionnaire marked Complete. No social posting/chat is hosted in the app; private local records and user-initiated document exports are distinguished from public UGC. This interpretation should be confirmed in Amazon review.
- All 15 offered description locales marked Complete: English US/Australia/UK/India, German, Spanish/Spanish Mexico, French, Italian, Japanese, Dutch, Polish, Portuguese Brazil/Portugal and Swedish. English India uses a UK-English draft; Spanish Mexico uses the Latin-American Spanish draft. Human regional/automotive review is pending.
- English US uses expanded resale-first copy. Other descriptions use generated localized resources with policy-v1 Free/Premium limits, report/evidence disclosures and purchase-verification privacy text.
- Both premium-v2 icon sizes (512 and 114 pixels) uploaded and displayed in the console. The existing opaque PNGs were accepted by its validator; acceptance does not establish final policy approval, including the documentation's transparency specification.
- Four native screenshots uploaded per image locale, with the resale report and history first: all 11 offered image locales marked Complete after a page reload. Every inherited English screenshot was replaced with the matching localized app capture. English India uses the UK-English capture; Spanish Mexico uses Latin-American Spanish. The other app locales have assets in the repository, but this console offers no matching image slots. `amazon-draft-locale-status.json` records the saved draft state. No production release was created.
- Privacy questionnaire saved for review: account identifiers and purchase history for app functionality/security; IP addresses for rate limiting/security; optional speech-provider voice input for app functionality. Third-party transfer marked No under Amazon's processor/user-initiated-transfer exceptions. No Carmaintro account creation or account-deletion service is claimed; local-data deletion remains available in Preferences.

## Product corrections and supporting files

The new 0.2.5/code 7 candidate corrects six corrupted UI separators/date-range punctuation sequences and formats the latest-mileage metric using the active locale. At draft preparation the installed build was 0.2.4. It was subsequently updated through Amazon to 0.2.5 after owner approval; see the final validation report. No additional purchase was made.

`StoreScreenshotTest` exercises the actual dashboard, privacy options and two resale-preview pages in each app locale, using a fictional vehicle in the isolated QA application. The final 3m 17s run passed all 22 locales and waits for rendered page images rather than loading placeholders. `tools/package_store_screenshots.py` validated all 88 screenshots, their dimensions, PNG readability and SHA-256 provenance. Native screenshots remain draft assets, not approved marketing compositions. These captures precede the later backup-panel changes in the same unreleased candidate; the four captured screens are unaffected.

`docs/AMAZON_REVIEWER_GUIDE.md` describes the free preview, Premium/restore behavior and privacy/voice limitations. `docs/PRIVACY_POLICY_DRAFT.md` identifies missing owner information. The localized-copy generator now produces a structured Amazon draft package with length checks. Regenerate it after changing translated resources or Premium policy. The existing hosted workflow is retained; adding an automated metadata-staleness check would require GitHub workflow-write authorization, which is not needed for these app/listing updates.

## Verification

- Hosted CI resumed and passed for previously pushed 0.2.4 source: https://github.com/lanray07/Carmaintro/actions/runs/46909539555.
- Current local localization: 230 source strings, 22 targets, zero placeholder errors.
- Three delivery privacy tests, 47 server tests and three native resale PDF/CSV pairs (21 pages) passed.
- 0.2.5: 40 JVM tests passed; Android lint passed with 38 warnings and no errors. Hosted CI for the first source push passed: https://github.com/lanray07/Carmaintro/actions/runs/46911381617. The later backup changes and final asset push require their own validation.
- Actual installed LAT 0.2.4: encrypted export, authenticated restore and a second export completed. Full decoded snapshots were identical: two fictional vehicles, one service record and no documents. Existing resale PDF/CSV hashes were unchanged. Files and the DPAPI-protected passphrase remain outside Git. See `LAT_024_BACKUP_ROUNDTRIP.md`.
- Candidate 0.2.5 requests password keyboard input with autocorrect disabled and keeps backup operations/feedback outside disposable settings-list items. The physical failed-restore lifecycle regression passed, as did two targeted backup/migration tests. A manual Fire keyboard check showed no suggestion strip with the candidate password field. These fixes subsequently passed the distributed 0.2.5 checks.

## Remaining gates

1. Owner approved publication naming Lanray and banksmi@mail.com. The real policy URL is now published, verified and saved in Amazon; no placeholder was entered. Regional legal review remains.
2. Human language/automotive review and approval of screenshots/listings, plus remaining broader-device, screen-reader and successful audio QA.
3. Owner signing-key backup, distribution-specific LAT validation of candidate 0.2.5 and final production build/configuration checks. Existing 0.2.4 restore/update-retention and record-backup round-trip evidence remains valid for that build; LAT vault-document retention is not established by the empty-document snapshot.
4. A dedicated production verifier and catalog activation; never publish the current LAT/sandbox configuration. Second-account/Kids testing remains owner-deferred.
5. Owner authorization for final public submission/publication and any required legal attestations. No public release or test-IAP promotion was performed.

Policy references reviewed: [Amazon user-data privacy](https://developer.amazon.com/docs/policy-center/user-data-privacy), [content policy](https://developer.amazon.com/docs/policy-center/understanding-content-policy), [store assets](https://developer.amazon.com/docs/app-submission/add-store-listing-information). Saved draft answers are not a compliance certification.

## Final local validation after privacy-link changes

All four targeted physical QA tests passed on KFTRWI/API 28: resale export, failed-restore lifecycle/data retention and two backup/migration cases. The regenerated native PDF/CSV fixtures passed all checks across 21 pages. Forty JVM tests, Android lint (39 warnings, no errors), three delivery checks, 47 server checks and localization structure checks (230 strings, 22 targets, no placeholder errors) passed. The static privacy Worker bundle passed its Wrangler dry run. The full external notice is English; native privacy/link translations are drafts. The owner subsequently approved publication and private LAT submission. The live policy URL and distributed Fire navigation passed; see `LAT_025_RELEASE_VALIDATION.md`.

Private LAT 0.2.5 is now Test in-progress and installed through Amazon. The completed restore, backup-retention and resale-export checks are recorded in `LAT_025_RELEASE_VALIDATION.md`. No public production release or IAP promotion was submitted.
