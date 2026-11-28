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

`deliverables/android/lat/Carmaintro-LAT.apk` is version 0.2.0 / code 2. APK Signature Scheme v2 verification passed. The APK downloaded from the Amazon LAT draft matched the final local signed APK byte-for-byte; hashes are in `deliverables/reports/lat-artifact-verification.json`.

LAT release: `amzn1.devportal.apprelease.3b2c5540c3f647e582b73ec0e02c4aee`, channel `amzn1.channel.b48c8e5ced4d4433acdab45a6cb25ea5`. Amazon shows **Test in-progress**. The TEST-only lifetime entitlement is Approved. The private Carmaintro tester group has one authorized tester. Invitation acceptance remains Pending; a resend was requested once after the tester reported no email. No LAT purchase has yet been observed.

The console automatically selected 12 eligible Fire tablets and no Fire TV or automotive devices. This selection is not a claim of hands-on testing on 12 models. Only KFTRWI / API 28 has physical device evidence. The console warns that the binary does not meet minimum target requirements for some excluded devices; support must not be widened without testing. Fire OS 16 requires target API 36; this build targets 35 and retains minimum API 26.

## Verifier isolation

- `sandbox`: original Worker, Amazon sandbox RVS, generated test-only secret.
- `lat`: dedicated LAT Worker, production RVS, real Amazon shared key held only as a Cloudflare Secret, beta receipts only.
- `production`: explicit production endpoint required; beta and test receipts rejected. Not activated.

The app requires the response environment to match its build. Use `-Pcarmaintro.amazonEnvironment=lat` for LAT; the signing script does this automatically. Never substitute the sandbox verifier for a LAT or public production build.

## Tester installation and remaining cases

Accept the invitation or the Fire tablet push notification using the invited Amazon account. Amazon's Beta Hub app is documented for supported Fire TV devices; do not assume it is a tablet installation route. Check spam and LAT email opt-in settings if the email does not arrive. Do not repeatedly resend invitations.

The currently installed development app uses a different signing identity. Before removing it to install the Amazon-distributed LAT build, preserve any local records with the encrypted portable backup. Never uninstall a populated installation merely to bypass a signature conflict. Amazon may re-sign the distributed package; compare the published artifact and delivery context appropriately.

After installation, test catalog price, purchase, fulfillment, restore, cancellation, pending approval, offline recovery, account switching, paginated/empty restores, reinstall and revocation through actual LAT. Confirm transactions are marked as test transactions with no charge. Public release still needs approved Premium enforcement, published privacy disclosures, language/accessibility/device sign-off and explicit production authorization.

References: [LAT setup](https://developer.amazon.com/docs/app-testing/live-app-testing-getting-started.html), [LAT IAP](https://developer.amazon.com/docs/in-app-purchasing/iap-lat.html), [prepare testers](https://developer.amazon.com/docs/app-testing/prepare-app-testers.html), [device filtering](https://developer.amazon.com/docs/app-submission/device-filtering-and-compatibility).
