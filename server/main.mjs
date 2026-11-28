import http from 'node:http';
import {createVerifier} from './amazon-verification.mjs';

if(!process.env.AMAZON_ENVIRONMENT)throw new Error('AMAZON_ENVIRONMENT is required');
const verify=createVerifier({secret:process.env.AMAZON_SHARED_SECRET,sku:process.env.AMAZON_PREMIUM_SKU,environment:process.env.AMAZON_ENVIRONMENT});
// Memory-only rate limits for one process. A multi-instance deployment must also limit at its edge.
const limits=new Map();
http.createServer(async (incoming,outgoing)=> {
  const send=(status,body)=> {outgoing.writeHead(status,{'Content-Type':'application/json','Cache-Control':'no-store'});outgoing.end(JSON.stringify(body));};
  if(incoming.url!=='/verify-amazon') return send(404,{error:'not_found'});
  const now=Date.now(),ip=incoming.socket.remoteAddress;
  for(const [key,value] of limits) if(value.until<now) limits.delete(key);
  let limit=limits.get(ip);
  if(!limit) {if(limits.size>=10000) return send(503,{error:'busy'});limit={until:now+60000,count:0};limits.set(ip,limit);}
  if(++limit.count>60) return send(429,{error:'rate_limited'});
  if(incoming.method!=='POST') return send(405,{error:'method_not_allowed'});
  try {
    let length=0;const chunks=[];
    for await(const chunk of incoming) {length+=chunk.length;if(length>4096) {send(413,{error:'request_too_large'});return;}chunks.push(chunk);}
    const response=await verify(new Request('https://localhost/verify-amazon',{method:'POST',headers:{'content-type':incoming.headers['content-type']??''},body:Buffer.concat(chunks)}));
    outgoing.writeHead(response.status,Object.fromEntries(response.headers));outgoing.end(await response.text());
  } catch {send(400,{error:'invalid_request'});}
}).listen(Number(process.env.PORT??8080),'127.0.0.1');
