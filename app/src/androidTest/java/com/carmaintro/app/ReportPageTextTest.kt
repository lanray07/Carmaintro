package com.carmaintro.app

import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.time.LocalDate

class ReportPageTextTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()

    @Test fun previewExposesOnlyDrawnPublicTextAndTracksTheCurrentPage() {
        assumeTrue(ui.activity.packageName.endsWith(".qa"))
        val context=ui.activity
        val folder=File(context.cacheDir,"report-text-qa").apply {mkdirs()}
        val pdf=File(folder,"test.pdf")
        val vehicle=Vehicle(name="PUBLIC SEMANTIC VEHICLE",vin="PRIVATE SEMANTIC VIN",registration="PRIVATE SEMANTIC REG")
        val row=LogEntry(vehicleId=vehicle.id,kind=RecordKind.SERVICE,date="2026-01-01",title="PUBLIC SEMANTIC SERVICE",privateNotes="PRIVATE SEMANTIC NOTES",provider="PRIVATE SEMANTIC PROVIDER",invoice="PRIVATE SEMANTIC INVOICE")
        val snapshot=ReportBuilder.snapshot(vehicle,listOf(row),emptyList(),emptyList(),ReportOptions(providers=false),LocalDate.of(2026,12,3))
        try {
            ReportPdf(context).generate(snapshot,pdf)
            val text=ReportPageText.read(pdf,2)
            assertEquals(2,text.size);assertTrue(text[0].contains(vehicle.name));assertFalse(text[0].contains(row.title));assertTrue(text[1].contains(row.title))
            assertFalse(text.joinToString().contains("PRIVATE SEMANTIC"))
            assertTrue(text.all {it.contains(context.getString(R.string.report_disclosure))})
            ui.runOnUiThread {context.setContent {MaterialTheme {ReportPreview(pdf) {}}}}
            val first=context.getString(R.string.page_of,1,2)
            val second=context.getString(R.string.page_of,2,2)
            fun descriptions(page:String)=ui.onNodeWithContentDescription(page).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()
            ui.waitUntil(15000) {ui.onAllNodesWithContentDescription(first).fetchSemanticsNodes().isNotEmpty()}
            assertTrue(descriptions(first).contains(vehicle.name))
            ui.onNodeWithText(context.getString(R.string.next)).performClick()
            ui.waitUntil(15000) {ui.onAllNodesWithContentDescription(second).fetchSemanticsNodes().isNotEmpty()}
            assertTrue(descriptions(second).contains(row.title));assertFalse(descriptions(second).contains("PRIVATE SEMANTIC"))
            // A copied/imported PDF must not inherit stale text from a different document.
            val original=pdf.readBytes();pdf.appendText("changed")
            assertTrue(ReportPageText.read(pdf,2).isEmpty());pdf.writeBytes(original)
            assertTrue(ReportPageText.read(pdf,3).isEmpty())
            File(folder,"test.pages.json").delete();assertTrue(ReportPageText.read(pdf,2).isEmpty())
        } finally {folder.deleteRecursively()}
    }
}
