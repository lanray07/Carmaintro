# Actual LAT 0.2.4 encrypted-backup round trip — 2 December 2026

The installed app remains Amazon-distributed 0.2.4/code 6 (`com.amazon.venezia`, KFTRWI/API 28). No app uninstall, data clear, account switch, entitlement reset or purchase occurred.

## Verified

1. Existing Premium was visibly verified. Export through Android's document picker completed.
2. A private recovery copy was pulled before any restore. Authenticated AES-GCM decryption with the generated passphrase succeeded. The version-2 archive contained two fictional vehicle profiles, one service entry and no documents. Vehicle names were absent from the encrypted bytes.
3. The same backup was selected in the installed LAT app and restored successfully. The keyboard was closed before confirming the legacy dialog. Both profiles and the service record remained visible; Premium remained verified.
4. A second export completed. Android created a distinct `(1)` file. Both backups authenticated, and their complete decoded JSON objects were identical, including all record fields and identifiers. Different encrypted hashes are expected because each export generates a fresh salt and nonce.
5. Existing `Carmaintro-history.pdf` and `.csv` hashes were identical before and after restore. They were not overwritten or shared.

Evidence is in `lat024-backup-qa/`: export/restore screenshots, retained-profile/service screenshots, authenticated-file verification and the complete-snapshot comparison summary. The encrypted files and DPAPI-protected passphrase are under the owner's private `.carmaintro/qa` directory, outside the repository. DPAPI recovery requires the current Windows account/profile; this is not a portable signing-key backup.

## Issues found and candidate fixes

The legacy password field masks text but still permits keyboard suggestions. Candidate 0.2.5 requests a password keyboard with autocorrect disabled; the Fire keyboard showed no suggestion strip during a non-secret test entry. See `candidate-password-keyboard.png`. This does not certify every third-party keyboard.

The legacy failed-passphrase attempt lost its visible result while the settings item/keyboard layout changed. It is not counted as a successful native authentication-error UX check. Candidate 0.2.5 keeps the operation scope, busy state and feedback at the app-screen level, so removing a settings-list item cannot cancel the job or erase its result. The new physical-device regression removed the panel during a wrong-passphrase restore, observed completion/error feedback after remount and asserted that all live vehicle IDs were unchanged. It passed. The two targeted migration/authenticated-backup tests also passed; the first combined run had a JUnit return-type error in the new test, which was corrected before its successful rerun.

## Limits

The actual LAT snapshot contained no imported vault documents, so this round trip does not establish LAT document/photo retention. The isolated backup test covers document re-encryption and photo-reference remapping. There was no deliberate edit/delete between the two exports; complete authenticated snapshot equality establishes preservation for the records actually present, not recovery from every failure scenario. Second-account and Kids/parent-approval tests remain owner-deferred.

Candidate 0.2.5 still needs distribution-specific LAT validation before public release. No public app release or IAP promotion was submitted.
