package com.carmaintro.app

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.security.SecureRandom
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.CipherOutputStream
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Versioned portable backup, independent of the original device's Keystore. Never uploads. */
class PortableBackup(private val context:Context,private val database:GarageDatabase=GarageDatabase.get(context)) {
    private val magic="CRMBKP02".toByteArray(Charsets.US_ASCII)
    private val maxBytes=64L*1024*1024
    private fun key(password:CharArray,salt:ByteArray):SecretKeySpec {
        require(password.size in 12..256)
        val spec=PBEKeySpec(password,salt,600_000,256)
        return try {SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded,"AES")} finally {spec.clearPassword()}
    }
    private fun json(value:Any):JSONObject=JSONObject().apply {
        value.javaClass.declaredFields.filterNot {java.lang.reflect.Modifier.isStatic(it.modifiers) || it.isSynthetic}.forEach {field -> field.isAccessible=true;val item=field.get(value);put(field.name,when(item){null -> JSONObject.NULL;is Enum<*> -> item.name;else -> item})}
    }
    private fun array(items:List<Any>)=JSONArray().apply {items.forEach {put(json(it))}}
    suspend fun export(uri:Uri,password:CharArray) {
        try {
            val db=database
            val snapshot=db.withTransaction {val dao=db.dao();GarageState(dao.vehicles().first(),dao.entries().first(),dao.schedules().first(),dao.attachments().first())}
            val data=JSONObject().put("format",2).put("vehicles",array(snapshot.vehicles)).put("entries",array(snapshot.entries)).put("schedules",array(snapshot.schedules)).put("documents",array(snapshot.documents))
            val salt=ByteArray(16).also(SecureRandom()::nextBytes)
            val cipher=Cipher.getInstance("AES/GCM/NoPadding").apply {init(Cipher.ENCRYPT_MODE,key(password,salt))}
            context.contentResolver.openOutputStream(uri).use {output ->
                requireNotNull(output);output.write(magic);output.write(salt);output.write(cipher.iv)
                ZipOutputStream(CipherOutputStream(output,cipher)).use {zip ->
                    zip.putNextEntry(ZipEntry("records.json"));val metadata=data.toString().toByteArray();require(metadata.size<=8*1024*1024);zip.write(metadata);zip.closeEntry()
                    var total=metadata.size.toLong()
                    snapshot.documents.forEach {doc -> val bytes=DocumentVault(context).read(doc.id);total+=bytes.size;require(total<=maxBytes);zip.putNextEntry(ZipEntry("documents/${doc.id}"));zip.write(bytes);zip.closeEntry()}
                }
            }
        } finally {password.fill('\u0000')}
    }
    suspend fun restore(uri:Uri,password:CharArray):Int {
        val temporary=File(context.cacheDir,"restore-${UUID.randomUUID()}.zip")
        val created=mutableListOf<String>()
        var committed=false
        try {
            // Authentication must complete before parsing or changing any live record.
            context.contentResolver.openInputStream(uri).use {source ->
                val input=DataInputStream(requireNotNull(source));val header=ByteArray(magic.size);input.readFully(header);require(header.contentEquals(magic))
                val salt=ByteArray(16);val iv=ByteArray(12);input.readFully(salt);input.readFully(iv)
                val cipher=Cipher.getInstance("AES/GCM/NoPadding").apply {init(Cipher.DECRYPT_MODE,key(password,salt),GCMParameterSpec(128,iv))}
                temporary.outputStream().use {out -> val buffer=ByteArray(8192);var total=0L;while(true){val count=input.read(buffer);if(count<0) break;total+=count;require(total<=maxBytes+1024*1024);cipher.update(buffer,0,count)?.let(out::write)};out.write(cipher.doFinal())}
            }
            val files=mutableMapOf<String,ByteArray>();var expanded=0L
            ZipInputStream(temporary.inputStream()).use {zip ->
                while(true) {val entry=zip.nextEntry ?: break;require(entry.name=="records.json" || entry.name.matches(Regex("documents/[a-f0-9-]{36}")));require(entry.name !in files);val bytes=ByteArrayOutputStream();val buffer=ByteArray(8192)
                    while(true){val count=zip.read(buffer);if(count<0) break;expanded+=count;require(expanded<=maxBytes);bytes.write(buffer,0,count)};files[entry.name]=bytes.toByteArray();require(files.size<=2000)
                }
            }
            val metadata=requireNotNull(files.remove("records.json"));require(metadata.size<=8*1024*1024)
            val data=JSONObject(metadata.toString(Charsets.UTF_8));require(data.getInt("format")==2)
            fun <T> decode(name:String,reader:(JSONObject)->T):List<T> {val array=data.getJSONArray(name);require(array.length()<=100_000);return (0 until array.length()).map {reader(array.getJSONObject(it))}}
            val vehicles=decode("vehicles",::vehicle)
            val entries=decode("entries",::entry)
            val schedules=decode("schedules",::schedule)
            val docs=decode("documents") {Attachment(it.getString("id"),it.getString("vehicleId"),it.getString("name"),it.getString("mime"),it.optString("entryId").takeIf {id -> id.isNotBlank() && id!="null"})}
            val ids=vehicles.map {it.id}.toSet();require(ids.size==vehicles.size)
            require(entries.map {it.id}.distinct().size==entries.size && schedules.map {it.id}.distinct().size==schedules.size && docs.map {it.id}.distinct().size==docs.size)
            require(entries.all {it.vehicleId in ids} && schedules.all {it.vehicleId in ids} && docs.all {it.vehicleId in ids})
            require(docs.all {it.id.matches(Regex("[a-f0-9-]{36}")) && "documents/${it.id}" in files} && files.size==docs.size)
            vehicles.forEach {v -> require(v.name.isNotBlank());java.util.Currency.getInstance(v.currency);listOf(v.purchasePrice,v.estimatedValue,v.financeInterest,v.financePrincipal).filter {it.isNotBlank()}.forEach {Money(it.toBigDecimal(),v.currency)}}
            entries.forEach {row -> require(RecordRules.normalize(row)==row);RecordRules.validateChronology(row,entries.filter {it.vehicleId==row.vehicleId})}
            schedules.forEach {task -> if(task.dueDate.isNotBlank()) java.time.LocalDate.parse(task.dueDate);if(task.dueMileage.isNotBlank()) require(task.dueMileage.toBigDecimal().signum()>=0);if(task.months.isNotBlank()) require(task.months.toInt() in 1..120);if(task.distance.isNotBlank()) require(task.distance.toBigDecimal().signum()>0)}
            require(docs.all {doc -> doc.entryId==null || entries.any {it.id==doc.entryId && it.vehicleId==doc.vehicleId}})
            val remap=docs.associate {it.id to UUID.randomUUID().toString()}
            val vault=DocumentVault(context)
            docs.forEach {doc -> val id=remap.getValue(doc.id);vault.write(id,files.getValue("documents/${doc.id}"));created.add(id)}
            val db=database;val old=db.dao().attachments().first()
            db.withTransaction {
                val dao=db.dao();dao.clearVehicles()
                vehicles.forEach {dao.save(it.copy(photoAttachmentId=remap[it.photoAttachmentId].orEmpty()))}
                entries.forEach {dao.upsertEntry(it)}
                schedules.forEach {dao.save(it)}
                docs.forEach {dao.save(it.copy(id=remap.getValue(it.id)))}
            }
            committed=true
            old.forEach {vault.delete(it.id)}
            return vehicles.size
        } finally {password.fill('\u0000');temporary.delete();if(!committed) created.forEach {DocumentVault(context).delete(it)}}
    }
    private fun vehicle(j:JSONObject)=Vehicle(id=j.getString("id"),name=j.getString("name"),make=j.optString("make"),model=j.optString("model"),year=j.optString("year"),registration=j.optString("registration"),vin=j.optString("vin"),currency=j.getString("currency"),unit=DistanceUnit.valueOf(j.getString("unit")),purchased=j.optString("purchased"),purchasePrice=j.optString("purchasePrice"),sold=j.optString("sold"),archived=j.getBoolean("archived"),photoAttachmentId=j.optString("photoAttachmentId"),vehicleType=j.optString("vehicleType"),fuelType=j.optString("fuelType"),transmission=j.optString("transmission"),country=j.optString("country"),estimatedValue=j.optString("estimatedValue"),financeInterest=j.optString("financeInterest"),financePrincipal=j.optString("financePrincipal"))
    private fun entry(j:JSONObject)=LogEntry(id=j.getString("id"),vehicleId=j.getString("vehicleId"),kind=RecordKind.valueOf(j.getString("kind")),date=j.getString("date"),title=j.getString("title"),odometer=j.optString("odometer"),unit=DistanceUnit.valueOf(j.getString("unit")),amount=j.optString("amount"),currency=j.getString("currency"),quantity=j.optString("quantity"),fullTank=j.getBoolean("fullTank"),privateNotes=j.optString("privateNotes"),correctionReason=j.optString("correctionReason"),createdAt=j.getLong("createdAt"),workDetails=j.optString("workDetails"),provider=j.optString("provider"),invoice=j.optString("invoice"),partsDescription=j.optString("partsDescription"),labour=j.optString("labour"),partsCost=j.optString("partsCost"),tax=j.optString("tax"),expires=j.optString("expires"),result=j.optString("result"),advisories=j.optString("advisories"),position=j.optString("position"),tread=j.optString("tread"),pressure=j.optString("pressure"),warrantyTerms=j.optString("warrantyTerms"),volumeUnit=j.optString("volumeUnit","L"))
    private fun schedule(j:JSONObject)=Schedule(id=j.getString("id"),vehicleId=j.getString("vehicleId"),title=j.getString("title"),dueDate=j.optString("dueDate"),dueMileage=j.optString("dueMileage"),source=j.optString("source"),months=j.optString("months"),distance=j.optString("distance"),lastDate=j.optString("lastDate"),lastMileage=j.optString("lastMileage"),sourceEntryId=j.optString("sourceEntryId"))
}
