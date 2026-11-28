package com.carmaintro.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Runs beside the Amazon LAT app, with fictional records and purchasing disabled. */
class ReportRecreationTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    @Test fun reportFiltersAndPreviewSurviveActivityRecreation() {
        assumeTrue("Use the isolated QA variant",ui.activity.packageName.endsWith(".qa"))
        val dao=GarageDatabase.get(ui.activity).dao()
        val vehicle=Vehicle(name="Fictional recreation QA",vin="PRIVATE_ROTATION_VIN",registration="PRIVATE_ROTATION_REG")
        runBlocking {
            dao.save(vehicle)
            dao.save(LogEntry(vehicleId=vehicle.id,kind=RecordKind.SERVICE,date="2026-01-02",title="PUBLIC ROTATION SERVICE",amount="180.00",provider="PRIVATE_ROTATION_PROVIDER"))
        }
        fun label(id:Int)=ui.activity.getString(id)
        try {
            ui.waitUntil(10000){ui.onAllNodesWithText(vehicle.name).fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText(label(R.string.report_cta)).performScrollTo().performClick()
            ui.onNodeWithText(label(R.string.from_date)).performTextInput("2026-01-01")
            ui.onNodeWithText(label(R.string.to_date)).performTextInput("2026-12-31")
            ui.onNodeWithContentDescription(label(R.string.include_providers)).performScrollTo().performClick()
            ui.onNodeWithContentDescription(label(R.string.include_amounts)).performScrollTo().performClick()
            ui.activityRule.scenario.recreate()
            ui.onNodeWithText(label(R.string.report_options)).assertExists()
            ui.onNodeWithText("2026-01-01").assertExists()
            ui.onNodeWithText("2026-12-31").assertExists()
            ui.onNodeWithContentDescription(label(R.string.include_providers)).assertIsOff()
            ui.onNodeWithContentDescription(label(R.string.include_amounts)).assertIsOn()
            ui.onNodeWithText(label(R.string.generate_preview)).performClick()
            ui.waitUntil(15000){ui.onAllNodesWithText(label(R.string.preview)).fetchSemanticsNodes().isNotEmpty()}
            ui.waitUntil(10000){runCatching{ui.onNodeWithText(label(R.string.next)).assertIsEnabled();true}.getOrDefault(false)}
            ui.onNodeWithText(label(R.string.next)).performClick()
            ui.onNodeWithText(label(R.string.zoom_width)).performClick()
            ui.activityRule.scenario.recreate()
            ui.onNodeWithText(label(R.string.preview)).assertExists()
            ui.onNodeWithText(label(R.string.fit_page)).assertExists()
            val secondPage=ui.activity.getString(R.string.page_of,2,2)
            ui.waitUntil(10000){ui.onAllNodesWithContentDescription(secondPage).fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText(secondPage).assertExists()
            val folder=ui.activity.getExternalFilesDir(null)!!
            val pdf=File(ui.activity.cacheDir,"reports").listFiles()!!.filter{it.extension=="pdf"}.maxBy{it.lastModified()}
            pdf.copyTo(File(folder,"report-recreation.pdf"),overwrite=true)
            File(pdf.parentFile,pdf.nameWithoutExtension+".csv").copyTo(File(folder,"report-recreation.csv"),overwrite=true)
            ui.waitForIdle()
            InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()?.let {shot->
                File(folder,"report-recreation.png").outputStream().use{shot.compress(Bitmap.CompressFormat.PNG,100,it)}
                shot.recycle()
            }
        } finally {runBlocking{dao.delete(vehicle)}}
    }
}
