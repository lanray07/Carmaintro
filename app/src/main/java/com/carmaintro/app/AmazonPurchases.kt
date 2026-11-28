package com.carmaintro.app

import android.content.Context
import com.amazon.device.iap.PurchasingListener
import com.amazon.device.iap.PurchasingService
import com.amazon.device.iap.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class PurchaseState(val configured:Boolean=false,val premium:Boolean=false,val price:String?=null,val busy:Boolean=false,val message:Int=R.string.purchase_not_configured)

/** Application-scoped listener. Vehicle data and documents never enter the purchasing requests. */
class AmazonPurchases private constructor(private val context:Context):PurchasingListener {
    private val mutable=MutableStateFlow(PurchaseState())
    val state=mutable.asStateFlow()
    private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    private var started=false
    private var generation=0
    private var user:String?=null
    private val requests=mutableMapOf<RequestId,Int>()
    private val receipts=ReceiptPages<Receipt>({it.receiptId})
    private val purchaseAttempt=PurchaseAttempt<RequestId> {millis,action ->
        val job=scope.launch {delay(millis);action()}
        val cancelJob:()->Unit={job.cancel()}
        cancelJob
    }
    private val refreshWatchdog=RefreshWatchdog {millis,action ->
        val job=scope.launch {delay(millis);action()}
        val cancelJob:()->Unit={job.cancel()}
        cancelJob
    }
    private val sku=BuildConfig.AMAZON_SKU
    private val endpoint=BuildConfig.AMAZON_VERIFICATION_URL
    private val configured:Boolean get()=sku.isNotBlank() && runCatching {URL(endpoint).let {it.protocol=="https" && it.userInfo==null}}.getOrDefault(false) && runCatching {context.assets.open("AppstoreAuthenticationKey.pem").use {it.read()!=-1}}.getOrDefault(false)
    fun start() {
        if(started || !configured) return
        try {PurchasingService.registerListener(context,this);PurchasingService.enablePendingPurchases();started=true;mutable.value=PurchaseState(configured=true,message=R.string.purchase_loading)} catch(_:Exception) {failure()}
    }
    fun refresh() {
        if(!started || mutable.value.busy) return
        refreshWatchdog.start(onRetry={
            if(mutable.value.busy && !purchaseAttempt.isPending) requestRefresh() else refreshWatchdog.cancel()
        },onTimeout={
            if(mutable.value.busy && !purchaseAttempt.isPending) {
                generation++;requests.clear();receipts.reset();user=null
                mutable.value=PurchaseState(configured=true,message=R.string.purchase_error)
            }
        })
        requestRefresh()
    }
    private fun requestRefresh() {
        generation++;user=null;receipts.reset();requests.clear()
        mutable.value=PurchaseState(configured=true,busy=true,message=R.string.purchase_loading)
        try {requests[PurchasingService.getUserData()]=generation} catch(_:Exception) {failure()}
    }
    fun restore()=refresh()
    fun purchase() {
        if(!started || user==null || mutable.value.busy || mutable.value.price==null || mutable.value.premium) return
        mutable.value=mutable.value.copy(busy=true,message=R.string.purchase_loading)
        try {
            purchaseAttempt.start(PurchasingService.purchase(sku)) {
                // The order may have completed. Never automatically purchase again.
                mutable.value=mutable.value.copy(busy=false,message=R.string.purchase_error)
            }
        } catch(_:Exception) {failure()}
    }
    private fun current(id:RequestId)=requests.remove(id)==generation
    private fun failure() {refreshWatchdog.cancel();purchaseAttempt.cancel();mutable.value=mutable.value.copy(busy=false,message=R.string.purchase_error)}
    private fun trace(value:String) {if(BuildConfig.DEBUG) android.util.Log.d("CarmaintroBilling",value)}
    override fun onUserDataResponse(response:UserDataResponse) {
        trace("user status=${response.requestStatus}")
        if(!current(response.requestId)) return
        if(response.requestStatus!=UserDataResponse.RequestStatus.SUCCESSFUL) {failure();return}
        user=response.userData.userId
        receipts.reset(user)
        try {requests[PurchasingService.getProductData(setOf(sku))]=generation;requests[PurchasingService.getPurchaseUpdates(true)]=generation} catch(_:Exception) {failure()}
    }
    override fun onProductDataResponse(response:ProductDataResponse) {
        trace("catalog status=${response.requestStatus} products=${response.productData?.size?:0}")
        if(!current(response.requestId)) return
        val product=if(response.requestStatus==ProductDataResponse.RequestStatus.SUCCESSFUL) response.productData[sku] else null
        mutable.value=mutable.value.copy(price=product?.takeIf {it.productType==ProductType.ENTITLED}?.price)
        if(product==null || product.productType!=ProductType.ENTITLED) mutable.value=mutable.value.copy(message=R.string.purchase_unavailable)
    }
    override fun onPurchaseUpdatesResponse(response:PurchaseUpdatesResponse) {
        trace("updates status=${response.requestStatus} rows=${response.receipts?.size?:0} more=${response.hasMore()}")
        if(!current(response.requestId)) return
        if(response.requestStatus!=PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL) {failure();return}
        try {receipts.append(response.userData.userId,response.receipts.filter {it.sku==sku && it.productType==ProductType.ENTITLED})} catch(_:IllegalArgumentException) {failure();return}
        if(response.hasMore()) {try {requests[PurchasingService.getPurchaseUpdates(false)]=generation} catch(_:Exception) {failure()};return}
        verify(receipts.values())
    }
    override fun onPurchaseResponse(response:PurchaseResponse) {
        if(!purchaseAttempt.accept(response.requestId)) return
        if(response.requestStatus==PurchaseResponse.RequestStatus.ALREADY_PURCHASED) {mutable.value=mutable.value.copy(busy=false);restore();return}
        if(response.requestStatus.name=="PENDING") {mutable.value=mutable.value.copy(busy=false,message=R.string.purchase_pending);return}
        if(response.requestStatus!=PurchaseResponse.RequestStatus.SUCCESSFUL || response.userData.userId!=user) {failure();return}
        val receipt=response.receipt
        if(receipt.sku!=sku || receipt.productType!=ProductType.ENTITLED) {failure();return}
        verify(listOf(receipt))
    }
    private fun verify(items:List<Receipt>) {
        val account=user ?: return failure();val token=generation
        scope.launch {
            try {
                var active=false
                for(receipt in items) {
                    if(receipt.isCanceled)continue
                    val valid=withContext(Dispatchers.IO) {verifyRemote(account,receipt.receiptId)}
                    if(token!=generation || user!=account) return@launch
                    if(valid && !receipt.isCanceled) {
                        active=true
                        // Delivery is idempotent: this is a non-consumable boolean entitlement.
                        mutable.value=mutable.value.copy(premium=true)
                        PurchasingService.notifyFulfillment(receipt.receiptId,FulfillmentResult.FULFILLED)
                    }
                }
                refreshWatchdog.cancel()
                mutable.value=mutable.value.copy(premium=active,busy=false,message=if(active) R.string.purchase_active else R.string.purchase_none)
            } catch(_:Exception) {if(token==generation && user==account) failure()}
        }
    }
    private fun verifyRemote(account:String,receipt:String):Boolean {
        val connection=URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod="POST";connection.connectTimeout=15_000;connection.readTimeout=15_000;connection.instanceFollowRedirects=false;connection.doOutput=true
            connection.setRequestProperty("Content-Type","application/json")
            val body=JSONObject().put("userId",account).put("receiptId",receipt).put("sku",sku).toString().toByteArray()
            connection.setFixedLengthStreamingMode(body.size);connection.outputStream.use {it.write(body)}
            require(connection.responseCode==200)
            val text=connection.inputStream.use {input -> val output=java.io.ByteArrayOutputStream();val buffer=ByteArray(1024);while(true) {val count=input.read(buffer);if(count<0) break;require(output.size()+count<=16_384);output.write(buffer,0,count)};output.toString("UTF-8")}
            val result=JSONObject(text)
            require(result.getString("userId")==account && result.getString("receiptId")==receipt && result.getString("sku")==sku)
            require(result.getString("environment")==BuildConfig.AMAZON_ENVIRONMENT)
            return result.getBoolean("active")
        } finally {connection.disconnect()}
    }
    companion object {
        @Volatile private var instance:AmazonPurchases?=null
        fun get(context:Context):AmazonPurchases=instance ?: synchronized(this) {instance ?: AmazonPurchases(context.applicationContext).also {instance=it}}
    }
}
