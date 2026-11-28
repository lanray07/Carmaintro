# Amazon purchasing setup

The implementation is a one-time ENTITLED purchase using Amazon Appstore SDK 3.0.9. No live catalog, shared secret, app public key or verification deployment has been supplied. The default build cannot charge or grant Premium. The proposed SKU and price remain recommendations.

1. Create the Carmaintro app and approved non-consumable SKU in the Amazon Developer Console. Supply the catalog SKU and download the app-specific public key as `app/src/main/assets/AppstoreAuthenticationKey.pem`. This public key is distributable; do not place the developer shared secret in the Android project.
2. Configure the Node 22+ service in `server/` with server-only environment variables from `.env.example`. Start with `AMAZON_RVS_SANDBOX=true` for App Tester. Run `node --test server/amazon-verification.test.mjs` and `node server/main.mjs`. No deployment has been performed. The local runner binds to loopback; deploy behind a trusted HTTPS proxy with rate limits and body/time limits. Do not log request bodies or Amazon upstream URLs: the upstream URL contains the secret. Configure remote-address handling and shared rate limits at the proxy for multiple instances.
3. Build with `-Pcarmaintro.amazonSku=APPROVED_SKU -Pcarmaintro.verificationUrl=https://YOUR_HOST/verify-amazon`. No payment option appears until a matching ENTITLED product and localized price are returned by Amazon.
4. Run Amazon App Tester and Live App Testing on supported Fire devices. Test success, cancellation, pending approval, offline retries, duplicate callbacks, refunds, empty restores, paginated restores, account switches and reinstall. These Amazon sandbox journeys remain untested without the account configuration.
5. Before production, switch the service to `AMAZON_RVS_SANDBOX=false`, use the real shared secret, update privacy disclosures, and repeat LAT/production configuration checks. Production rejects sandbox and beta receipts.

The client refreshes account and purchases on resume, retrieves every restore page, verifies each receipt over HTTPS before delivery, and acknowledges fulfilled entitlements. No vehicle information is sent. Receipt verification binds the returned SKU, user and receipt identifiers. Access is currently session-based and requires online verification; no persisted or signed offline entitlement is implemented. Failed verification never newly grants Premium. No subscription or trial is advertised.

Premium feature limits remain pending final product approval; the unconfigured development build leaves local workflows available for testing. Do not submit this build for sale until approved gating and Amazon sandbox QA are complete.

Official references: [SDK integration](https://developer.amazon.com/docs/appstore-sdk/integrate-appstore-sdk), [IAP callbacks](https://developer.amazon.com/docs/in-app-purchasing/iap-implement-iap), [RVS](https://developer.amazon.com/docs/in-app-purchasing/iap-rvs-for-android-apps).
