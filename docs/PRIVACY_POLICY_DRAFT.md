# Privacy policy draft — requires owner and legal review

Carmaintro stores the vehicle profiles, mileage, service and expense records, maintenance schedules and imported documents you enter on your device. No account is required. This development build includes no advertising SDK, product analytics, location tracking or automatic cloud upload.

Imported documents are encrypted with AES-GCM using a key held in Android Keystore. The local structured database is protected by the Android app sandbox and device storage protections; it is not separately application-encrypted. Protect the device with an appropriate screen lock. Optional app lock and portable encrypted backup have not been implemented. Android automatic backup is disabled.

When you open an encrypted document, Carmaintro creates a temporary decrypted preview in private cache. Closing the preview removes it; startup removes interrupted document preview files. Generated PDFs remain in private cache for up to 24 hours until startup cleanup. Saved or shared PDFs are unencrypted and may contain selected vehicle information. Review every page and the selected recipient or storage provider. External copies are outside Carmaintro's control.

Voice dictation uses a speech provider installed on your device. It may send audio to that provider according to its own settings and policy. Dictation is optional, starts only after your action, and fills an editable description; it does not automatically save records. Spoken feedback uses installed TextToSpeech services.

You can delete individual records and vehicles, or all local data in preferences. Deleting a vehicle deletes its linked local records and encrypted documents. Exported or shared copies are not deleted. Uninstalling or clearing the app also removes locally stored data and can make encrypted files unrecoverable. No cloud recovery service exists in this build.

No remote AI, OCR upload, official vehicle lookup or purchasing service is active in this development build. A future release must update this policy before introducing such processing.

The controller's legal name, address, support contact, applicable rights process, regional disclosures, retention commitments and published policy URL are release dependencies. This draft is not a legal compliance assessment.
