# Privacy notice publication

Status: prepared and dry-run validated; owner publication approval is pending.

The owner selected **Lanray** as operator and **banksmi@mail.com** as the public contact. The exact customer-facing source is `docs/public/privacy.html`; `python tools/render_privacy_review.py` produces the Markdown review copy. The complete external notice is English. Native privacy summaries and policy-link labels have draft translations across the app locales.

After owner approval, use the existing Cloudflare account:

```powershell
npx --yes wrangler@4.170.0 deploy --config server/wrangler.privacy.jsonc
```

This creates a separate static Worker, `carmaintro-privacy`, and does not modify either Amazon verification service. It needs no secrets or bindings. Application observability is disabled. Cloudflare infrastructure processing remains subject to its own policies.

Before entering the URL in Amazon or distributing the 0.2.5 candidate:

1. Verify HTTPS GET and HEAD at `https://carmaintro-privacy.lanraybanks.workers.dev/privacy`, successful status, actual policy text and restrictive response headers.
2. Inspect the rendered notice on desktop and a narrow display, including the public contact link.
3. Open **More → Privacy policy** from the candidate on a supported Fire tablet. Confirm the browser reaches the policy. If no browser can handle the intent, the app displays the localized contact fallback.
4. Save the verified URL in Amazon App Setup and reload to confirm persistence.

Run `node --test server/amazon-verification.test.mjs server/cloudflare-worker.test.mjs` when changing the notice or handler. The existing GitHub workflow runs these checks. The policy is a product disclosure requiring owner/legal review, not a legal-compliance certification. Production purchasing configuration and final public Appstore submission remain separate release gates.
