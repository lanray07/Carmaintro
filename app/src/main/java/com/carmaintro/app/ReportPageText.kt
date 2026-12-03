package com.carmaintro.app

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/** Local preview semantics from the exact drawn text, never the database or original documents. */
internal object ReportPageText {
    private const val MAX_BYTES=8L*1024*1024
    private fun textFile(pdf:File)=File(pdf.parentFile,pdf.nameWithoutExtension+".pages.json")
    private fun digest(file:File):String {
        val hash=MessageDigest.getInstance("SHA-256")
        file.inputStream().use {input -> val buffer=ByteArray(8192);while(true) {val n=input.read(buffer);if(n<0) break;hash.update(buffer,0,n)}}
        return hash.digest().joinToString("") {"%02x".format(it)}
    }
    fun write(pdf:File,pages:List<String>) {
        val target=textFile(pdf)
        val data=JSONObject().put("format",1).put("pdf_sha256",digest(pdf)).put("pages",JSONArray(pages)).toString().toByteArray(Charsets.UTF_8)
        require(data.size<=MAX_BYTES) {"Report text is too large"}
        target.writeBytes(data)
    }
    fun read(pdf:File,pageCount:Int):List<String> = runCatching {
        val target=textFile(pdf)
        require(target.length() in 1..MAX_BYTES)
        val data=JSONObject(target.readText())
        require(data.getInt("format")==1 && data.getString("pdf_sha256")==digest(pdf))
        val pages=data.getJSONArray("pages");require(pages.length()==pageCount)
        List(pages.length()) {pages.getString(it)}
    }.getOrDefault(emptyList())
}
