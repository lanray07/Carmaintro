# Cloudflare deployment

The Worker is deployed at `https://carmaintro-amazon-verification.lanraybanks.workers.dev`. The user authorized the CLI fallback after in-app browser automation failed during initialization. Version `b90a7a84-d919-4692-8c78-a7cdd9377d8a` was deployed on 28 November 2026. Live health, unconfigured-verification, wrong-method and unknown-path checks passed; see `deliverables/reports/cloudflare-deployment.json`.

Amazon credentials are not configured: `/health` reports `ready: false`, and `/verify-amazon` returns 503. No Amazon receipt has been verified against this deployed instance. No payment or Premium entitlement is enabled. The Android default verification URL now points to this service, but the approved SKU and app public key are still required before the client starts purchasing.

## Reviewable deployment files

- `cloudflare-worker.mjs`: native Worker adapter using the same tested verifier as the local Node server.
- `wrangler.jsonc`: Worker name `carmaintro-amazon-verification`, no production secrets, sandbox enabled by default, application observability disabled.
- `cloudflare-dashboard.mjs`: self-contained module for the Cloudflare dashboard editor. Regenerate with `python tools/bundle_cloudflare.py`.

The Worker exposes `GET /health` and `POST /verify-amazon`. Health reports `ready: false` until the SKU, shared secret and explicit sandbox/production mode are configured. An unconfigured verification request returns 503, never an entitlement. The verifier checks SKU, receipt, product type, cancellation and test environment; no vehicle data is accepted or sent.

## Required settings

Set the approved `AMAZON_PREMIUM_SKU` as an environment variable. Set `AMAZON_SHARED_SECRET` as a **Secret**, never source code or a plaintext variable. Keep `AMAZON_RVS_SANDBOX=true` for Amazon App Tester. Production requires a real shared secret, `AMAZON_RVS_SANDBOX=false` and a separate validation pass. A sandbox deployment cannot grant a production entitlement.

Optionally bind Cloudflare's `VERIFICATION_LIMITER` Rate Limiting binding with 60 requests per 60 seconds. Without it, the module uses a bounded, memory-only per-isolate fallback; that is not a globally coordinated limit. The standard client does not send an IP field; Cloudflare supplies its connecting-IP header. Review hosting settings, regional privacy requirements and any platform logs before release. The application code deliberately logs neither receipt data nor upstream URLs, which contain the shared secret.

After deployment, verify `/health`, missing-configuration responses, invalid input and sandbox receipt validation. Build Android with the actual HTTPS `/verify-amazon` URL and approved SKU. The app's public `AppstoreAuthenticationKey.pem` is also required. Do not claim successful Amazon purchase/restore testing until App Tester/LAT cases actually pass.

Official references: [environment variables](https://developers.cloudflare.com/workers/configuration/environment-variables/), [secrets](https://developers.cloudflare.com/workers/configuration/secrets/), [rate limiting](https://developers.cloudflare.com/workers/runtime-apis/bindings/rate-limit/).
