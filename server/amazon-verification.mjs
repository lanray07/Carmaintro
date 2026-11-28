/** No framework dependencies. Deploy behind HTTPS; never log Amazon request URLs or bodies. */
export function createVerifier({secret,sku,environment='production',fetcher=(...args)=>globalThis.fetch(...args)}) {
  if (!secret || !sku) throw new Error('AMAZON_SHARED_SECRET and AMAZON_PREMIUM_SKU are required');
  if(!['sandbox','lat','production'].includes(environment)) throw new Error('Explicit Amazon environment is required');
  return async function verify(request) {
    const reply=(status,body)=>Response.json(body,{status,headers:{'Cache-Control':'no-store','X-Content-Type-Options':'nosniff'}});
    if(request.method!=='POST') return reply(405,{error:'method_not_allowed'});
    if(!request.headers.get('content-type')?.startsWith('application/json')) return reply(415,{error:'json_required'});
    let input;
    try {
      const reader=request.body?.getReader();if(!reader) return reply(400,{error:'invalid_request'});
      const chunks=[];let length=0;
      while(true) {const {done,value}=await reader.read();if(done) break;length+=value.length;if(length>4096) {await reader.cancel();return reply(413,{error:'request_too_large'});}chunks.push(value);}
      const bytes=new Uint8Array(length);let offset=0;for(const chunk of chunks) {bytes.set(chunk,offset);offset+=chunk.length;}
      input=JSON.parse(new TextDecoder().decode(bytes));
      if(!input || typeof input!=='object' || input.sku!==sku || !['userId','receiptId'].every(k=>typeof input[k]==='string' && input[k].length>0 && input[k].length<=1024 && !/[\x00-\x20\x7f]/.test(input[k]))) return reply(400,{error:'invalid_request'});
    } catch {return reply(400,{error:'invalid_request'});}
    const result=active=>reply(200,{userId:input.userId,receiptId:input.receiptId,sku,environment,active});
    const part=encodeURIComponent;
    const url=`https://appstore-sdk.amazon.com${environment==='sandbox'?'/sandbox':''}/version/1.0/verifyReceiptId/developer/${part(secret)}/user/${part(input.userId)}/receiptId/${part(input.receiptId)}`;
    try {
      // Workers supports manual redirects; reject 3xx without forwarding the secret URL.
      const response=await fetcher(url,{redirect:'manual',signal:AbortSignal.timeout(10_000),headers:{Accept:'application/json'}});
      if([400,410,497].includes(response.status)) return result(false);
      if(!response.ok) return reply(503,{error:'verification_unavailable'});
      const text=await response.text();if(text.length>32768) return reply(503,{error:'verification_unavailable'});
      const receipt=JSON.parse(text);
      // LAT uses production RVS, but its beta receipts must never unlock a live build.
      const matchingEnvironment=environment==='sandbox' ? receipt.testTransaction===true && receipt.betaProduct===false
        : environment==='lat' ? receipt.betaProduct===true && typeof receipt.testTransaction==='boolean'
        : receipt.testTransaction===false && receipt.betaProduct===false;
      const active=receipt.receiptId===input.receiptId && receipt.productId===sku && receipt.productType==='ENTITLED' && receipt.cancelDate===null && Number.isFinite(receipt.purchaseDate) && receipt.purchaseDate>0 && receipt.purchaseDate<=Date.now()+300_000 && matchingEnvironment;
      return result(active);
    } catch {return reply(503,{error:'verification_unavailable'});}
  };
}
