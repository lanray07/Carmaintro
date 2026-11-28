package com.carmaintro.app

/** One retry for SDK warm-up, then a bounded failure. Never initiates a purchase. */
internal class RefreshWatchdog(private val schedule:(Long,()->Unit)->(()->Unit)) {
    private var epoch=0
    private var cancelScheduled:(()->Unit)?=null
    fun cancel() {epoch++;cancelScheduled?.invoke();cancelScheduled=null}
    fun start(onRetry:()->Unit,onTimeout:()->Unit) {
        cancel()
        val token=epoch
        var retryAvailable=true
        fun arm() {
            cancelScheduled=schedule(30_000) {
                if(token==epoch) {
                    if(retryAvailable) {
                        retryAvailable=false
                        // Arm before retry: immediate completion can cancel the new deadline.
                        arm()
                        onRetry()
                    } else {
                        cancel()
                        onTimeout()
                    }
                }
            }
        }
        arm()
    }
}
