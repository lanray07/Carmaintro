# Premium release policy — owner approved 28 November 2026

The SKU and GBP 4.99 one-time base price are already approved. The owner approved this exact feature split on 28 November 2026. Enforcement shipped to private LAT in 0.2.3/code 5, and the Amazon-distributed build passed the paid report export checks. See `deliverables/reports/PREMIUM_ENFORCEMENT_VALIDATION.md` for scope.

| Capability | Free | Verified Premium |
| --- | --- | --- |
| New vehicle profiles | One profile, counting archived profiles | Additional profiles, subject to device storage |
| Existing vehicles, records and imported documents | Read, edit, delete and archive; retained even after Premium becomes unavailable | Same |
| Manual maintenance, mileage, fuel and EV charging records | Included | Included |
| Essential schedules, inspection reminders and basic cost totals | Included | Included |
| Resale report settings and full preview | Included | Included |
| Save/share professional resale PDF and save CSV | Upgrade required | Included |
| Create a portable encrypted backup | Upgrade required | Included, within the documented 64 MB safety limit |
| Restore an existing portable backup | Included; authenticated restore must not strand existing data | Included |
| Delete local data, change language, voice fallbacks and accessibility | Included | Included |

Other implemented workflows stay available in this first policy. This intentionally avoids advertising unfinished advanced features or introducing additional limits before their product review.

## Enforcement and recovery requirements

- Check permission at the final save/share/create action, not only at its launch button.
- A failed or unavailable verification never grants new paid actions. Show Restore and the reason without an automatic repurchase.
- Existing records, documents and externally saved reports remain accessible. No data is deleted or silently truncated when a limit is reached.
- Restore is available without Premium. Restoring a backup containing multiple vehicles preserves every vehicle; subsequent new profile creation follows the normal limit.
- No recurring subscription, remote AI allowance or additional charge is introduced.
- The existing technical document, backup and local-storage limits remain applicable.
- Production builds must require an explicit approved policy configuration and production verification endpoint. Test/LAT configuration must never be promoted to production accidentally.

The current online-only entitlement verification remains a disclosed limitation. An offline purchasing error must direct users to restore verification; it must not lock their existing vehicle records.
