# Privacy notice publication

Status: owner approved, published and verified on 2 December 2026. The subsequent owner-approved production rate-limit clarification is also live; see `PRIVACY_PRODUCTION_UPDATE.md` and `deliverables/reports/privacy-production-update-verification.json`. Original publication and Fire navigation evidence remains in `deliverables/reports/privacy-publication-verification.json` and `LAT_025_RELEASE_VALIDATION.md`.

The owner selected **Lanray** as operator and **banksmi@mail.com** as the public contact. The exact customer-facing source is `docs/public/privacy.html`; `python tools/render_privacy_review.py` produces the Markdown review copy. The complete external notice is English. Native privacy summaries and policy-link labels have draft translations across the app locales.

For approved notice updates, use the existing Cloudflare account:

```powershell
npx --yes wrangler@4.170.0 deploy --config server/wrangler.privacy.jsonc
```

This creates a separate static Worker, `carmaintro-privacy`, and does not modify either Amazon verification service. It needs no secrets or bindings. Application observability is disabled. Cloudflare infrastructure processing remains subject to its own policies.

Verification checklist (completed for this publication; repeat after relevant updates):

1. Verify HTTPS GET and HEAD at `https://carmaintro-privacy.lanraybanks.workers.dev/privacy`, successful status, actual policy text and restrictive response headers.
2. Inspect the rendered notice on desktop and a narrow display, including the public contact link.
3. Open **More → Privacy policy** from the candidate on a supported Fire tablet. Confirm the browser reaches the policy. If no browser can handle the intent, the app displays the localized contact fallback.
4. Save the verified URL in Amazon App Setup and reload to confirm persistence.

Run `node --test server/amazon-verification.test.mjs server/cloudflare-worker.test.mjs` when changing the notice or handler. The existing GitHub workflow runs these checks. The policy is a product disclosure requiring owner/legal review, not a legal-compliance certification. Production purchasing configuration and final public Appstore submission remain separate release gates.

Automated HTTP checks must identify their client, for example `User-Agent: Carmaintro-Release-Check/0.2.5`. Live verification with this header returned 200. Cloudflare's `workers.dev` infrastructure rejects the default Python urllib user agent with error 1010 before the Worker runs; this check cannot be disabled on `workers.dev`. Desktop and Fire/Silk navigation both passed. See [Cloudflare's documented behavior](https://developers.cloudflare.com/workers/configuration/routing/workers-dev/#browser-integrity-check-on-workersdev). A custom domain is an optional future hosting choice, not a change to the current notice or app.
