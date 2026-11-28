# LAT billing edge checks — 28 November 2026

These results concern the private Carmaintro Test 1 track, not public production approval.

## Observed on Amazon-distributed 0.2.1 (code 3)

- Offline Restore: showed a recoverable purchasing error and released the busy state. No active entitlement was granted without verification.
- Connectivity restored, then Restore: Premium became active again.
- Owner-authorized reset of the single Carmaintro tester's Test 1 entitlements: Amazon displayed its reset success message.
- Restore after reset: displayed “No active Premium purchase found for this Amazon account.”

Public evidence: `deliverables/amazon/lat-evidence/lat-edge-*.png` and `lat-edge-reset-confirmed.jpg`. Tester contact details and invitation tokens are excluded.

## Deterministic client checks

Nine JVM tests exercise the production purchase-attempt and receipt-page helpers: duplicate/wrong/late callback rejection, a missing callback releasing the wait after 120 seconds, stale timer cancellation, explicit cancellation, duplicate receipts with a later cancellation, account isolation, empty pages, bounded pagination and atomic receipt limits. The purchase timeout never automatically repeats a financial action; Restore recovers an order that completed after the timeout.

These helper tests do not establish that Amazon delivered duplicate callbacks, multi-page receipts or a pending approval on the physical device.

## Unavailable provider scenarios

The owner confirmed no second Amazon account or Amazon Kids profile is available. Real in-session account switching and parent-approval/pending purchases remain untested. Do not infer these results from the helper tests or App Tester simulations. No additional account or child profile was created. On 28 November 2026 the owner explicitly deferred second-account work and requested progress with the next steps; no further account setup is required for ongoing development.

## Reacquisition

The owner authorized one reacquisition of the same lifetime entitlement under the same Amazon terms, with a maximum additional charge of GBP 4.99. It was performed once on the Amazon-distributed 0.2.2/code 4 update. The catalog showed GBP 4.99; Amazon immediately displayed “Your purchase is complete”, and server-verified Premium became active. No second Verify and Pay screen appeared. Two manual Restore attempts and two cold process restarts each recovered verified Premium, without retrying a purchase. The actual final billed amount was not independently confirmed. See `lat-022-device-validation.json` and `lat-022-*.png`.
