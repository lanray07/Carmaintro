import {createVerifier} from './amazon-verification.mjs';

export function createCloudflareHandler(fetcher=(...args)=>globalThis.fetch(...args),now=()=>Date.now()) {
  const fallbackLimits=new Map();
  return {
    async fetch(request,env) {
      const reply=(status,body)=>Response.json(body,{status,headers:{'Cache-Control':'no-store','X-Content-Type-Options':'nosniff'}});
      const path=new URL(request.url).pathname;
      const limiterReady=env.AMAZON_ENVIRONMENT!=='production' || typeof env.VERIFICATION_LIMITER?.limit==='function';
      const ready=Boolean(env.AMAZON_SHARED_SECRET && env.AMAZON_PREMIUM_SKU && ['sandbox','lat','production'].includes(env.AMAZON_ENVIRONMENT) && limiterReady);
      if(path==='/health' && request.method==='GET') return reply(200,{service:'carmaintro-amazon-verification',ready,environment:env.AMAZON_ENVIRONMENT??'unconfigured'});
      if(path!=='/verify-amazon') return reply(404,{error:'not_found'});
      if(request.method!=='POST') return reply(405,{error:'method_not_allowed'});
      if(!ready) return reply(503,{error:'verification_not_configured'});
      const ip=request.headers.get('CF-Connecting-IP')??'unknown';
      if(env.VERIFICATION_LIMITER) {
        try {if(!(await env.VERIFICATION_LIMITER.limit({key:ip})).success) return reply(429,{error:'rate_limited'});}
        catch {return reply(503,{error:'verification_unavailable'});}
      } else {
        // Bounded, memory-only fallback. Production should bind Cloudflare's edge limiter.
        const time=now();for(const [key,value] of fallbackLimits) if(value.until<=time) fallbackLimits.delete(key);
        let limit=fallbackLimits.get(ip);
        if(!limit) {if(fallbackLimits.size>=10000) return reply(503,{error:'busy'});limit={count:0,until:time+60000};fallbackLimits.set(ip,limit);}
        if(++limit.count>60) return reply(429,{error:'rate_limited'});
      }
      return createVerifier({secret:env.AMAZON_SHARED_SECRET,sku:env.AMAZON_PREMIUM_SKU,environment:env.AMAZON_ENVIRONMENT,fetcher})(request);
    }
  };
}
export default createCloudflareHandler();
