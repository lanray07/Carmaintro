package com.carmaintro.app

import org.junit.Assert.*
import org.junit.Test

class BillingEdgesTest {
    private class Clock {
        val callbacks=mutableListOf<()->Unit>()
        val attempt=PurchaseAttempt<String> {delay,callback ->
            assertEquals(120_000L,delay)
            callbacks.add(callback)
            val cancel:()->Unit={}
            cancel
        }
    }
    @Test fun duplicatePurchaseCallbackIsAcceptedOnlyOnce() {
        val c=Clock();var timeouts=0;c.attempt.start("purchase-1"){timeouts++}
        assertFalse(c.attempt.accept("unrelated"));assertTrue(c.attempt.isPending)
        assertTrue(c.attempt.accept("purchase-1"));assertFalse(c.attempt.accept("purchase-1"))
        c.callbacks[0]();assertEquals(0,timeouts)
    }
    @Test fun missingPurchaseCallbackReleasesWaitWithoutRepurchasing() {
        val c=Clock();var timeouts=0;c.attempt.start("purchase-1"){timeouts++}
        c.callbacks[0]();c.callbacks[0]()
        assertEquals(1,timeouts);assertFalse(c.attempt.isPending)
        assertFalse(c.attempt.accept("purchase-1")) // Late delivery must be recovered via Restore.
    }
    @Test fun previousPurchaseTimerCannotCancelANewAttempt() {
        val c=Clock();var timeouts=0;c.attempt.start("old"){timeouts++};c.attempt.start("new"){timeouts++}
        c.callbacks[0]();assertTrue(c.attempt.isPending);assertEquals(0,timeouts)
        assertFalse(c.attempt.accept("old"));assertTrue(c.attempt.accept("new"))
    }
    @Test fun explicitCancellationRejectsLateCallback() {
        val c=Clock();var timeouts=0;c.attempt.start("old"){timeouts++};c.attempt.cancel()
        c.callbacks[0]();assertEquals(0,timeouts);assertFalse(c.attempt.accept("old"))
    }
    private data class Row(val id:String,val cancelled:Boolean=false)
    @Test fun duplicatePaginatedReceiptsAreVerifiedOnceWithLatestCancellation() {
        val pages=ReceiptPages<Row>({it.id});pages.reset("account-a")
        pages.append("account-a",listOf(Row("one"),Row("two")))
        pages.append("account-a",listOf(Row("one",true),Row("three")))
        assertEquals(listOf(Row("one",true),Row("two"),Row("three")),pages.values())
    }
    @Test fun accountSwitchCannotMixPreviousReceipts() {
        val pages=ReceiptPages<Row>({it.id});pages.reset("account-a");pages.append("account-a",listOf(Row("one")))
        pages.reset("account-b")
        try {pages.append("account-a",listOf(Row("old")));fail("Old account accepted")} catch(_:IllegalArgumentException) {}
        assertTrue(pages.values().isEmpty())
        pages.append("account-b",listOf(Row("new")));assertEquals(listOf(Row("new")),pages.values())
    }
    @Test fun emptyIntermediateAndFinalRestorePagesDoNotInventEntitlements() {
        val pages=ReceiptPages<Row>({it.id});pages.reset("account-a")
        pages.append("account-a",emptyList());pages.append("account-a",emptyList())
        assertTrue(pages.values().isEmpty())
    }
    @Test fun endlessPaginationIsBounded() {
        val pages=ReceiptPages<Row>({it.id},maxPages=2);pages.reset("account-a")
        repeat(2){pages.append("account-a",listOf(Row("same")))}
        try {pages.append("account-a",emptyList());fail("Unlimited pagination accepted")} catch(_:IllegalArgumentException) {}
    }
    @Test fun oversizedPageFailsBeforeMutatingEarlierReceipts() {
        val pages=ReceiptPages<Row>({it.id},maxReceipts=2);pages.reset("account-a")
        pages.append("account-a",listOf(Row("one")))
        try {pages.append("account-a",listOf(Row("two"),Row("three")));fail("Receipt limit exceeded")} catch(_:IllegalArgumentException) {}
        assertEquals(listOf(Row("one")),pages.values())
    }
}
