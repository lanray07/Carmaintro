package com.carmaintro.app

/** Account-bound, bounded accumulation before any receipt is verified or fulfilled. */
internal class ReceiptPages<T>(private val id:(T)->String,private val maxPages:Int=100,private val maxReceipts:Int=1000) {
    private var owner:String?=null
    private var pages=0
    private val items=linkedMapOf<String,T>()
    fun reset(account:String?=null) {owner=account;pages=0;items.clear()}
    fun append(account:String,rows:List<T>) {
        require(owner!=null && account==owner) {"Receipt account changed"}
        require(pages<maxPages) {"Receipt page limit exceeded"}
        // Validate before mutation, including unique IDs introduced in this page.
        val incoming=rows.associateBy(id)
        require((items.keys+incoming.keys).size<=maxReceipts) {"Receipt limit exceeded"}
        pages++
        items.putAll(incoming)
    }
    fun values():List<T> = items.values.toList()
}
