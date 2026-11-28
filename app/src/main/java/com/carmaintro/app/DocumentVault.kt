package com.carmaintro.app

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class DocumentVault(private val context: Context) {
    private val directory = File(context.filesDir,"vault").apply { mkdirs() }
    private fun key(): SecretKey = synchronized(keyLock) {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey("carmaintro_documents",null) as? SecretKey)?.let { return@synchronized it }
        KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder("carmaintro_documents",KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        }.generateKey()
    }
    fun import(uri: Uri, vehicleId: String): Attachment {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE,key()) }
        val id = UUID.randomUUID().toString()
        val target = File(directory,id)
        try {
            context.contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input)
                target.outputStream().use { output ->
                    output.write(cipher.iv.size); output.write(cipher.iv)
                    val buffer = ByteArray(8192); var total = 0
                    while(true) { val count = input.read(buffer); if(count < 0) break; total += count; require(total <= 20 * 1024 * 1024); cipher.update(buffer,0,count)?.let(output::write) }
                    output.write(cipher.doFinal())
                }
            }
            val name=runCatching { context.contentResolver.query(uri,arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),null,null,null)?.use { cursor -> if(cursor.moveToFirst()) cursor.getString(0).take(200) else null } }.getOrNull() ?: "Document"
            return Attachment(id,vehicleId,name,context.contentResolver.getType(uri) ?: "application/octet-stream")
        } catch(e: Exception) { target.delete(); throw e }
    }
    fun delete(id: String) { require(id.matches(Regex("[a-f0-9-]{36}"))); File(directory,id).delete() }
    fun write(id:String,bytes:ByteArray) {
        require(id.matches(Regex("[a-f0-9-]{36}")) && bytes.size<=20*1024*1024)
        val target=File(directory,id)
        require(!target.exists())
        val cipher=Cipher.getInstance("AES/GCM/NoPadding").apply {init(Cipher.ENCRYPT_MODE,key())}
        try {target.outputStream().use {it.write(cipher.iv.size);it.write(cipher.iv);it.write(cipher.doFinal(bytes))}}catch(e:Exception){target.delete();throw e}
    }
    fun open(item: Attachment): File {
        require(item.id.matches(Regex("[a-f0-9-]{36}")))
        val result = File(context.cacheDir,"reports/document-${item.id}" + if(item.mime=="application/pdf") ".pdf" else ".image")
        val plaintext=read(item.id)
        result.parentFile?.mkdirs(); result.writeBytes(plaintext)
        return result
    }
    fun read(id: String): ByteArray {
        require(id.matches(Regex("[a-f0-9-]{36}")))
        val file=File(directory,id)
        require(file.length() in 29..(20L*1024*1024+29))
        val bytes = file.readBytes()
        val ivSize = bytes[0].toInt()
        require(ivSize==12 && bytes.size>ivSize+1)
        val cipher=Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,bytes.copyOfRange(1,1+ivSize))) }
        return cipher.doFinal(bytes,1+ivSize,bytes.size-1-ivSize)
    }
    fun clear() { directory.listFiles()?.forEach { it.delete() } }
    companion object {private val keyLock=Any()}
}
