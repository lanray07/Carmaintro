# Carmaintro

Native Kotlin / Jetpack Compose vehicle recordkeeping for Fire tablets and compatible Android devices. The first integrated milestone prioritizes a privacy-controlled Vehicle Resale History Report. This repository is under development and is **not ready for store submission**.

## Run

Requirements: JDK 17, Android SDK platform 36, SDK build tools, and an API 26+ device or emulator. Set `ANDROID_HOME` or put your SDK path in the ignored `local.properties` file. Gradle may download the required SDK where its license is already accepted.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:lintDebug :app:assembleRelease
python tools/localize.py
```

On macOS/Linux use `./gradlew`. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. Release builds are **unsigned** until an owner-controlled signing configuration is supplied. Owner signing material stays outside Git. On the configured Windows owner account, `tools/build_lat.ps1` builds a private LAT candidate and `tools/build_production.ps1` builds a separate production candidate. Neither submits an app. See [signing recovery](docs/SIGNING_RECOVERY.md) for the remaining owner-controlled backup step.

## Architecture

- `Data.kt`: Room entities, foreign keys, DAO upserts and observable local storage.
- `Domain.kt`: decimal-safe money, unit conversions, fuel/charging calculations, maintenance thresholds, and report snapshot privacy filtering.
- `ReportPdf.kt`: native offline PDF layout, cover, coverage summary, paginated chronology, provenance, running-cost totals and document index.
- `ReportCsv.kt`: CSV export of the same selected rows with quotation and spreadsheet formula protection.
- `DocumentVault.kt`: AES-GCM document encryption using an Android Keystore key. Explicit opening creates a temporary decrypted file for viewing; close removes it, and startup clears interrupted document previews.
- `Reminders.kt`: opt-in daily WorkManager checks against saved dates and mileage. Device background restrictions may delay checks. No mechanical safety assessment.
- `MainActivity.kt`: adaptive navigation, vehicle/record forms, cost summaries and breakdowns, report controls, local rendered preview, SAF saving and explicit sharing.

Vehicle recordkeeping is local and requires no account or cloud upload. The optional Amazon purchase verification flow requires internet access and the separate server in `server/`; it sends only Amazon account and receipt identifiers. No analytics, advertising or vehicle lookup API is included. Room is the source of truth. Destructive migration fallback is deliberately absent.

## Reports

Create a vehicle, save dated records and choose **Prepare resale report**. Select a period and sections, review privacy options, generate a preview, inspect its pages, then save or share. The preview defaults to a full page, with a zoom-to-width option. Registration, VIN, purchase price, individual amounts and document names are excluded by default. Private notes have no renderer path. Public work descriptions and provider fields require review for personal details. Titles are user text and require review for personal details. PDFs are unencrypted exports; copies saved outside the app cannot be revoked by deleting local data. Report totals derive from included rows and cannot retain a stale aggregate after filtering. The extended CSV uses the same filtered public snapshot. Sharing choices can be saved and loaded explicitly; sensitive defaults remain off. Document replacement preserves record links and photo references. Photo decoding is bounded and honours EXIF orientation.

The report is an owner's record summary, not an independent history check, mechanical inspection or roadworthiness certificate. No garage signatures or verification stamps are generated.

## Localization and voice

All 17 requested interface languages have draft resources across 22 regional targets, including Arabic RTL and separate Chinese scripts. Each target has 227 strings and both plural resources with validated placeholders. See [localization status](docs/WORLDWIDE_LOCALIZATION.md). Human language review, voice-provider qualification and finished store packages remain separate release requirements. ISO date entry is explicit; output dates, numbers and currency use the active locale.

Speech dictation uses an available device recognition activity, fills the description and requires explicit saving. A speech provider may process audio online; the UI explains this before launch. Touch entry remains available. Report readiness feedback uses installed TextToSpeech voices. Availability depends on the device and language. These are limited voice features, not the full planned command assistant.

## Monetization

Premium pricing, SKU and limits are provisional. The Amazon SDK client and receipt verification service are implemented, with purchase/restore callbacks and server receipt checks. The Cloudflare Worker is deployed and live configuration guards are verified. Amazon catalog credentials and Amazon sandbox testing remain incomplete. The default build takes no payment and does not simulate a purchased entitlement. See [Amazon setup](docs/AMAZON_PURCHASING.md). Existing records must stay accessible if Premium becomes unavailable. No ongoing paid AI entitlement is promised.

## Current development work

Structured work details, itemised costs, evidence links, recurring schedule completion, sale archiving, ownership estimates and encrypted portable backup have been added. Database version 2 includes a non-destructive migration. Migration and backup tests passed on the connected Fire tablet. See [current validation](docs/MILESTONE_2_VALIDATION.md). Prior delivery reports describe the earlier English/French milestone; they are not proof of all newer source changes. The current application is not production-ready.

Run server checks with `node --test server/amazon-verification.test.mjs` (27 verifier and Cloudflare adapter checks passed locally). Android validation uses `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:connectedDebugAndroidTest :app:lintDebug`; connected tests require a compatible device. Build artifacts and local environment files are excluded from Git.

## Delivery and limitations

See `docs/IMPLEMENTATION_PLAN.md`, `docs/KNOWN_LIMITATIONS.md`, `docs/RESEARCH_AND_DECISIONS.md` and `deliverables/reports/RELEASE_READINESS.md` for scope, evidence and remaining work. The full brief is preserved in `docs/MASTER_BRIEF.md`. Prototype-grade or incomplete features must not be represented as production-ready. Do not submit, publish or provision paid services without the owner's authorization.
