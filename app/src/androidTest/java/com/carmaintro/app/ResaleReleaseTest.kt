package com.carmaintro.app

import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.LocalDate
import java.util.Locale

class ResaleReleaseTest {
    @Test fun mixedCurrencyLongHistoryEvidenceAndMetricSchedulesRenderWithPrivacyDefaults() {
        val context:Context=ApplicationProvider.getApplicationContext()
        val folder=File(context.getExternalFilesDir(null),"resale-release").apply {mkdirs()}
        val vehicle=Vehicle(id="release-v",name="Fictional release QA vehicle",unit=DistanceUnit.KM,vin="DO_NOT_SHARE_VIN",registration="DO_NOT_SHARE_REG")
        val service=LogEntry(id="service",vehicleId=vehicle.id,kind=RecordKind.SERVICE,date="2026-01-01",title="PUBLIC SERVICE",unit=DistanceUnit.KM,odometer="48250",amount="180.00",currency="GBP",workDetails="PUBLIC WORK DETAILS · ".repeat(350),provider="DO_NOT_SHARE_PROVIDER",invoice="DO_NOT_SHARE_INVOICE",privateNotes="DO_NOT_SHARE_NOTES")
        val repair=service.copy(id="repair",kind=RecordKind.REPAIR,title="PUBLIC REPAIR",date="2026-02-01",amount="240.00",currency="EUR",workDetails="PUBLIC REPAIR DETAILS")
        val quote=service.copy(id="quote",kind=RecordKind.QUOTE,title="DO_NOT_SHARE_QUOTE",amount="999.00")
        val docs=(1..80).map {Attachment("doc-$it",vehicle.id,"PUBLIC EVIDENCE $it — supporting maintenance document","application/pdf",service.id)}+Attachment("excluded",vehicle.id,"DO_NOT_SHARE_FILTERED_DOCUMENT","application/pdf",quote.id)
        val schedule=Schedule(id="metric",vehicleId=vehicle.id,title="PUBLIC METRIC SERVICE",dueDate="2027-01-01",dueMileage="60000")
        val image=Bitmap.createBitmap(64,48,Bitmap.Config.ARGB_8888).apply {eraseColor(Color.rgb(28,112,96))}
        val photo=ByteArrayOutputStream().also {image.compress(Bitmap.CompressFormat.PNG,100,it)}.toByteArray();image.recycle()
        val manifest=JSONArray()
        for(tag in listOf("en-GB","ar","ja-JP")) {
            val locale=Locale.forLanguageTag(tag)
            val local=context.createConfigurationContext(Configuration(context.resources.configuration).apply {setLocale(locale);setLayoutDirection(locale)})
            val snapshot=ReportBuilder.snapshot(vehicle,listOf(service,repair,quote),listOf(schedule),docs,ReportOptions(amounts=true,documentIndex=true,photo=true,providers=false),LocalDate.of(2026,11,28)).copy(photoBytes=photo)
            assertEquals(DistanceUnit.KM,snapshot.distanceUnit)
            assertEquals(setOf("GBP","EUR"),snapshot.totals.keys);assertEquals(80,snapshot.documentCount)
            val file=ReportPdf(local,locale).generate(snapshot,File(folder,"$tag.pdf"))
            File(folder,"$tag.csv").writeText(ReportCsv.render(snapshot,listOf(R.string.date,R.string.record_history,R.string.title,R.string.odometer,R.string.amount,R.string.currency,R.string.work_details,R.string.provider_name,R.string.invoice_reference,R.string.evidence_references).map {local.getString(it)}) {local.getString(kindLabel(it))})
            val pages=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY).use {descriptor->PdfRenderer(descriptor).use {it.pageCount}}
            assertTrue(pages>=5)
            manifest.put(JSONObject().put("locale",tag).put("file",file.name).put("pages",pages).put("disclosure",local.getString(R.string.report_disclosure)))
        }
        File(folder,"manifest.json").writeText(manifest.toString(2))
    }
}
