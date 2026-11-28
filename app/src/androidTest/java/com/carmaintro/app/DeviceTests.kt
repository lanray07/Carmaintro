package com.carmaintro.app

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DeviceTests {
    private val context:Context=ApplicationProvider.getApplicationContext()
    @Test fun databasePersistsAfterReopenAndArchivesWithoutLosingRecords()= runBlocking {
        val filename="instrumentation-${System.nanoTime()}.db"
        var db=Room.databaseBuilder(context,GarageDatabase::class.java,filename).build()
        try {
            val vehicle=Vehicle(name="Fictional test car")
            db.dao().save(vehicle);db.dao().save(LogEntry(vehicleId=vehicle.id,kind=RecordKind.SERVICE,date="2026-01-01",title="Oil service",amount="180"))
            db.close();db=Room.databaseBuilder(context,GarageDatabase::class.java,filename).build()
            assertEquals(1,db.dao().vehicles().first().size);assertEquals("180",db.dao().entries().first().single().amount)
            db.dao().save(vehicle.copy(archived=true));assertEquals(1,db.dao().entries().first().size)
            db.dao().delete(vehicle);assertTrue(db.dao().entries().first().isEmpty())
        } finally {db.close();context.deleteDatabase(filename)}
    }
    @Test fun productionRendererCreatesMultipagePdfFromStoredRecords()= runBlocking {
        val db=Room.inMemoryDatabaseBuilder(context,GarageDatabase::class.java).build()
        try {
            val v=Vehicle(id="demo",name="Demonstration vehicle",make="Example",model="Tourer",year="2020",registration="SHOULD-NOT-EXPORT",vin="PRIVATE-VIN",purchased="2022-04-15")
            db.dao().save(v)
            repeat(35) { i -> db.dao().save(LogEntry(vehicleId=v.id,kind=if(i%3==0) RecordKind.REPAIR else RecordKind.SERVICE,date=LocalDate.of(2023,1,1).plusDays(i*25L).toString(),title=if(i==5) "Detailed recorded maintenance work. ".repeat(180) else "Owner-recorded service ${i+1}: oil, filter and inspection",odometer=(30000+i*650).toString(),amount="180.00",privateNotes="SECRET NOTES")) }
            val snapshot=ReportBuilder.snapshot(v,db.dao().entries().first(),emptyList(),emptyList(),ReportOptions(amounts=true),LocalDate.of(2026,11,27))
            val output=ReportPdf(context).generate(snapshot,File(context.getExternalFilesDir(null),"VEHICLE_RESALE_HISTORY.pdf"))
            assertTrue(output.length()>1000)
            ParcelFileDescriptor.open(output,ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor -> PdfRenderer(descriptor).use { renderer -> assertTrue(renderer.pageCount>=5); repeat(renderer.pageCount) { index -> renderer.openPage(index).use { assertEquals(595,it.width);assertEquals(842,it.height) } } } }
            assertNull(snapshot.registration);assertNull(snapshot.vin)
            val ordinary=snapshot.copy(rows=snapshot.rows.filterIndexed { i,_ -> i!=5 })
            assertEquals(0,java.math.BigDecimal("6120.00").compareTo(ordinary.totals.getValue("GBP")))
            ReportPdf(context).generate(ordinary,File(context.getExternalFilesDir(null),"VEHICLE_RESALE_HISTORY_STANDARD.pdf"))
            val configuration=android.content.res.Configuration(context.resources.configuration).apply {setLocale(java.util.Locale.FRANCE)}
            ReportPdf(context.createConfigurationContext(configuration),java.util.Locale.FRANCE).generate(ordinary,File(context.getExternalFilesDir(null),"VEHICLE_RESALE_HISTORY_FR.pdf"))
            Unit
        } finally {db.close()}
    }
    @Test fun vaultEncryptsImportedBytes() {
        val source=File(context.cacheDir,"vault-test.txt").apply {writeText("SENSITIVE-INVOICE-123")}
        val vault=DocumentVault(context)
        val entry=vault.import(android.net.Uri.fromFile(source),"v")
        val encrypted=File(context.filesDir,"vault/${entry.id}").readBytes()
        assertFalse(String(encrypted).contains("SENSITIVE-INVOICE-123"))
        val opened=vault.open(entry);assertEquals("SENSITIVE-INVOICE-123",opened.readText());opened.delete()
        vault.delete(entry.id);assertFalse(File(context.filesDir,"vault/${entry.id}").exists());source.delete()
    }
}
