# Distributed LAT 0.2.7 validation — 3 December 2026

The owner approved the private 0.2.7/code 9 update and Amazon export/import certification, including standard encryption. The prepared update was submitted once. Amazon transitioned from **Test submitted** to **Test in-progress**, retaining the existing Carmaintro tester group and 12 Fire tablets, with no TV or automotive selections. Public production submission and paid-catalog promotion were not performed.

## Installation and Premium restore

The Fire Appstore detail page offered **Update**, then **Open**. The existing app was updated without uninstalling or clearing data. Read-only SDK verification confirmed version 0.2.7/code 9, target API 36, Amazon installer, non-debuggable configuration, sandbox disabled, expected public key and LAT endpoint. Installed executable DEX and compiled resources match the signed upload despite Amazon container resigning. Evidence: `lat027-installed-preflight.json`.

Premium recovered automatically after update. Manual **Restore purchases** transitioned through checking to verified access. An explicit process stop/start recovered Premium automatically again. No new checkout, purchase, charge, entitlement reset or account switch was performed.

## Record retention and encrypted restore

A fresh 0.2.6 baseline was exported before updating. Its encrypted copy authenticated successfully. A post-update 0.2.7 backup had byte-identical decrypted ZIP contents, including the complete records JSON. The snapshot contains two fictional vehicles and one service, with zero schedules and documents.

The fresh 0.2.7 backup was restored through the app's document picker and masked passphrase field. The UI reported **Backup operation completed**. A second export authenticated and had byte-identical complete archive contents to both earlier snapshots. Both profiles and the service remained visible after cold process restart. No attachments were present, so this distributed check establishes no attachment-restoration coverage.

## Resale report

The retained vehicle's report generated successfully. Both native preview pages were reviewed. New PDF and CSV files were saved through Android's document picker. The PDF has two pages, the retained vehicle/service, generated date, source/privacy statements and repeated history disclaimer. Both saved PDF pages were rendered and visually inspected with no visible clipping or overlap. The CSV has one data row and ten columns; its bytes match the prior export. Earlier 0.2.6 PDF/CSV files remain unchanged. The generated date explains the new PDF's differing hash.

Machine-readable results and hashes: `lat027-update-retention.json`. Amazon status evidence: `lat027-submitted.png` and `lat027-in-progress.png`.

Encrypted backups, QA passphrase and exported files remain outside Git in the owner's private QA directory. The temporary passphrase transfer file was removed and its UI variable cleared. No receipt/account identifiers, invitation tokens or passphrases are included in the committed evidence.

## Remaining scope

No binary defect was found in these checks. They establish existing-account private LAT update/restore behavior, not public production purchasing. Second-account/Kids scenarios remain owner-deferred. Human language/marketing review, phone coverage, successful audible speech and screen-reader testing, legal/brand review, public submission and production purchase verification remain separate gates. Exported PDFs remain untagged. Signing recovery has independently passed encrypted off-device storage and current-Windows-account restore; separate-machine recovery remains untested.
