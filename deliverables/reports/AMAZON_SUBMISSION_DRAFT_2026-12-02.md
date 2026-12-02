# Amazon submission draft — 2 December 2026

## Saved in the console

- General information: Carmaintro, Transportation, approved public support email; 13 available language checkboxes matching implemented languages.
- Free app with optional one-time Premium entitlement; existing worldwide availability retained.
- Adult (18+) target audience; content-rating questionnaire marked Complete. No social posting/chat is hosted in the app; private local records and user-initiated document exports are distinguished from public UGC. This interpretation should be confirmed in Amazon review.
- All 15 offered description locales marked Complete: English US/Australia/UK/India, German, Spanish/Spanish Mexico, French, Italian, Japanese, Dutch, Polish, Portuguese Brazil/Portugal and Swedish. English India uses a UK-English draft; Spanish Mexico uses the Latin-American Spanish draft. Human regional/automotive review is pending.
- English US uses expanded resale-first copy. Other descriptions use generated localized resources with policy-v1 Free/Premium limits, report/evidence disclosures and purchase-verification privacy text.
- Both premium-v2 icon sizes (512 and 114 pixels) uploaded and displayed in the console. The existing opaque PNGs were accepted by its validator; acceptance does not establish final policy approval, including the documentation's transparency specification.
- Privacy questionnaire saved for review: account identifiers and purchase history for app functionality/security; IP addresses for rate limiting/security; optional speech-provider voice input for app functionality. Third-party transfer marked No under Amazon's processor/user-initiated-transfer exceptions. No Carmaintro account creation or account-deletion service is claimed; local-data deletion remains available in Preferences.

## Product corrections and supporting files

The new 0.2.5/code 7 candidate corrects six corrupted UI separators/date-range punctuation sequences and formats the latest-mileage metric using the active locale. The Amazon-installed 0.2.4 build and its user data have not been replaced. No additional purchase was made.

`StoreScreenshotTest` exercises the actual dashboard, privacy options and two resale-preview pages in each app locale, using a fictional vehicle in the isolated QA application. `tools/package_store_screenshots.py` validates screenshot dimensions, PNG readability and SHA-256 provenance. Native screenshots remain draft assets, not approved marketing compositions.

`docs/AMAZON_REVIEWER_GUIDE.md` describes the free preview, Premium/restore behavior and privacy/voice limitations. `docs/PRIVACY_POLICY_DRAFT.md` identifies missing owner information. The localized-copy generator now produces a structured Amazon draft package with length checks. Regenerate it after changing translated resources or Premium policy. The existing hosted workflow is retained; adding an automated metadata-staleness check would require GitHub workflow-write authorization, which is not needed for these app/listing updates.

## Verification

- Hosted CI resumed and passed for previously pushed 0.2.4 source: https://github.com/lanray07/Carmaintro/actions/runs/46909539555.
- Current local localization: 228 source strings, 22 targets, zero placeholder errors.
- Three delivery privacy tests, 43 server tests and three native resale PDF/CSV pairs (21 pages) passed.
- 0.2.5 device capture, JVM/lint and final pushed-commit CI: pending final result below.

## Remaining gates

1. Owner-confirmed legal controller identity, approved policy content and a real public privacy-policy URL. No placeholder URL was entered.
2. Human language/automotive review and approval of screenshots/listings, plus remaining broader-device, screen-reader and successful audio QA.
3. Full LAT encrypted-backup round trip, owner signing-key backup and final production build/configuration checks. Existing 0.2.4 restore/update-retention evidence remains valid for that build.
4. A dedicated production verifier and catalog activation; never publish the current LAT/sandbox configuration. Second-account/Kids testing remains owner-deferred.
5. Owner authorization for final public submission/publication and any required legal attestations. No public release or test-IAP promotion was performed.

Policy references reviewed: [Amazon user-data privacy](https://developer.amazon.com/docs/policy-center/user-data-privacy), [content policy](https://developer.amazon.com/docs/policy-center/understanding-content-policy), [store assets](https://developer.amazon.com/docs/app-submission/add-store-listing-information). Saved draft answers are not a compliance certification.
