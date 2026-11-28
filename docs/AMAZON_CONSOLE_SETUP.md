# Amazon app record and entitlement setup

The user authorized creating Carmaintro's app record and the `carmaintro_premium_lifetime` one-time entitlement on 28 November 2026. Creating the app record is not a production submission. No final retail price has been approved.

Browser access recovered on 28 November 2026. The assistant created the Carmaintro app record and entitlement after checking that no matching app existed. The user supplied the public support email and explicitly approved a GBP 4.99 one-time base price with Amazon-generated regional equivalents. The entitlement has its description and 512/114 px icons and is now **Approved in TEST only**, not submitted to public production. App Tester does not require a production submission.

App ID: `amzn1.devportal.mobileapp.d61b00440cb0441c806a3c495f0448aa`. Entitlement ID: `amzn1.dex.title.1da480bd5ff34a8d906b6edf52a03ce6`. The public key was downloaded from this app's Policies and Compliance page into `app/src/main/assets/AppstoreAuthenticationKey.pem`. SHA-256: `CCB91E0231D281123BF0C595C74541AFFDDFC18DEA61284854FC3C4DAB389760`. The catalog in `deliverables/amazon/amazon.sdktester.json` is an actual Developer Console export.

## Prepared fields and assets

- App: Carmaintro, Android / Fire OS, package `com.carmaintro.app`.
- Entitlement: `carmaintro_premium_lifetime`, type **Entitlement / ENTITLED**, title Carmaintro Premium.
- Primary icon: `deliverables/brand-assets/icons/premium-v2/carmaintro-premium-512.png`; editable 1024 SVG and other sizes are alongside it.
- Localized listing drafts: `deliverables/store-assets/metadata/localized-drafts/`.
- Structured app record: `deliverables/amazon/app-record-plan.json`.

Do not recreate the app or SKU. Production submission remains pending. A public key from another app is not a substitute. Test device setup backs up the previous catalog before replacing it and restores the previous catalog and sandbox property after testing.

The Cloudflare Worker now has a generated sandbox-only secret: Amazon's sandbox accepts any nonempty value. Live health and invalid-receipt rejection passed; this does not validate a purchase. Leave `AMAZON_ENVIRONMENT=sandbox`, rebuild with the app-specific public key and run Amazon App Tester on the connected Fire tablet. Use the catalog's exported `amazon.sdktester.json`. Exercise success, cancellation, already-purchased restore, pagination, pending approvals, offline verification, duplicate callbacks, account switching and revocation. Reset the device sandbox flag after testing. Production requires the real Amazon shared secret. Actual catalog, purchase/fulfillment, restore, cancellation and revoked-entitlement checks now passed. The previous test catalog, user and sandbox mode have been restored. See `deliverables/reports/AMAZON_SANDBOX_VALIDATION.md` for evidence and the remaining device/LAT matrix.

References: [create an app](https://developer.amazon.com/docs/app-submission/publish-app-login-and-add-app), [create IAP items](https://developer.amazon.com/docs/in-app-purchasing/iap-create-and-submit-iap-items), [public key](https://developer.amazon.com/docs/appstore-sdk/integrate-appstore-sdk), [App Tester](https://developer.amazon.com/docs/in-app-purchasing/iap-install-and-configure-app-tester).

## LAT update

The owner approved tester consent/age and export certification on 28 November 2026. A Carmaintro-specific tester group with one authorized address was created. The entitlement was submitted to TEST only and approved. LAT release `amzn1.devportal.apprelease.3b2c5540c3f647e582b73ec0e02c4aee`, channel `amzn1.channel.b48c8e5ced4d4433acdab45a6cb25ea5`, is Test in-progress. Invitation acceptance remains Pending; one resend was requested after the owner reported no email. No tester address is published in repository reports. See `SIGNING_AND_LAT.md`.
