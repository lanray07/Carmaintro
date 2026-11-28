package com.carmaintro.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.UUID

class UpgradeBackupTests {
    private val context:Context=ApplicationProvider.getApplicationContext()
    @Test fun versionOneUpgradePreservesHistoryAndValidatesSchema()=runBlocking {
        val name="migration-${UUID.randomUUID()}.db"
        val path=context.getDatabasePath(name);path.parentFile!!.mkdirs()
        val schema=JSONObject(InstrumentationRegistry.getInstrumentation().context.assets.open("database-v1.json").bufferedReader().readText()).getJSONObject("database")
        SQLiteDatabase.openOrCreateDatabase(path,null).use { old ->
            val entities=schema.getJSONArray("entities")
            for(i in 0 until entities.length()) {val e=entities.getJSONObject(i);val table=e.getString("tableName");old.execSQL(e.getString("createSql").replace("\${TABLE_NAME}",table));val indices=e.getJSONArray("indices");for(j in 0 until indices.length()) old.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}",table))}
            old.execSQL("INSERT INTO Vehicle VALUES ('v','Preserved car','','','','','','GBP','MI','','','','0','')")
            old.execSQL("INSERT INTO LogEntry VALUES ('e','v','SERVICE','2026-01-01','Preserved service','1000','MI','180','GBP','','0','Private note','',1)")
            old.version=1
        }
        val db=Room.databaseBuilder(context,GarageDatabase::class.java,name).addMigrations(GarageDatabase.MIGRATION_1_2).build()
        try {assertEquals("Preserved car",db.dao().vehicles().first().single().name);val row=db.dao().entries().first().single();assertEquals("180",row.amount);assertEquals("Private note",row.privateNotes);assertEquals("",row.workDetails)} finally {db.close();context.deleteDatabase(name)}
    }
    @Test fun portableBackupRoundtripAndAuthenticationFailurePreserveLiveData()=runBlocking {
        val db=Room.inMemoryDatabaseBuilder(context,GarageDatabase::class.java).build()
        val vault=DocumentVault(context);val sourceId=UUID.randomUUID().toString()
        val file=File(context.cacheDir,"test-${UUID.randomUUID()}.crmbackup")
        try {
            val vehicle=Vehicle(id="backup-v",name="Backup car",photoAttachmentId=sourceId)
            val row=LogEntry(id="backup-e",vehicleId=vehicle.id,kind=RecordKind.REPAIR,date="2026-01-01",title="Brake work",amount="180",workDetails="Pads replaced")
            db.dao().save(vehicle);db.dao().save(row);vault.write(sourceId,"PRIVATE RECEIPT".toByteArray());db.dao().save(Attachment(sourceId,vehicle.id,"Receipt","text/plain",row.id))
            val backup=PortableBackup(context,db);backup.export(Uri.fromFile(file),"test-only-password-123".toCharArray())
            assertFalse(String(file.readBytes()).contains("PRIVATE RECEIPT"))
            db.dao().save(vehicle.copy(name="Keep on failed restore"))
            try {backup.restore(Uri.fromFile(file),"wrong-password-123".toCharArray());fail("Wrong passphrase accepted")} catch(expected:Exception) {}
            assertEquals("Keep on failed restore",db.dao().vehicles().first().single().name)
            val original=file.readBytes();file.writeBytes(original.copyOf().apply {this[lastIndex]=(this[lastIndex].toInt() xor 1).toByte()})
            try {backup.restore(Uri.fromFile(file),"test-only-password-123".toCharArray());fail("Tampered backup accepted")} catch(expected:Exception) {}
            assertEquals("Keep on failed restore",db.dao().vehicles().first().single().name)
            file.writeBytes(original);assertEquals(1,backup.restore(Uri.fromFile(file),"test-only-password-123".toCharArray()))
            assertEquals("Backup car",db.dao().vehicles().first().single().name)
            val doc=db.dao().attachments().first().single();assertNotEquals(sourceId,doc.id);assertEquals(row.id,doc.entryId)
            assertEquals("PRIVATE RECEIPT",String(vault.read(doc.id)));assertEquals(doc.id,db.dao().vehicles().first().single().photoAttachmentId)
        } finally {db.dao().attachments().first().forEach {vault.delete(it.id)};vault.delete(sourceId);db.close();file.delete()}
    }
}
