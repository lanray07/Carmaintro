import test from 'node:test';
import assert from 'node:assert/strict';
import {createVerifier} from './amazon-verification.mjs';
const sku='test.premium';
const input={userId:'test-user',receiptId:'receipt:+/=',sku};
const receipt={receiptId:input.receiptId,productId:sku,productType:'ENTITLED',cancelDate:null,purchaseDate:Date.now()-1000,testTransaction:false,betaProduct:false};
const request=(body=input)=>new Request('https://test/verify-amazon',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});
function verifier(result=receipt,status=200,sandbox=false) {return createVerifier({secret:'test-secret',sku,environment:sandbox?'sandbox':'production',fetcher:async(url)=> {assert.ok(url.startsWith(`https://appstore-sdk.amazon.com${sandbox?'/sandbox':''}/version/1.0/`));assert.ok(url.endsWith('/receiptId/receipt%3A%2B%2F%3D'));return Response.json(result,{status});}});}
test('active non-consumable receipt unlocks, response binds identifiers',async()=>assert.deepEqual(await (await verifier()(request())).json(),{...input,environment:'production',active:true}));
for(const [name,change] of Object.entries({cancelled:{cancelDate:Date.now()},'wrong SKU':{productId:'other'},'wrong type':{productType:'CONSUMABLE'},'wrong receipt':{receiptId:'other'},'test in production':{testTransaction:true},'beta in production':{betaProduct:true},'missing cancellation status':{cancelDate:undefined},'invalid purchase date':{purchaseDate:null}})) test(name,async()=>assert.equal((await (await verifier({...receipt,...change})(request())).json()).active,false));
test('sandbox permits test purchases only in configured environment',async()=>assert.equal((await (await verifier({...receipt,testTransaction:true},200,true)(request())).json()).active,true));
for(const status of [400,410,497]) test(`Amazon ${status} revokes`,async()=>assert.equal((await (await verifier({},status)(request())).json()).active,false));
for(const status of [429,496,500]) test(`Amazon ${status} does not grant`,async()=>assert.equal((await verifier({},status)(request())).status,503));
test('duplicate validation is idempotent',async()=>{const verify=verifier();assert.deepEqual(await (await verify(request())).json(),await (await verify(request())).json());});
test('bad input never reaches Amazon',async()=>{const verify=createVerifier({secret:'secret',sku,fetcher:()=>assert.fail('Unexpected request')});assert.equal((await verify(request({...input,sku:'wrong'}))).status,400);assert.equal((await verify(request({...input,userId:''}))).status,400);assert.equal((await verify(request({...input,receiptId:'x'.repeat(5000)}))).status,413);});
test('transport failure stays unavailable',async()=>{const verify=createVerifier({secret:'secret',sku,fetcher:async()=>{throw new Error('offline');}});assert.equal((await verify(request())).status,503);});

test('redirects use Workers-compatible manual mode and never grant',async()=>{let calls=0;const verify=createVerifier({secret:'secret',sku,fetcher:async(url,init)=>{calls++;assert.equal(init.redirect,'manual');return new Response(null,{status:302,headers:{Location:'https://example.com'}});}});assert.equal((await verify(request())).status,503);assert.equal(calls,1);});

for(const environment of ['sandbox','lat','production']) for(const testTransaction of [false,true]) for(const betaProduct of [false,true]) {
  test(`${environment} isolates test=${testTransaction}, beta=${betaProduct}`,async()=>{
    const verify=createVerifier({secret:'secret',sku,environment,fetcher:async(url)=>{
      assert.equal(url.includes('/sandbox/'),environment==='sandbox');
      return Response.json({...receipt,testTransaction,betaProduct});
    }});
    const body=await (await verify(request())).json();
    assert.equal(body.environment,environment);
    assert.equal(body.active,environment==='sandbox'?testTransaction&&!betaProduct:environment==='lat'?betaProduct:!testTransaction&&!betaProduct);
  });
}
test('unknown verifier environment is rejected',()=>assert.throws(()=>createVerifier({secret:'secret',sku,environment:'typo'})));
test('LAT rejects missing transaction flags',async()=>{const verify=createVerifier({secret:'secret',sku,environment:'lat',fetcher:async()=>Response.json({...receipt,betaProduct:true,testTransaction:undefined})});assert.equal((await (await verify(request())).json()).active,false);});
