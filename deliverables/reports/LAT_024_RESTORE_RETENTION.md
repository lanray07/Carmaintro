# LAT 0.2.4 Restore and update retention — 28 November 2026

The actual Amazon-distributed 0.2.4/code 6 build passed all seven provenance/configuration checks on the connected KFTRWI / API 28 Fire tablet. The distributed APK SHA-256 is `ab801ada0dd6f308b09d3d25bfa70f1bf1d91db08c48c5eee094ec2b30c8f067`. Amazon installed the update in place after the earlier store delay; no uninstall, data clear, sideload or tablet reboot was used.

## Observed results

- Two separate force-stop/launcher cold starts automatically recovered verified Premium without manual retry.
- Two manual Restore actions completed with verified Premium and released the busy state. The second check visibly transitioned through “Checking Amazon purchases…” to the verified result.
- Both fictional profiles created on 0.2.3, `qaone` and `qatwo`, remained available after the update. The fictional `qaserviice` service record on `qatwo` remained dated 28 November 2026.
- After Restore, the retained service record generated a two-page resale preview. Its chronology page showed the recorded date, description and owner-recorded provenance.
- The PDF and CSV saved through the native picker on 0.2.3 remained byte-identical after updating and restoring purchases. Their SHA-256 values were compared with `lat-023-paid-export-validation.json` using read-only ADB reads of the two known fictional export files.
- The report control now displays “Announce report readiness” in the actual device-language UI, confirming the regional speech-label correction.

No new checkout or entitlement reset was performed. No report was sent to a recipient. Fictional profiles and exports remain on the tablet. This fixture did not contain imported vault documents; this result does not certify retention of an unseeded attachment or a complete encrypted-backup export/restore on LAT. The separate isolated-QA backup/migration results remain separate evidence. Account switching and Kids-profile approval remain deferred as instructed.

## Evidence

- `lat-024-installed-preflight.json` and `lat-installed-preflight.json`.
- `lat-024-device-validation.json`.
- `deliverables/amazon/lat-evidence/lat-024-retained-profiles.png` and `lat-024-retained-service.png`.
- `lat-024-retained-history-report.png` and `lat-024-retained-report-and-speech-label.png` in that evidence folder.
- `lat-024-cold-start-premium*.png` and `lat-024-manual-restore*.png` in that folder.

Public production submission remains pending. Hosted GitHub CI is separately blocked by GitHub's account-level “Actions has been disabled for this user” response; it is not marked passed by these device results.
