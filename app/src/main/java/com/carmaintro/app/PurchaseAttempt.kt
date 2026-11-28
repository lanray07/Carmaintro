package com.carmaintro.app

/** Accept a purchase callback once; a missing callback must never retry a financial action. */
internal class PurchaseAttempt<T>(private val schedule:(Long,()->Unit)->(()->Unit)) {
    private var epoch=0
    private var pending:T?=null
    private var cancelScheduled:(()->Unit)?=null
    val isPending:Boolean get()=pending!=null
    fun cancel() {epoch++;pending=null;cancelScheduled?.invoke();cancelScheduled=null}
    fun start(id:T,onTimeout:()->Unit) {
        cancel();pending=id
        val token=epoch
        cancelScheduled=schedule(120_000) {
            if(token==epoch && pending==id) {cancel();onTimeout()}
        }
    }
    fun accept(id:T):Boolean {
        if(pending!=id || pending==null)return false
        cancel()
        return true
    }
}
