# Privacy policy draft — requires owner and legal review

Prepared for owner review on 2 December 2026. Do not publish this draft with missing controller information or use a placeholder URL in the store.

- Data controller/legal operator: **owner confirmation required**. The console's developer display name alone does not establish the legal controller.
- Public privacy-policy URL: **owner confirmation/publication required**.
- Public support contact: **banksmi@mail.com**, as approved by the owner.
- Receipt verification host: Cloudflare Workers. The production service configuration, provider retention settings and applicable international-transfer disclosures still require review.

## Records, documents and backups

Carmaintro stores the vehicle profiles, mileage, service and expense records, maintenance schedules and imported documents you enter on your device. No account is required. This development build includes no advertising SDK, product analytics, location tracking or automatic cloud upload.

Imported documents are encrypted with AES-GCM using a key held in Android Keystore. The local structured database is protected by the Android app sandbox and device storage protections; it is not separately application-encrypted. Protect the device with an appropriate screen lock. Optional app lock is not implemented. Android automatic backup is disabled. You can explicitly export a portable encrypted backup protected by your own passphrase. Carmaintro cannot recover that passphrase. The backup includes private notes and original document contents; protect both the file and the passphrase. Restore replaces local records only after authentication and validation.

When you open an encrypted document, Carmaintro creates a temporary decrypted preview in private cache. Closing the preview removes it; startup removes interrupted document preview files. Generated PDFs remain in private cache for up to 24 hours until startup cleanup. Saved or shared PDFs are unencrypted and may contain selected vehicle information. Review every page and the selected recipient or storage provider. External copies are outside Carmaintro's control.

Voice dictation uses a speech provider installed on your device. It may send audio to that provider according to its own settings and policy. Dictation is optional, starts only after your action, and fills an editable description; it does not automatically save records. Spoken feedback uses installed TextToSpeech services.

You can delete individual records and vehicles, or all local data in preferences. Deleting a vehicle deletes its linked local records and encrypted documents. Exported or shared copies are not deleted. Uninstalling or clearing the app also removes locally stored data and can make encrypted files unrecoverable. No cloud recovery service exists in this build.

No remote AI, OCR upload or official vehicle lookup is active. Amazon purchasing is configured for App Tester and the private LAT release. When purchasing is used, the Amazon SDK communicates with Amazon and the app sends Amazon user, receipt and SKU identifiers to the configured receipt-verification service over HTTPS. It sends no vehicle records or documents. The owner must identify the service operator, hosting region, retention and lawful basis before enabling this service for release. The supplied service does not intentionally persist receipts or log receipt identifiers. In-memory IP rate-limit counters use 60-second windows and expired entries are pruned on subsequent requests; hosting and proxy retention require a separate configuration review. An internet connection is needed for purchase verification.

The controller's legal name, address, support contact, applicable rights process, regional disclosures, retention commitments and published policy URL are release dependencies. This draft is not a legal compliance assessment.
