# Privacy notice — published 2 December 2026

The owner approved publication naming **Lanray** as operator and **banksmi@mail.com** as public privacy contact. The text below is generated from the deployed `docs/public/privacy.html`; no company suffix or registered address has been inferred. This product notice is not a legal-compliance certification. Ongoing regional legal and provider-arrangement review remains a release responsibility.

Public address: https://carmaintro-privacy.lanraybanks.workers.dev/privacy. HTTPS GET/HEAD, exact source content, response headers, Amazon URL persistence and navigation from the Amazon-distributed Fire build were verified on 2 December 2026. The full external notice is English; native privacy summaries and policy-link UI are localized drafts.

---

CARMAINTRO

# Privacy policy

Last updated: 2 December 2026

Carmaintro is provided by **Lanray**, the controller for personal information processed to operate the app. For privacy questions or requests, contact [banksmi@mail.com](mailto:banksmi@mail.com).

## Your vehicle records stay local

Carmaintro stores the vehicle profiles, mileage, maintenance, expenses, schedules, notes, estimates, photos and documents you choose to enter or import on your device. No Carmaintro account is required. Vehicle records and document contents are not automatically uploaded to Lanray or the purchase-verification service. The app has no advertising SDK, product analytics, location tracking, remote AI upload or automatic cloud recovery.

The record database relies on Android's app sandbox and device-storage protections; it is not separately encrypted by the app. Imported document originals use app encryption with a key held in Android Keystore. A suitable device screen lock helps protect your information.

## Reports, sharing and encrypted backups

You choose what to include in a resale report. Private notes are excluded from reports, but public titles, descriptions and selected document names can contain personal information. Review every page before saving or sharing. Exported PDFs and CSV files are unencrypted. Document originals are not attached to reports.

Encrypted backups contain your records, private notes and original documents. You choose the file destination and protect the backup with your own passphrase. That passphrase is not sent to the verification service and cannot be recovered by Lanray. Restoring a backup replaces local records after authentication and validation. Files you save to a cloud provider or share with another person are handled by your chosen destination and are outside the app's control.

## Amazon purchasing and service security

For a Premium purchase or restore, Amazon's SDK communicates with Amazon. Carmaintro sends Amazon account identifiers, receipt identifiers and the product identifier to Lanray's HTTPS verification service, hosted on Cloudflare Workers. The service checks the entitlement with Amazon and returns its result. It does not receive your vehicle records or documents. Carmaintro does not receive payment-card details.

Purchase identifiers support the Premium service you request. The service also processes connection IP addresses for rate limiting and protection against abuse. Where UK or EU data-protection law applies, necessary purchase verification supports performance of the service contract; security processing supports Lanray's legitimate interest in protecting that service.

## Optional voice and device services

Dictation starts only when you choose it and uses a speech provider installed on your device. That provider may process audio online under its own settings and policy. Carmaintro receives recognised text into an editable field, not an audio recording. Spoken report-readiness feedback uses the installed text-to-speech service. Voice availability depends on your device and language; touch entry remains available.

Your keyboard, operating system, speech provider and selected file or sharing providers may handle information under their own privacy terms.

## Retention and deletion

- Local records remain until you delete them. Use individual record/vehicle controls or **More → Delete all local data**. Uninstalling or clearing app storage also removes local data and can make encrypted documents unrecoverable. Android automatic app backup is disabled.

- Temporary decrypted document previews are removed when closed, or on the next app start after interruption. Generated report cache files are cleaned on a later app start once they are older than 24 hours.

- The verification service does not intentionally persist account/receipt identifiers or write them to application logs. Connection IP addresses are used for rate limiting in 60-second windows. Production rate limiting uses Cloudflare's managed edge counters. Sandbox and LAT fallback counters are kept in application memory; expired counters are pruned on subsequent requests or disappear when the runtime ends. Application observability logging is disabled in the supplied verification configuration. Hosting providers may separately process connection and operational information under their policies.

- Backups and exported/shared copies remain wherever you save or send them; deleting app data does not remove those copies.

- If you email support, Lanray receives your email address and message. Keep the information you send limited to what is needed. Support correspondence is retained as needed to resolve the request and handle applicable legal or security obligations.

## Providers and international processing

Amazon processes store-account and purchase information. Cloudflare provides the verification service's hosting and network infrastructure. Those providers, and device services you choose, may process information outside your country. Their privacy notices describe their processing; contact Lanray for information about applicable arrangements. Lanray does not sell your vehicle records or use purchase identifiers for advertising.

## Your choices and privacy rights

You can use the core record organiser without purchasing Premium, decline optional voice input, and delete or export your local records. Lanray cannot remotely read or recover vehicle records held only on your device. There is no Carmaintro account to close; Amazon account and purchase-management requests are handled through Amazon.

Depending on applicable law, you may have rights to access, correct, delete, restrict, object to processing of, or request a portable copy of personal information. Contact [banksmi@mail.com](mailto:banksmi@mail.com) to exercise applicable rights or raise a concern. Some information may need to be retained for legal or security reasons. You may also complain to your local data-protection authority, including the UK Information Commissioner's Office where applicable.

## Audience and changes

Carmaintro is intended for adults. This full notice is currently in English; localized privacy summaries are available in the app. Contact Lanray if you need help understanding the notice. Material changes will be reflected in an updated notice and, where appropriate, an in-app notice.

Privacy contact: [banksmi@mail.com](mailto:banksmi@mail.com) · Operator: Lanray
