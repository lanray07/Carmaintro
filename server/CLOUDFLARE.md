# Cloudflare deployment

The Worker is deployed at `https://carmaintro-amazon-verification.lanraybanks.workers.dev`. The user authorized the CLI fallback after in-app browser automation failed during initialization. Version `eaf3f9df-1e03-40d6-881f-9bedfc00d0f3` was deployed on 28 November 2026. Live health, invalid-receipt rejection, wrong-method and unknown-path checks passed; see `deliverables/reports/cloudflare-deployment.json`.

The approved SKU `carmaintro_premium_lifetime` is configured in the Worker and Android client. A generated sandbox-only value is stored as `AMAZON_SHARED_SECRET`: [Amazon's sandbox accepts any nonempty value](https://developer.amazon.com/docs/in-app-purchasing/iap-rvs-for-android-apps). Health reports configuration readiness and an invalid receipt returns `active: false`. This is not proof of a successful purchase. The app-specific public key and draft console catalog are now configured. Real App Tester purchase receipts passed this deployed verifier and unlocked Premium on the Fire tablet; restore and revoked-entitlement checks also passed. The real shared key is configured only on the separate LAT Worker; public production activation remains pending. No public production submission or live charge was made.

The live preflight exposed a Workers incompatibility: `redirect: 'error'` throws before sending a request. The verifier now uses `manual`, rejects 3xx responses and never follows redirects containing the secret URL. See [Cloudflare Request documentation](https://developers.cloudflare.com/workers/runtime-apis/request/). Regression coverage checks redirect handling and the global fetch receiver.

## Reviewable deployment files

- `cloudflare-worker.mjs`: native Worker adapter using the same tested verifier as the local Node server.
- `wrangler.jsonc`: Worker name `carmaintro-amazon-verification`, no production secrets, sandbox enabled by default, application observability disabled.
- `cloudflare-dashboard.mjs`: self-contained module for the Cloudflare dashboard editor. Regenerate with `python tools/bundle_cloudflare.py`.

The Worker exposes `GET /health` and `POST /verify-amazon`. Health reports `ready: false` until the SKU, shared secret and explicit sandbox/production mode are configured. An unconfigured verification request returns 503, never an entitlement. The verifier checks SKU, receipt, product type, cancellation and test environment; no vehicle data is accepted or sent.

## Required settings

Set the approved `AMAZON_PREMIUM_SKU` as an environment variable. Set `AMAZON_SHARED_SECRET` as a **Secret**, never source code or a plaintext variable. Keep `AMAZON_ENVIRONMENT=sandbox` for Amazon App Tester. Production requires a real shared secret, `AMAZON_ENVIRONMENT=production` and a separate validation pass. A sandbox deployment cannot grant a production entitlement.

Optionally bind Cloudflare's `VERIFICATION_LIMITER` Rate Limiting binding with 60 requests per 60 seconds. Without it, the module uses a bounded, memory-only per-isolate fallback; that is not a globally coordinated limit. The standard client does not send an IP field; Cloudflare supplies its connecting-IP header. Review hosting settings, regional privacy requirements and any platform logs before release. The application code deliberately logs neither receipt data nor upstream URLs, which contain the shared secret.

After deployment, verify `/health`, missing-configuration responses, invalid input and sandbox receipt validation. Build Android with the actual HTTPS `/verify-amazon` URL and approved SKU. The app's public `AppstoreAuthenticationKey.pem` is also required. Do not claim successful Amazon purchase/restore testing until App Tester/LAT cases actually pass.

Official references: [environment variables](https://developers.cloudflare.com/workers/configuration/environment-variables/), [secrets](https://developers.cloudflare.com/workers/configuration/secrets/), [rate limiting](https://developers.cloudflare.com/workers/runtime-apis/bindings/rate-limit/).

## Separate LAT deployment

`wrangler.lat.jsonc` deploys `carmaintro-amazon-lat-verification` at `https://carmaintro-amazon-lat-verification.lanraybanks.workers.dev`. Its `AMAZON_ENVIRONMENT=lat` uses production RVS and accepts only `betaProduct: true` receipts with valid transaction flags. The real Amazon shared key was retrieved from the authorized Developer Console account and transferred into this Worker's Secret without printing it or committing it. No temporary credential file remains. The sandbox Worker remains separate and retains its test-only secret.

Both endpoints passed live health, environment binding and invalid-receipt rejection. This does not prove a successful LAT purchase; tester acceptance/installation is still pending. All 43 verifier/Worker tests passed, including the sandbox/LAT/production flag matrix. The Android client checks the response environment against its build environment. A live production deployment is not yet activated.
