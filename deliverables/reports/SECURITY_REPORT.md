# Security and privacy review

Scope: first development milestone. This is a source review and targeted test plan, not a comprehensive penetration test or legal assessment.

Verified evidence: vault encryption/decryption device test, report snapshot/redaction tests, generated-PDF forbidden-value checks and merged APK permission inspection. The permission dump is retained as `APK_PERMISSIONS.txt`.

## Implemented controls

- No Internet permission, remote API credentials, analytics or advertising SDK in application source.
- Android automatic backup disabled. Local structured records use Room in private application storage; the database is not separately encrypted by the application.
- Imported attachments encrypted with AES-GCM and an Android Keystore key. Import bounded to 20 MB. UUID storage names prevent user filenames from becoming filesystem paths.
- Decrypted previews remain in private cache; closing removes them and startup removes interrupted document previews. Exported PDFs/CSVs are unencrypted and require an explicit save/share action.
- FileProvider is non-exported, grants temporary access to explicit report files and exposes only the report cache directory.
- Report renderer receives a filtered snapshot without private notes or underlying DAO objects. Sensitive identifiers, prices, filenames and vehicle photos require opt-in.
- CSV quotation and formula neutralization protect exported descriptions when opened in spreadsheet applications.
- Monetary input rejects negative values, ambiguous grouping and excess currency precision. Odometer inconsistencies require a documented exception.
- Room foreign keys and upserts preserve child history on vehicle edits and archiving. Deletes cascade through stored records.
- Reminder notifications avoid private vehicle details; speech remains optional and provider processing is disclosed before dictation.

## Remaining release work

NOT TESTED: full threat assessment, dependency security audit, fuzzed document parsers, low-memory image/PDF handling, root/backup threat assumptions, tamper tests, lifecycle interruption cleanup, privacy threat review and complete accessibility evaluation.

NOT TESTED: optional app lock, portable encrypted backup and restore, camera capture/OCR. These are not implemented in this milestone.

BLOCKED: Amazon receipt verification and monetization assessment require actual SDK/catalog/verification integration and sandbox setup. No purchases are accepted by this build.

Private document filenames and owner-entered descriptions can themselves contain personal data. Report options describe this and require review. Local deletion cannot revoke exported copies. Device loss or app removal can cause unrecoverable local data loss until portable backup is implemented.

Do not claim GDPR/UK GDPR compliance, end-to-end encryption, independently verified history or complete release security from this report.
