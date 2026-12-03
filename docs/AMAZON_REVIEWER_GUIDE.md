# Amazon reviewer notes — draft

Carmaintro is a local vehicle record organiser for Fire tablets. No Carmaintro login, official vehicle database or remote AI service is required. The current Amazon-distributed 0.2.7/code 9 build is private LAT. It adds page-specific accessibility text to generated resale previews. Existing-account installation, purchase restore, encrypted backup roundtrip, record retention and resale exports passed; public production billing remains untested.

## Review the resale workflow without purchasing

1. Create the first vehicle profile with fictional details. Choose its currency and distance unit.
2. Add a service record, public description, date, odometer reading and optional cost. Private notes are stored separately.
3. Choose **Prepare resale report**. Review the record/time selection and disclosure. Sensitive fields are off by default; titles and descriptions must still be reviewed for personal information.
4. Generate the preview. Inspect every page, including history, recorded costs and evidence references. Change pages or zoom as needed. The preview is available without Premium. Candidate 0.2.7 exposes each generated page's drawn public text in Android accessibility semantics, including its disclosure. This is not PDF/UA tagging and does not add narration or text extraction for imported PDFs.
5. Premium enables PDF saving/sharing and CSV saving. External copies are unencrypted. Document originals are not attached to the report. Reports contain owner-entered information and do not certify vehicle condition or history.

## Premium and restore

- Entitlement SKU: `carmaintro_premium_lifetime`, one-time purchase; no recurring subscription.
- Free: one new vehicle profile, core records, reminders, basic totals and report previews.
- Premium: additional profiles, PDF save/share, CSV exports and encrypted-backup creation.
- Existing records and encrypted-backup restoration remain accessible without Premium, including data above the free vehicle limit.
- Use **Restore purchases** for the currently signed-in Amazon account. Verification requires internet access. No credit-card details are handled by Carmaintro.
- The dedicated production verifier is configured; production catalog approval and genuine distributed production verification are still required. Do not use the sandbox/LAT verifier for public sale.

## Privacy, voice and device limitations

Vehicle records and encrypted document originals remain local unless explicitly exported/shared. Purchase verification processes Amazon account/receipt identifiers; the Cloudflare service uses IP addresses for rate limiting. Optional dictation launches the installed speech provider, which may process audio online; no speech provider is available on the tested Fire tablet, so touch entry is the tested fallback. Spoken report readiness is a short announcement, not report narration.

Preferences support device-language selection or a manual language override, local-data deletion, and backup restoration. Languages are translation drafts. Physical evidence covers KFTRWI/API 28; other hardware, screen-reader interaction and actual speech audio remain unqualified. The app is not designed for Fire TV remote navigation.

Before production submission, attach the final signed production build, public privacy policy and approved localized screenshots. Owner/legal attestations and final publication are separate release steps.

Privacy notice: https://carmaintro-privacy.lanraybanks.workers.dev/privacy (owner-approved production clarification published and verified 3 December 2026). The app opens it from More. See `deliverables/reports/LAT_027_RELEASE_VALIDATION.md` for distribution-specific results and limits.
