package com.carmaintro.app

import org.junit.Assert.*
import org.junit.Test

class RefreshWatchdogTest {
    private class Clock {
        val callbacks=mutableListOf<()->Unit>()
        val cancelled=mutableSetOf<Int>()
        val watchdog=RefreshWatchdog {delay,callback ->
            assertEquals(30_000L,delay)
            val index=callbacks.size;callbacks.add(callback)
            val cancel:()->Unit={cancelled.add(index);Unit}
            cancel
        }
    }
    @Test fun coldSdkTimeoutRetriesReadOnlyRefreshAndCompletionStopsDeadline() {
        val clock=Clock();var reads=1;var failures=0
        clock.watchdog.start({reads++},{failures++})
        clock.callbacks[0]()
        assertEquals(2,reads);assertEquals(0,failures)
        clock.watchdog.cancel() // SDK receipt verification completed on the retry.
        clock.callbacks[1]() // Even an already queued timer cannot revoke success.
        assertEquals(2,reads);assertEquals(0,failures)
    }
    @Test fun repeatedSdkSilenceFailsAfterOneRetry() {
        val clock=Clock();var retries=0;var failures=0
        clock.watchdog.start({retries++},{failures++})
        clock.callbacks[0]();clock.callbacks[1]();clock.callbacks[1]()
        assertEquals(1,retries);assertEquals(1,failures)
    }
    @Test fun supersededRefreshCannotRetryOrFailCurrentRequest() {
        val clock=Clock();var stale=0;var current=0
        clock.watchdog.start({stale++},{stale++})
        clock.watchdog.start({current++},{current++})
        clock.callbacks[0]()
        assertEquals(0,stale);assertEquals(0,current)
        clock.callbacks[1]()
        assertEquals(1,current)
    }
    @Test fun synchronousRetryCompletionCancelsNewTimer() {
        val clock=Clock();var failures=0
        clock.watchdog.start({clock.watchdog.cancel()},{failures++})
        clock.callbacks[0]();clock.callbacks[1]()
        assertTrue(1 in clock.cancelled);assertEquals(0,failures)
    }
}
