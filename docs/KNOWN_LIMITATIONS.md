# Known limitations and remaining implementation

This is a report-first development milestone. The complete master brief has **not** been implemented. Build success and the test evidence do not imply production or submission readiness.

## Records and specialist workflows

Vehicle profiles, dated categorized records, amounts, quantities, mileage, notes, explicit schedules and encrypted attachments persist locally. Specialist categories use a shared record form. They do not yet implement every service/repair/inspection/insurance/warranty/tyre/garage field in the master brief. In particular, relational parts and labour breakdowns, structured garage details, invoice associations, inspection outcomes/advisories, warranty coverage and expiry, tyre positions/pressures and insurance renewal workflows remain to be built.

Archiving preserves records and does not infer a sale date. The data model can retain an ownership end date, but a dedicated sale-date entry flow remains to be implemented. Manufacturer, model and vehicle identity are owner-entered and unverified. Vehicle classes, fuel types and transmission metadata need richer profile fields.

Schedules use explicit due dates and odometer thresholds. Recurrence, effective-dated rules, completion links, due-soon windows and interval-based scheduling remain incomplete. Background reminders are approximately daily and subject to device power restrictions. Actual background notification delivery and notification-denial behavior still need device tests.

## Costs, fuel and quotations

Recorded spending, currency separation, category breakdowns, periods, observed cost-per-distance, full-to-full fuel intervals and charging rates are implemented. Finance entry, estimated valuation entry, economic ownership dashboards and vehicle-to-vehicle comparison are incomplete. Depreciation/economic-cost arithmetic helpers are tested; those helpers alone do not constitute the full ownership workflow.

Fuel entry currently records litres and charging entry records kWh. US/Imperial gallon conversion factors exist in the tested calculation engine but are not exposed as complete entry preferences. Repair quotations can be recorded; a structured scope/parts/warranty comparison matrix and price-difference interface remain to be implemented.

## Reports and documents

The report includes selected record categories, ownership dates, odometer values and exceptions, source disclosures, optional amounts, schedules, optional vehicle photo and document-name index. It does not independently verify evidence or merge invoice contents. Advanced tables, linked evidence references, garage/invoice breakdowns, richer ownership analytics, manual page zoom gestures and reusable saved report configurations remain enhancements.

The selected vehicle-photo path is implemented but still needs end-to-end device tests with representative images, EXIF rotations, corrupt media and extreme sizes. Document import/open/delete and encryption are implemented; full rename, replace, search, camera capture, OCR and attachment-to-record relationships remain incomplete. Preview bitmaps are bounded, but parser fuzzing and hostile-document tests have not been performed.

Portable encrypted backup/restore and optional app lock are not implemented. Uninstalling/clearing the app can irreversibly lose locally stored records and attachment keys. Android automatic backup is disabled. Future schema versions require tested migrations; the current fresh database is version 1.

## Voice, AI and localization

Voice is limited to optional description dictation and explicit report-readiness speech. The tested Fire device has no recognition activity. The full localized command parser, voice navigation/onboarding, mechanic enquiry drafting, conversational assistant and remote AI are not implemented. No remote AI key or cloud processing is active.

English and French resource coverage is measurable; translation quality still requires review. Other target languages, regional terminology variants, RTL behavior, expanded-text layouts and language-specific speech compatibility are not complete. Translation staging and placeholder/plural validation tools do not replace human review or store-language qualification.

## Commercial release

Amazon SDK purchasing, entitlement validation, revoked purchases, catalog lookup, restore and sandbox tests are not implemented. Price, SKU and tier limits remain provisional. No payment is accepted by the development build.

Original icon/vector assets exist. The full lifestyle/illustration/promotional package, eight screenshots per approved listing locale, phone screenshot variants and approved localized store metadata are incomplete. Existing screenshots are QA captures of real implemented UI with fictional test data, not a finished store package.

Only the connected KFTRWI/API 28 configuration has device evidence. Other Fire versions, phones, portrait layouts, foldables, large fonts, screen readers, contrast auditing, crash/performance profiling and low-memory behavior need validation. Unsaved forms and view selections use transient state and may reset on activity recreation; persisted records survive. The GitHub Actions workflow is written but has not run on GitHub.

Release signing, privacy/support identity, brand clearance, official API permissions, legal review, marketplace qualification and commercial demand validation remain dependencies. Non-Amazon Android distribution requires a separate route because Amazon discontinued its third-party Android Appstore.

## Next priorities

1. Enrich the resale dossier with structured garage/invoice/parts relationships and test photo/document evidence flows.
2. Add a validated portable backup and restore workflow before relying on long-term local history.
3. Complete recurring maintenance, renewals, warranties, tyres and quote comparisons.
4. Complete and review the target-language resources and accessibility/device matrix.
5. Integrate and sandbox-test Amazon purchasing, then prepare approved signing and localized submission assets.
