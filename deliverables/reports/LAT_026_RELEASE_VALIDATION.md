# Distributed LAT 0.2.6 validation — 2 December 2026

The owner approved Amazon's £0 delivery and displayed terms. Amazon's delivery page reported successful delivery to the connected Fire tablet. Its Appstore library retained stale version text; opening Carmaintro's detail page exposed **Update**. The existing application was updated through Amazon without uninstalling or clearing data.

## Results

- Installed 0.2.6/code 8, target API 36, on physical KFTRWI/API 28. Amazon installer, non-debuggable configuration, sandbox disabled, expected public key and LAT verifier confirmed. Installed DEX and compiled resources match the final signed upload despite Amazon container resigning. See `lat026-installed-preflight.json`.
- Existing Premium recovered automatically. Manual **Restore purchases** returned the verified state. After an explicit process stop/start, Premium recovered automatically again; paid backup and resale export remained accessible. No checkout, new purchase, charge, entitlement reset or account switch was performed.
- Exported a fresh encrypted backup through Android's document picker. Authenticated decryption and full parsed-record comparison against the retained 0.2.5 post-restore backup matched: two vehicles, one service, zero schedules and zero documents.
- Restored that fresh 0.2.6 backup through the actual app. The UI reported **Backup operation completed**. A second picker export decrypted successfully and matched the entire record snapshot and archive document bytes. No document attachments were present, so this distributed test does not establish attachment restoration coverage.
- Both fictional vehicle profiles and the service remained visible after the cold process restart. Existing PDF/CSV files in Downloads retained their recorded hashes, including the original PDF and the distinct PDF exported by 0.2.5.
- Opened the restored vehicle's resale report, reviewed both preview pages, and saved fresh PDF and CSV files through the native picker. The PDF contains two pages and the retained vehicle/service; the CSV has one data row and ten columns. Both PDF pages were rendered and visually inspected: clear typography, page numbers, source/privacy disclosures and no visible clipping or overlap. All report actions, including spoken-readiness control, were above the navigation bar.

Machine-readable evidence: `lat026-update-retention.json`. Screenshots: `lat026-premium-auto.png`, `lat026-premium-restore.png`, `lat026-backup-restored.png`, `lat026-cold-start-premium.png`, `lat026-resale-preview.png`.

Encrypted backups, generated QA passphrase and exported files remain outside Git in the owner's private QA directory. A temporary passphrase transfer file was deleted and its UI variable cleared. Evidence contains no receipt IDs, Amazon account IDs, invitation tokens or passphrases.

## Scope

No defect was found requiring a new binary. These checks concern the existing account's private Amazon LAT distribution, not public production billing. Second-account/Kids scenarios remain deferred by the owner. Physical phone coverage, human translation review, successful speech output, screen-reader certification, off-device signing recovery, final production catalog activation and public submission remain separate release gates.
