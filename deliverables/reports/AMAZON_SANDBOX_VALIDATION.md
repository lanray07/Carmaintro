# Amazon sandbox validation — 28 November 2026

## Console and credentials

Created Carmaintro's Android/Fire OS app record after an exact-name search found none. App ID: `amzn1.devportal.mobileapp.d61b00440cb0441c806a3c495f0448aa`. Created `carmaintro_premium_lifetime` as an Entitlement, internal title and display title Carmaintro Premium. Added the description and original 512/114 px icons. The user approved GBP 4.99 once, with Amazon-generated regional equivalents; the console export records GB 4.99 and US 6.54. The IAP is **Ready to Submit**, not published or submitted. The app's release track remains incomplete.

Downloaded the RSA 2048-bit public key from this app's Policies and Compliance page and installed it at `app/src/main/assets/AppstoreAuthenticationKey.pem`. Key SHA-256: `CCB91E0231D281123BF0C595C74541AFFDDFC18DEA61284854FC3C4DAB389760`. This is a distributable public key, not a signing key or developer secret. `deliverables/amazon/amazon.sdktester.json` is the actual console-exported catalog, not a hand-written substitute.

## Observed Fire tablet cases

Device: KFTRWI, Fire OS API 28. Amazon App Tester 3.0.200459.0_3080810; Amazon Appstore SDK 3.0.9. Debug build, App Tester sandbox property enabled for these tests. The verifier was the deployed HTTPS Cloudflare Worker, with `AMAZON_RVS_SANDBOX=true` and a generated sandbox-only secret. Amazon's sandbox accepts any nonempty shared-secret value; this is not a configured production Amazon shared secret.

| Case | Observed result |
| --- | --- |
| Catalog | App Tester returned ENTITLED product and US$6.54; Premium initially false |
| Cancel dialog on fresh test account | Returned to the app; Premium false |
| Purchase | Amazon Get Item and thank-you screens completed; real receipt verified over HTTPS; Premium true |
| Fulfillment | App Tester showed this app's transaction as FULFILLED |
| Restore | Refresh verified the real sandbox receipt and restored Premium true |
| Revocation | Cancelled only the transaction matching both this SKU and `com.carmaintro.app`; fresh refresh left Premium false |

The opt-in `AmazonSandboxTest` integration test checks the real SDK-backed client state; Premium can become true only after the app's remote verification succeeds. Purchase mode also asserts restore. Four final named test invocations (catalog, cancellation, purchase+restore, revoked) passed, plus a separate restore invocation. Test helper navigation invocations are not extra product test cases. The initial purchase test timed out at Amazon's thank-you screen; closing that screen before waiting for the callback fixed the test harness. The final purchase+restore invocation passed.

The screenshot `deliverables/amazon/console-evidence/premium-active-fire.png` shows the implemented app displaying Premium purchase verification. The console screenshot shows the saved SKU, icons and approved pricing. No vehicle/customer data or receipt IDs are included in the published result files.

## Cleanup and remaining release work

Restored the original App Tester User 1, US marketplace, login state, previous catalog (verified byte-identical) and sandbox property `none`. Other apps' transactions were not deleted or cancelled. Only Carmaintro's new sandbox transaction was cancelled for revocation testing. Test account identifiers, raw window dumps and previous catalog backup stay in ignored local `output/amazon-sandbox/`.

No real payment, production app submission, production IAP submission or production shared-secret setup occurred. The current app/backend configuration is for development/sandbox and must not be released for sale. LAT, production verification configuration, signing and final Premium limits/enforcement remain required. Pending approval, actual offline retries, duplicate callbacks, empty/paginated restore, in-session account switching and reinstall are not claimed as fully device-tested. Fresh-account isolation was observed, but this is not a substitute for an in-session account-switch test. The store listing and IAP descriptions are drafts; further localized metadata and language review remain release work.

References: [App Tester guide](https://developer.amazon.com/docs/in-app-purchasing/iap-app-tester-user-guide), [RVS sandbox](https://developer.amazon.com/docs/in-app-purchasing/rvs-cloud-sandbox), [RVS secret requirement](https://developer.amazon.com/docs/in-app-purchasing/iap-rvs-for-android-apps).

## Final regression checks

After restoring the tablet configuration, all 12 existing device regression tests passed against the key-enabled debug APK (133.148 seconds). Debug/release assembly, Android test assembly, 23 JVM tests and Android lint passed. All 29 Node verification/Worker tests and three delivery privacy checks passed. Localization validation passed for 227 strings across 22 target locales, with zero placeholder errors. The opt-in sandbox test is not silently run or credited as passing in CI; the device cases above were invoked explicitly.
