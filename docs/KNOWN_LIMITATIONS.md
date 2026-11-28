# Known limitations and remaining implementation

The complete master brief has **not** been implemented. Test results do not establish production or store readiness. See `MILESTONE_2_VALIDATION.md` for current evidence; older delivery reports concern the earlier milestone.

## Implemented development workflows

Vehicle profiles, records, itemised labour/parts/tax costs, public work descriptions, garage/invoice fields, inspection outcomes/advisories, warranty terms/expiry, tyre measurements, renewal schedules, quote scope comparison and evidence links persist locally. Sale-date entry archives the vehicle and preserves its history. Profile fields include vehicle/powertrain/transmission/jurisdiction and owner-entered finance/valuation estimates. Fields remain owner-supplied and unverified. Not every specialist field from the brief is implemented.

Recurring schedules advance from actual completion date and mileage, creating a service record; one-time schedules are removed while the record remains. Effective-dated recurrence policies, due-soon windows and all background notification permission/delivery scenarios remain incomplete. Background checking is approximately daily and subject to device restrictions.

Recorded costs, currency separation, time filters, per-distance costs, full-to-full fuel consumption including US/Imperial gallon entry, charging rates, quote price differences and estimated ownership costs are implemented. Comprehensive vehicle-to-vehicle comparison remains incomplete. Finance estimates require the owner to avoid recording interest twice; valuation is an estimate, not a market valuation.

## Reports, documents and backup

Reports include selected history, public work/provider details, optional invoice references, itemised costs, evidence references, disclosures, ownership period, optional photo and document index. Private notes have no renderer path. Filenames and public text may contain personal data and require review. There is no independent verification, signature or roadworthiness certification. Original invoice contents are not merged into reports. Saved presets and advanced zoom gestures remain enhancements.

Documents support encrypted import, open, delete, search, rename and record linking. Replacement, camera capture and OCR remain incomplete. Photo EXIF rotation, corrupt/extreme media, hostile-file tests and broad low-memory testing are pending.

Portable backup uses passphrase-derived AES-GCM encryption. Device tests cover linked-document roundtrip, authentication failures and tampering. Restoration replaces local data only after validation. Android automatic backup remains disabled; passphrases cannot be recovered. Optional app lock is absent. Database version 2 has a tested non-destructive migration from version 1. Backup capacity is capped at 64 MB and individual documents at 20 MB. Preferences and purchased entitlements are not included in backups.

## Localization and voice

English/French resources and Codex-written Spanish, German, Italian, Brazilian/European Portuguese, Dutch and Swedish drafts exist. Structural coverage is measured across 22 regional targets with inherited resources and plural/placeholder checks. Polish, Arabic, Hindi, Japanese, Korean, Simplified/Traditional Chinese, Turkish and Indonesian string drafts remain. Human terminology review, RTL qualification, expanded-text and screen-reader testing, region-specific wording and all-language screenshot/store assets are incomplete. Translations are drafts, not language certification.

Voice is limited to optional description dictation and report-readiness speech. The tested Fire tablet lacks a recognition activity; touch fallback works. Successful speech input, audible TTS, language availability and broader device support need testing. Voice commands/onboarding/navigation, mechanic enquiry drafting, conversational assistant and remote AI remain incomplete. No remote AI processing is active.

## Purchasing and release

Amazon SDK 3.0.9 purchase/restore callbacks, localized catalog prices and server receipt verification are implemented. Server tests use mocked upstream responses. The default build cannot charge. The owner confirmed no catalog or verification backend is configured. The approved SKU, app public key, server-only shared secret and HTTPS deployment are essential prerequisites to Amazon sandbox/LAT tests. Premium limits and enforcement need final configuration; development workflows remain open for testing. Session-based access requires online verification; signed offline entitlements are absent.

Only KFTRWI/API 28 has device evidence. Other Fire/Android versions, phones, portrait layouts, foldables, large fonts, screen readers, performance/crash profiling and low-memory behavior need testing. Unsaved forms can reset on activity recreation. No remote monitoring, analytics, cloud recovery or official vehicle API is configured.

Original icon/vector assets and English/French QA screenshots exist. The full illustration/promotional package, eight approved screenshots per listing locale, phone variants and final localized metadata remain incomplete. QA screenshots show real UI with fictional data, not finished marketing packages. Trademark clearance, commercial demand, final pricing, legal review, privacy controller details, signing, store accounts and external submissions remain dependencies. No release has been submitted or approved.
