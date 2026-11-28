package com.carmaintro.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import java.util.Locale

class WorldwideReportTests {
    private val context:Context=ApplicationProvider.getApplicationContext()
    @Test fun everyLocaleRendersStructuredMultipageReportWithoutPrivateFields() {
        val folder=File(context.getExternalFilesDir(null),"worldwide-reports").apply {mkdirs()}
        val manifest=JSONArray()
        AppLocales.choices.forEach { (tag,_) ->
            val locale=Locale.forLanguageTag(tag)
            val config=Configuration(context.resources.configuration).apply {setLocale(locale);setLayoutDirection(locale)}
            val local=context.createConfigurationContext(config)
            val title=local.getString(R.string.report_title)
            if(locale.language!="en") assertNotEquals(context.createConfigurationContext(Configuration(config).apply {setLocale(Locale.UK)}).getString(R.string.report_title),title)
            listOf(0,1,2,5,21).forEach {count -> assertFalse(local.resources.getQuantityString(R.plurals.record_count,count,count).contains("%1\$d"))}
            val vehicle=Vehicle(id="locale-v",name=local.getString(R.string.overview),vin="PRIVATE-VIN",registration="PRIVATE-REG")
            val entry=RecordRules.normalize(LogEntry(id="locale-e",vehicleId=vehicle.id,kind=RecordKind.REPAIR,date="2026-01-01",title=local.getString(R.string.repair),workDetails=(local.getString(R.string.parts_description)+" · ").repeat(220),provider="Example Garage",invoice="PRIVATE-INVOICE",privateNotes="SECRET NOTES",labour="60.00",partsCost="90.00",tax="30.00"))
            val snapshot=ReportBuilder.snapshot(vehicle,listOf(entry),emptyList(),listOf(Attachment("proof",vehicle.id,"Example receipt","application/pdf",entry.id)),ReportOptions(amounts=true,documentIndex=true),LocalDate.of(2026,11,28))
            assertEquals(0,"180".toBigDecimal().compareTo(snapshot.totals.getValue("GBP")))
            assertNull(snapshot.vin);assertNull(snapshot.rows.single().invoice);assertEquals(listOf("D001"),snapshot.rows.single().evidence)
            val output=ReportPdf(local,locale).generate(snapshot,File(folder,"$tag.pdf"))
            var pages=0
            ParcelFileDescriptor.open(output,ParcelFileDescriptor.MODE_READ_ONLY).use {descriptor -> PdfRenderer(descriptor).use {pdf -> pages=pdf.pageCount;assertTrue(pages>=2);repeat(pages) {index -> pdf.openPage(index).use {page -> val bitmap=Bitmap.createBitmap(595,842,Bitmap.Config.ARGB_8888);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);assertEquals(595,bitmap.width);bitmap.recycle()}}}}
            manifest.put(JSONObject().put("locale",tag).put("title",title).put("file",output.name).put("pages",pages).put("disclosure",local.getString(R.string.report_disclosure)))
        }
        File(folder,"manifest.json").writeText(manifest.toString(2))
    }
    @Test fun documentReplacementPreservesLinkPhotoAndRejectsStaleChange()=runBlocking {
        val db=Room.inMemoryDatabaseBuilder(context,GarageDatabase::class.java).build()
        try {
            val v=Vehicle(id="replace-v",name="Fixture",photoAttachmentId="old")
            val e=LogEntry(id="replace-e",vehicleId=v.id,kind=RecordKind.SERVICE,date="2026-01-01",title="Fixture")
            val old=Attachment("old",v.id,"Owner label","image/jpeg",e.id);val fresh=Attachment("new",v.id,"New file","image/jpeg")
            db.dao().save(v);db.dao().save(e);db.dao().save(old);db.dao().replaceDocument(old,fresh)
            assertEquals("new",db.dao().vehicleById(v.id)!!.photoAttachmentId);assertNull(db.dao().attachmentById("old"));assertEquals(e.id,db.dao().attachmentById("new")!!.entryId);assertEquals(old.name,db.dao().attachmentById("new")!!.name)
            try {db.dao().replaceDocument(old,fresh.copy(id="third"));fail("Stale replacement accepted")} catch(expected:IllegalArgumentException) {}
            assertNull(db.dao().attachmentById("third"))
        } finally {db.close()}
    }
    @Test fun presetsRoundtripWithoutAutoEnablingSensitiveDefaultsAndImagesFailGracefully() {
        assertFalse(ReportOptions().invoices);assertFalse(ReportOptions().vin)
        val options=ReportOptions(vin=true,invoices=true,sections=setOf(RecordKind.REPAIR))
        assertEquals(options,ReportPreset.decode(ReportPreset.encode(options)));assertNull(ReportPreset.decode("broken"))
        assertNull(VehicleImages.decode(byteArrayOf()));assertNull(VehicleImages.decode("not an image".toByteArray()))
        val bitmap=Bitmap.createBitmap(120,80,Bitmap.Config.ARGB_8888);val bytes=ByteArrayOutputStream().also {bitmap.compress(Bitmap.CompressFormat.JPEG,90,it)}.toByteArray();bitmap.recycle()
        val decoded=VehicleImages.decode(bytes,64)!!;assertTrue(decoded.width<=64 && decoded.height<=64);decoded.recycle()
        val rotated=File(context.cacheDir,"orientation-${System.nanoTime()}.jpg")
        try {
            rotated.writeBytes(bytes)
            android.media.ExifInterface(rotated.absolutePath).apply {setAttribute(android.media.ExifInterface.TAG_ORIENTATION,"6");saveAttributes()}
            val photo=VehicleImages.decode(rotated.readBytes())!!;assertEquals(80,photo.width);assertEquals(120,photo.height);photo.recycle()
        } finally {rotated.delete()}
    }
}
