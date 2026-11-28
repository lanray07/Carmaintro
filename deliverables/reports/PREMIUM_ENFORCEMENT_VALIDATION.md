# Premium enforcement — approved policy v1

The owner approved `docs/PREMIUM_RELEASE_POLICY.md` on 28 November 2026. The implementation targets 0.2.3/code 5; the installed 0.2.2 LAT build predates it until its update is verified.

## Boundaries

- Additional new vehicles require verified Premium. Archived vehicles count. A Room transaction checks the final insertion against the current database count, avoiding overlapping-save bypasses.
- Existing vehicle edits, all stored records/documents and backup restoration stay available without Premium, including data restored above the free limit.
- PDF/CSV writers check access again when their document-picker callback returns. Share checks access immediately before granting the file URI.
- Backup creation checks before its form/picker and before the export operation. Restore does not require Premium.
- The upgrade dialog uses Amazon's catalog price, purchase handler and Restore flow; it does not initiate purchases automatically. New policy copy has Codex-written drafts for all 17 languages/22 locale targets.
- The encrypted backup and PDF renderer remain independent storage/format components so preview and authenticated restore do not require a paid entitlement.
- A production Gradle configuration requires an explicit HTTPS production verification host; known sandbox and LAT hosts are rejected. Production publication remains unauthorized.

## Verification scope

Four JVM policy tests cover free/paid decisions and retained-data access. Physical QA tests cover transactional overlapping saves, existing edits above the limit, free preview with all export paths gated, additional-vehicle gating, backup-creation gating and restore-picker availability. File-picker probes intercept the Android intent and return cancellation, avoiding external writes in denied-path tests. Format-level encrypted restore is exercised separately by the backup regression tests.

Android's documented [activity interception API](https://developer.android.com/reference/android/app/Instrumentation.ActivityMonitor#onStartActivity(android.content.Intent)) is used by the probes. Paid UI behavior must also be checked against the actual Amazon-distributed build and existing verified entitlement; a Boolean in a policy test is not Amazon purchase evidence.

Local results: **40 JVM tests passed**, Android lint passed, and the final isolated-QA run passed **22 device tests**, including all three policy scenarios. Four production Gradle configuration probes passed; the accepted distinct HTTPS host was a syntax-only example, not a deployed service. See `qa-023-device-validation.json`, `qa-023-regression-device-tests.log` and `production-config-guard-validation.json`. Distributed paid-path QA remains pending; no new purchase is needed for the owner's existing lifetime entitlement.
