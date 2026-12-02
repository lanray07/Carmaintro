# Amazon-distributed LAT 0.2.5 — 2 December 2026

The owner approved privacy publication and this private LAT submission with Amazon's export/encryption certification. Amazon accepted **Resale and backup polish 0.2.5**, then displayed **Test in-progress**. Only the existing **Carmaintro Resale Report LAT** group was selected; the 12 Fire-tablet selections were retained. No public release, public IAP promotion, entitlement reset or new purchase occurred.

## Privacy publication

Published https://carmaintro-privacy.lanraybanks.workers.dev/privacy on the existing Cloudflare account. GET and HEAD returned 200; downloaded HTML exactly matched the approved source. Restrictive CSP, no-referrer and nosniff headers were present. The URL persisted after saving and revisiting Amazon App Setup. Both the isolated QA app and the actual Amazon-installed 0.2.5 opened the live notice in Fire's Silk browser. Evidence: `privacy-publication-verification.json`, `privacy-fire-navigation.png`, `lat025-privacy-fire-navigation.png`.

The full hosted notice is English; native summaries/link labels are translated drafts. Publication approval is not a legal-compliance certification or regional language review.

## Installation provenance

The tablet updated using Amazon's **UPDATE** control, with no sideload, uninstall or app-data clear. Read-only preflight verified version **0.2.5/code 7**, Amazon installer, non-debuggable build, sandbox disabled, LAT verifier endpoint, absence of the sandbox URL and the matching Amazon public key. The installed APK differs from the uploaded APK after Amazon processing; **both executable DEX files and compiled resources are byte-identical to the final signed upload**. Evidence: `lat025-installed-preflight.json`, `lat025-code-provenance.json`.

The developer-console Download control did not produce a usable browser download event. This remains recorded in the draft history; installed code/resource comparison independently established the distributed build's source provenance.

## Purchasing and recovery

- Existing Premium verified on update launch and again after one forced-stop/cold-start cycle.
- Two manual **Restore purchases** actions completed, with Premium visibly verified afterward. No new checkout was started.
- Both existing fictional vehicle profiles and the service entry remained visible.
- A deliberately incorrect backup passphrase was rejected. The password keyboard had no suggestion strip, the keyboard closed on confirmation, and the error remained visible after scrolling.
- A new encrypted export authenticated and decoded to the **entire same record object** as the 0.2.4 pre-update baseline.
- The correct passphrase then restored that 0.2.5 snapshot successfully. A second new export authenticated and again matched the entire pre-update snapshot, including every record field and ID: **two vehicles, one service, zero documents**.
- Prior saved PDF and CSV hashes remained unchanged. Original backups and passphrase protection remain outside Git; the temporary plaintext transfer file was deleted and process environment cleared.

Evidence: `lat025-update-retention.json`, `lat025-restore-verified.png`, `lat025-cold-restore-verified.png`, `lat025-retained-profiles.png`, `lat025-retained-service.png`, `lat025-wrong-passphrase-feedback.png`, `lat025-backup-restore-success.png`, `lat025-export-success.png`.

## Resale workflow after restore

Generated a two-page resale preview from the retained service, navigated to chronological history and exercised zoom-to-width. New PDF and CSV exports saved through the native picker without replacing earlier files. Read-back validation found the retained vehicle/service in the PDF and one service row with ten CSV columns. The native PDF share chooser opened and was dismissed without selecting a recipient or transmitting a report.

Evidence: `lat025-resale-history-preview.png`, `lat025-resale-exports.json`. Actual exported originals remain outside Git.

## Scope and remaining release gates

Physical distribution testing covers KFTRWI/API 28, the existing adult Amazon account and the records actually present. The live snapshot contained no vault documents or vehicle photo, so it does not establish live LAT document/photo retention. Isolated device tests separately cover document re-encryption, photo-reference remapping and database migration. Second-account and Kids/parent-approval tests remain owner-deferred.

Earlier source validation passed 40 JVM tests, 47 server tests, four targeted physical tests, three delivery checks, 230-string/22-target localization structure validation and three native resale PDF/CSV fixture pairs spanning 21 pages. Lint completed with 39 warnings and no errors. Source CI passed at https://github.com/lanray07/Carmaintro/actions/runs/46926022990; subsequent documentation pushes require their own CI result.

Human translation/automotive review, the complete marketing asset package, screen-reader/broader-device/audio QA, portable owner signing-key backup, a dedicated production verifier and catalog activation, and final public submission approval remain open. Amazon's target-API warning restricts availability; console selection does not certify every device. This private LAT is not a production-readiness or legal-compliance certification.
