# Signing and Live App Testing

The owner authorized creating a Carmaintro-specific signing key and confirmed the Amazon tester consent/age and export-compliance attestations on 28 November 2026. This is authorization for private LAT, not public production publishing.

## Owner-controlled signing

- Keystore: `%USERPROFILE%\.carmaintro\signing\carmaintro-release.jks`, alias `carmaintro`, RSA 3072, certificate CN=Carmaintro.
- Certificate SHA-256: `e50bf5015b9cab40ea0c076fe890ef65548fbada8b81bc9ecd13aa1750ecfd96`.
- Password: Windows DPAPI-protected file alongside the keystore; folder ACL restricts access to this Windows user and SYSTEM. Neither file belongs in Git or the source archive.
- `tools/create_release_key.ps1 -Create` creates new material only when absent; it refuses to overwrite an existing key.
- `tools/build_lat.ps1` loads the owner signing environment temporarily, builds a signed LAT release and restores the prior process environment. Run it from PowerShell under the same Windows account.

The owner must make a secure, recoverable backup of the keystore and password before production. DPAPI recovery depends on the Windows account/profile; copying its encrypted password file to another computer is not a portable password backup. Do not paste signing passwords into chat or commit them.

## Submitted artifact

The original submission, archived locally as `deliverables/android/lat/archive/Carmaintro-LAT-0.2.0.apk`, is version 0.2.0 / code 2. APK Signature Scheme v2 verification passed. The APK downloaded from the Amazon LAT draft matched the final local signed APK byte-for-byte; hashes are in `deliverables/reports/lat-artifact-verification.json`.

LAT release: `amzn1.devportal.apprelease.3b2c5540c3f647e582b73ec0e02c4aee`, channel `amzn1.channel.b48c8e5ced4d4433acdab45a6cb25ea5`. Amazon shows **Test in-progress**. The TEST-only lifetime entitlement is Approved. The private Carmaintro tester group has one authorized tester. The owner supplied the invitation link for TEST 1 (ASIN B0HQ134RHY). Install access is now confirmed. The installed Amazon-distributed non-debuggable LAT build passed `tools/check_lat_install.py`; the correct public key and LAT endpoint are embedded and sandbox mode is off. Catalog (£4.99), empty restore and checkout cancellation have been observed. The owner approved checkout terms and a GBP 4.99 maximum, then actual LAT purchase and manual Restore both reached verified Premium. Cold-start refresh timed out on the first attempt; manual retry recovered it. Version 0.2.1 adds bounded automatic refresh recovery and passed Amazon-distributed reinstall recovery, manual Restore and two cold process restarts. The final charged amount has not been independently confirmed.

The console automatically selected 12 eligible Fire tablets and no Fire TV or automotive devices. This selection is not a claim of hands-on testing on 12 models. Only KFTRWI / API 28 has physical device evidence. The console warns that the binary does not meet minimum target requirements for some excluded devices; support must not be widened without testing. Fire OS 16 requires target API 36; this build targets 35 and retains minimum API 26.

The current `deliverables/android/lat/Carmaintro-LAT.apk` is version 0.2.1 / code 3, with the same owner signing key. Its signed APK and Amazon draft download match SHA-256 `216486F7CE193CBA7FFAEA4DC7ACB683EEE018F3577F85FA2A39D80C2F13BEC2`; see `lat-recovery-artifact-verification.json`. The private upcoming release is `amzn1.devportal.apprelease.991b3c7ea0e14a93b66625e430577a4f`.

## Verifier isolation

- `sandbox`: original Worker, Amazon sandbox RVS, generated test-only secret.
- `lat`: dedicated LAT Worker, production RVS, real Amazon shared key held only as a Cloudflare Secret, beta receipts only.
- `production`: explicit production endpoint required; beta and test receipts rejected. Not activated.

The app requires the response environment to match its build. Use `-Pcarmaintro.amazonEnvironment=lat` for LAT; the signing script does this automatically. Never substitute the sandbox verifier for a LAT or public production build.

## Tester installation and remaining cases

Accept the invitation or the Fire tablet push notification using the invited Amazon account. Amazon's Beta Hub app is documented for supported Fire TV devices; do not assume it is a tablet installation route. Check spam and LAT email opt-in settings if the email does not arrive. Do not repeatedly resend invitations.

The earlier development installation was still present after the owner requested Amazon delivery. Its database was copied locally and all four business tables were confirmed empty before removing it. The LAT app was then downloaded from the Fire Appstore Library. Amazon is recorded as its installer. For future populated installations, preserve records and documents with the encrypted portable backup before any replacement. Amazon may re-sign its distributed package, so its APK hash can differ from the submitted file. Never reinstall a debug APK over the LAT app during billing tests.

LAT catalog, purchase, manual Restore, empty restore, checkout cancellation, reinstall recovery and two cold process restarts now have device evidence; see `lat-021-device-validation.json`. Offline recovery and scoped LAT revocation also passed on 0.2.1; see `deliverables/reports/LAT_BILLING_EDGES.md`. Pending parent approval and actual account switching need unavailable additional account/profile access; provider-generated duplicate callbacks and multi-page receipts remain unforced. Do not assume a zero-cost checkout when Amazon does not display one; the owner authorized one additional reacquisition at a maximum GBP 4.99, under the same Amazon terms. Public release still needs approved Premium enforcement, published privacy disclosures, language/accessibility/device sign-off and explicit production authorization.

References: [LAT setup](https://developer.amazon.com/docs/app-testing/live-app-testing-getting-started.html), [LAT IAP](https://developer.amazon.com/docs/in-app-purchasing/iap-lat.html), [prepare testers](https://developer.amazon.com/docs/app-testing/prepare-app-testers.html), [device filtering](https://developer.amazon.com/docs/app-submission/device-filtering-and-compatibility).
