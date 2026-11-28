# Amazon app record and entitlement setup

The user authorized creating Carmaintro's app record and the `carmaintro_premium_lifetime` one-time entitlement on 28 November 2026. Creating the app record is not a production submission. No final retail price has been approved.

The built-in browser was asked to open `https://developer.amazon.com/dashboard.html`, but the browser automation runtime fails before navigation/control with `failed to write kernel assets: The system cannot find the path specified. (os error 3)`. The app record, entitlement and downloaded public key have **not** been created or retrieved. Signing in alone does not resolve this controller initialization failure; browser control must be restored before the assistant can complete the console actions.

## Prepared fields and assets

- App: Carmaintro, Android / Fire OS, package `com.carmaintro.app`.
- Entitlement: `carmaintro_premium_lifetime`, type **Entitlement / ENTITLED**, title Carmaintro Premium.
- Primary icon: `deliverables/brand-assets/icons/premium-v2/carmaintro-premium-512.png`; editable 1024 SVG and other sizes are alongside it.
- Localized listing drafts: `deliverables/store-assets/metadata/localized-drafts/`.
- Structured pending record: `deliverables/amazon/app-record-plan.json`.

After browser access is restored, sign in if needed, check for an existing Carmaintro app to avoid duplicates, then create the app record if absent. Add the entitlement with the exact approved SKU. Keep production submission and live pricing pending review. Download the app-specific public key through Policies and Compliance / Additional information / View public key, and place it at `app/src/main/assets/AppstoreAuthenticationKey.pem`. A public key from another app is not a substitute.

The Cloudflare Worker now has a generated sandbox-only secret: Amazon's sandbox accepts any nonempty value. Live health and invalid-receipt rejection passed; this does not validate a purchase. Leave `AMAZON_RVS_SANDBOX=true`, rebuild with the app-specific public key and run Amazon App Tester on the connected Fire tablet. Use the catalog's exported `amazon.sdktester.json`. Exercise success, cancellation, already-purchased restore, pagination, pending approvals, offline verification, duplicate callbacks, account switching and revocation. Reset the device sandbox flag after testing. Production requires the real Amazon shared secret. Report actual observed results; no sandbox-purchase success is currently claimed.

References: [create an app](https://developer.amazon.com/docs/app-submission/publish-app-login-and-add-app), [create IAP items](https://developer.amazon.com/docs/in-app-purchasing/iap-create-and-submit-iap-items), [public key](https://developer.amazon.com/docs/appstore-sdk/integrate-appstore-sdk), [App Tester](https://developer.amazon.com/docs/in-app-purchasing/iap-install-and-configure-app-tester).
