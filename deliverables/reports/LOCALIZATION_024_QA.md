# Regional speech-label follow-up — 0.2.4/code 6

The en-US resource overlay retained the old “Read report summary aloud” label after the 0.2.3 base-language correction. It now says “Announce report readiness”, matching the implemented short TextToSpeech message. The draft-import helper also applies the parent label to existing regional overrides, so future imports preserve the correction. No report narration or additional voice compatibility is claimed.

Local validation: 228 source strings across 22 locale targets, zero placeholder errors; 40 JVM tests; Android lint; 43 server tests; three delivery privacy tests. All passed. Native fixtures were regenerated and were byte-identical to the committed three PDF/CSV pairs (21 pages); their format/privacy validation passed.

The initial targeted physical run passed six of seven cases; the first landscape preview wait timed out. The same case passed alone. The test now waits for the initial composition to settle after orientation and applies its resource update on the main thread, with screenshot/semantics diagnostics retained on future failure. The final targeted run passed all seven cases: five 200% text/compact layouts, resale fixture generation and all 22 locale dashboard/sharing views. The initial failure remains in `qa-024-initial-device-tests.log`; the final result is `qa-024-targeted-device-tests.log`. These are isolated QA tests with purchasing unconfigured.

QA APK SHA-256: `f88836d39741b33d92e90a3373257fe79182f9f3bfb888cf61e292f348ef390c`.

Final test APK SHA-256: `27f77cee26b77aa175489c36335f23437cdd2b9c873e5999e68b39e666001530`.

Signed LAT artifact SHA-256: `91e61e3d830fb71ad888a8eb6fe2eefa3f2866399c6085a1b8a57165d7b8c70e`. Owner signature verified, and Amazon's draft download matched byte-for-byte. This follows the full 22-case 0.2.3 device regression; it does not relabel those results as a full 0.2.4 regression. Human translation review, screen-reader certification and broader device coverage remain open.

Amazon shows the 0.2.4 release as Test in-progress and retail metadata displays 0.2.4. Delivery was requested to the connected seventh Fire. Initial Update attempts left code 5 installed; Amazon subsequently installed code 6 in place. The refreshed preflight passes all seven checks. Two cold starts, two manual Restores, retained fictional vehicles/service history, unchanged saved exports and the corrected speech label were verified on the distributed build. See `LAT_024_RESTORE_RETENTION.md` for exact scope. No uninstall, data clearing, reboot or sideload was used. The preserved `lat-023-installed-preflight.json` records the earlier code-5 installation; initial paid export creation results still belong to 0.2.3.
