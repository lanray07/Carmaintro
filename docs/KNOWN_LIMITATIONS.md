# Known limitations and remaining implementation

The complete master brief has **not** been implemented. Test results do not establish production or store readiness. See `MILESTONE_2_VALIDATION.md` for current evidence; older delivery reports concern the earlier milestone.

## Implemented development workflows

Vehicle profiles, records, itemised labour/parts/tax costs, public work descriptions, garage/invoice fields, inspection outcomes/advisories, warranty terms/expiry, tyre measurements, renewal schedules, quote scope comparison and evidence links persist locally. Sale-date entry archives the vehicle and preserves its history. Profile fields include vehicle/powertrain/transmission/jurisdiction and owner-entered finance/valuation estimates. Fields remain owner-supplied and unverified. Not every specialist field from the brief is implemented.

Recurring schedules advance from actual completion date and mileage, creating a service record; one-time schedules are removed while the record remains. Effective-dated recurrence policies, due-soon windows and all background notification permission/delivery scenarios remain incomplete. Background checking is approximately daily and subject to device restrictions.

Recorded costs, currency separation, time filters, per-distance costs, full-to-full fuel consumption including US/Imperial gallon entry, charging rates, quote price differences and estimated ownership costs are implemented. Comprehensive vehicle-to-vehicle comparison remains incomplete. Finance estimates require the owner to avoid recording interest twice; valuation is an estimate, not a market valuation.

## Reports, documents and backup

Reports include selected history, public work/provider details, optional invoice references, itemised costs, evidence references, disclosures, ownership period, optional photo and document index. Private notes have no renderer path. Filenames and public text may contain personal data and require review. There is no independent verification, signature or roadworthiness certification. Original invoice contents are not merged into reports. Saved sharing presets are implemented; advanced zoom gestures remain an enhancement.

Documents support encrypted import, open, delete, search, rename, record linking and replacement with preserved links. Camera capture and OCR remain incomplete. Shared bounded photo decoding supports EXIF rotation; representative device checks are included. Hostile-file fuzzing and broad low-memory testing remain pending.

Portable backup uses passphrase-derived AES-GCM encryption. Device tests cover linked-document roundtrip, authentication failures and tampering. Restoration replaces local data only after validation. Android automatic backup remains disabled; passphrases cannot be recovered. Optional app lock is absent. Database version 2 has a tested non-destructive migration from version 1. Backup capacity is capped at 64 MB and individual documents at 20 MB. Preferences and purchased entitlements are not included in backups.

## Localization and voice

Draft resources now cover all 17 requested languages and 22 regional targets, including Arabic and both Chinese scripts. Structural coverage is measured with inherited resources and plural/placeholder checks. Native report and UI tests exercise all target locales. Human terminology review, screen-reader testing, regional wording review and finished store screenshots/metadata remain release work. Translations are drafts, not language certification.

Voice is limited to optional description dictation and report-readiness speech. The tested Fire tablet lacks a recognition activity; touch fallback works. Successful speech input, audible TTS, language availability and broader device support need testing. Voice commands/onboarding/navigation, mechanic enquiry drafting, conversational assistant and remote AI remain incomplete. No remote AI processing is active.

## Purchasing and release

Amazon SDK 3.0.9 purchase/restore callbacks, catalog prices and server receipt verification are implemented. Carmaintro's console app, entitlement, approved GBP 4.99 base price and app-specific public key are configured. Actual App Tester catalog retrieval, purchase/fulfillment, restore, cancellation and revoked-entitlement rejection passed on KFTRWI/API 28 against the deployed Cloudflare sandbox verifier. See `deliverables/reports/AMAZON_SANDBOX_VALIDATION.md`. The sandbox Worker uses a generated sandbox secret. A separate LAT Worker is configured with the real shared key and explicitly accepts beta receipts from production RVS. The IAP is TEST-only Approved; the signed LAT release is Test in-progress, with verified Amazon-distributed installation. Actual LAT purchase and manual Restore succeeded on 0.2.0. Its first cold-start refresh timed out and manual retry recovered. The private 0.2.1 recovery update has been submitted but must pass distributed cold-start testing before the defect is closed. No public production release was submitted. Production activation, pending approval, offline retries, duplicate callbacks, empty/paginated restores, in-session account switching and reinstall remain device QA work. Premium limits/enforcement remain pending; development workflows remain open for testing. Session-based access requires online verification; signed offline entitlements are absent. Do not release the current sandbox or LAT build/configuration for public sale.

Only KFTRWI/API 28 has device evidence. Other Fire/Android versions, phones, portrait layouts, foldables, large fonts, screen readers, performance/crash profiling and low-memory behavior need testing. Unsaved forms can reset on activity recreation. No remote monitoring, analytics, cloud recovery or official vehicle API is configured.

Original adaptive/themed icon assets, a premium icon package and worldwide native UI/report QA captures exist. The full illustration/promotional package, eight approved screenshots per listing locale, phone variants and final localized metadata remain incomplete. QA screenshots show real UI with fictional data, not finished marketing packages. Trademark clearance, commercial demand, legal review, privacy controller details, owner signing-key backup and public production submission remain dependencies. A release key and signed LAT APK now exist, and LAT is active; this is not public Appstore approval.
