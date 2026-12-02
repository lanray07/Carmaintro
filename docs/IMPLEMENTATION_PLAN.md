# Carmaintro implementation plan

The user's latest instruction makes the Vehicle Resale History Report the first development priority. The full master brief is preserved in MASTER_BRIEF.md. Native Android only; no website.

## Current release preparation — 2 December 2026

Private Amazon LAT 0.2.5 has verified restore, backup retention and resale exports. Candidate 0.2.6 targets API 36 and fixes the vehicle selector anchor; its separate production verifier and server-only secret are deployed. See PRODUCTION_026_PREPARATION.md for exact evidence and owner-controlled release gates. Historical milestone entries below retain their original scope.

## First integrated milestone

1. Kotlin / Compose / Room foundation with local vehicles and dated records.
2. Exact decimal running costs, currency isolation, odometer and fuel calculations.
3. Configurable maintenance schedules and recorded-status dashboard.
4. Resale PDF from a filtered, immutable snapshot; default exclusions; chronological records; local preview; explicit save/share.
5. Fire device build, persistence, calculation, redaction, PDF rendering and UI checks.
6. Record evidence and remaining release work without implying submission readiness.

## Subsequent release milestones

- Rich typed service/repair forms, relational parts, invoice and garage associations; vehicle photography; full document index and evidence links.
- Recurring and effective-dated schedules; configurable WorkManager notifications; regional inspection and warranty workflows.
- Fuel volume unit selection, expanded charging metadata, period comparisons, finance and valuation entry, quote scope matrix.
- Complete onboarding, validated backup/restore, optional app lock, document editing/capture.
- Full target-language translation, glossary review, RTL and expanded-text device testing.
- Voice command parser with confirmation, supported speech-provider matrix; deterministic assistant workflows.
- Amazon SDK / console SKU / entitlement verification / restore and sandbox tests.
- Original lifestyle artwork, localized real-device screenshots, verified metadata and store requirements.
- Accessibility, security, performance and multi-device release validation, approved signing and submission.

## Architecture — current

Single native Kotlin/Compose Android app module. Room v2 stores structured vehicle data and exports migration schemas; v1-to-v2 migration has physical-device evidence. Domain calculations, report snapshots, PDF/CSV exporters, encrypted document storage and portable backup are separate modules within the app. Database changes require non-destructive migrations.

The app uses INTERNET for Amazon purchasing and HTTPS receipt verification. There is no app account, advertising SDK, product analytics, Google Play dependency, remote AI or official vehicle lookup. Vehicle data and documents stay local unless the user explicitly saves/shares an export or uses an external speech provider. Amazon billing sends only account/receipt/SKU identifiers to a separate Cloudflare verifier. Sandbox, private LAT and production verification modes are distinct.

`qa` is an isolated application ID with purchasing unconfigured. It supports physical report/workflow instrumentation without replacing the Amazon-installed app. Owner signing material remains outside the repository.

## Current release position

Amazon private LAT 0.2.2/code 4 passed in-place installation, verified reacquisition, repeated Restore and cold-start recovery. This is not public production approval. The original icon, SKU and GBP 4.99 one-time base price are configured. Premium policy v1 is now owner approved and implemented in candidate 0.2.3, with distributed paid-path QA still pending. Public policy/controller details, owner signing backup and public submission authorization remain separate release dependencies.

On 28 November 2026, the owner deferred second-account testing and asked to progress. Account-switch and Amazon Kids parent-approval scenarios remain untested and documented; no additional account is required to continue development.

## Next implementation sequence

1. Resale preview accessibility: portrait, large text, long translations, RTL, reachable export controls and usable page area.
2. Close remaining first-use, record-editing and document workflows; retain existing data when entitlement verification is unavailable.
3. Prepare reviewable Premium enforcement and public privacy configuration, then obtain only the essential owner decisions needed to activate them.
4. Finish localized store assets and wording review, broader device/voice/accessibility checks and production verification configuration.
5. Production submission only after explicit owner authorization and documented remaining limitations.
