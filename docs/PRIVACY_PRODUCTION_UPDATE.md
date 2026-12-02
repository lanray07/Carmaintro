# Proposed privacy notice clarification

Status: explicitly owner-approved, published and verified on 2 December 2026. GET/HEAD returned 200, the live HTML matches the canonical source, and security headers passed. See ../deliverables/reports/privacy-production-update-verification.json.

The dedicated production verifier uses Cloudflare's managed edge rate-limit binding. The published notice currently describes the memory-only fallback used by the sandbox and LAT services. The retention/rate-limit list item was replaced with:

> The verification service does not intentionally persist account/receipt identifiers or write them to application logs. Connection IP addresses are used for rate limiting in 60-second windows. Production rate limiting uses Cloudflare's managed edge counters. Sandbox and LAT fallback counters are kept in application memory; expired counters are pruned on subsequent requests or disappear when the runtime ends. Application observability logging is disabled in the supplied verification configuration. Hosting providers may separately process connection and operational information under their policies.

No new analytics or account collection is introduced by this clarification. It describes the implemented production configuration and makes no claim about the provider's internal counter storage. The public destination remains `https://carmaintro-privacy.lanraybanks.workers.dev/privacy`, identifying Lanray and `banksmi@mail.com` as before.
