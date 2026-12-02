/** Static policy only: no request bodies, cookies, identifiers, logs or remote fetches. */
export function createPrivacyHandler(html) {
  const headers={
    'Content-Type':'text/html; charset=utf-8',
    'Cache-Control':'public, max-age=300',
    'Content-Security-Policy':"default-src 'none'; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'",
    'X-Content-Type-Options':'nosniff',
    'Referrer-Policy':'no-referrer',
    'Permissions-Policy':'camera=(), microphone=(), geolocation=()',
    'Strict-Transport-Security':'max-age=31536000'
  };
  return {async fetch(request) {
    if(!['/','/privacy','/privacy/','/privacy.html'].includes(new URL(request.url).pathname)) return new Response('Not found',{status:404,headers});
    if(!['GET','HEAD'].includes(request.method)) return new Response('Method not allowed',{status:405,headers:{...headers,Allow:'GET, HEAD'}});
    return new Response(request.method==='HEAD'?null:html,{headers});
  }};
}
