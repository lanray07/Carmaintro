# Premium enforcement — approved policy v1

The owner approved `docs/PREMIUM_RELEASE_POLICY.md` on 28 November 2026. Enforcement is implemented in 0.2.3/code 5, now installed through Amazon's private LAT.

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

Local results: **40 JVM tests passed**, Android lint passed, and the final isolated-QA run passed **22 device tests**, including all three policy scenarios. Four production Gradle configuration probes passed; the accepted distinct HTTPS host was a syntax-only example, not a deployed service. See `qa-023-device-validation.json`, `qa-023-regression-device-tests.log` and `production-config-guard-validation.json`.

## Actual distributed paid checks

The Amazon-installed 0.2.3/code 5 passed all seven installation/configuration checks and automatically verified the existing lifetime entitlement. Two fictional vehicles (`qaone`, `qatwo`) saved successfully, confirming additional-profile access. A fictional service entry (`qaserviice`, including the literal spelling typed during QA) was saved on `qatwo`.

The native document picker saved a two-page PDF and one-record CSV. Both actual files were pulled for inspection: vehicle, description, date, ten CSV columns, page bounds and disclosure on every PDF page passed `tools/validate_lat_paid_exports.py`. Share opened the system PDF chooser and was cancelled without choosing a recipient. Paid encrypted backup creation opened its passphrase form and was cancelled; a complete backup export through LAT is still untested. These checks required no new checkout or entitlement reset.

Evidence: `lat-023-paid-export-validation.json`, `lat-023-installed-preflight.json` and `deliverables/amazon/lat-evidence/lat-023-*.png`. The two fictional profiles and their export files remain on the tablet; 0.2.4 update continuity and Restore subsequently passed as detailed in `LAT_024_RESTORE_RETENTION.md`. No owner records were overwritten. Separate-account and Kids-profile tests remain deferred as instructed.
