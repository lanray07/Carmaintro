# Carmaintro implementation plan

The user's latest instruction makes the Vehicle Resale History Report the first development priority. The full master brief is preserved in MASTER_BRIEF.md. Native Android only; no website.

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

## Architecture

Single Android Gradle app module with separated domain, Room data, PDF renderer, encrypted document vault and Compose UI. Room Flow feeds the ViewModel. Core storage is local; no network permission, backend, account, ad SDK, analytics, API key or Google Play dependency. PDF renderer can only see the filtered report snapshot. Database version 1 schema is exported; future changes require explicit migrations (no destructive fallback).

## Provisional decisions

Brand, palette, one-time Premium pricing, SKU and tier limits are proposals. No real purchasing is enabled. No assertion of trademark clearance, current legal compliance, official vehicle API authorization, global compatibility or commercial demand is made.
