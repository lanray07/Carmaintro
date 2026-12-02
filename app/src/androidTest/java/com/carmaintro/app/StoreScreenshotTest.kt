package com.carmaintro.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Real localized UI and report pages, using fictional records in the isolated QA app. */
class StoreScreenshotTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()

    @Test fun localizedResaleListingCaptures() {
        assumeTrue("Never alter the Amazon-installed app",ui.activity.packageName.endsWith(".qa"))
        val dao=GarageDatabase.get(ui.activity).dao()
        val prefs=ui.activity.getSharedPreferences("preferences",0)
        val previous=prefs.getString("language","")
        // Stable identity makes interrupted capture runs safe to rerun without duplicate fixtures.
        val vehicle=Vehicle(id="store-screenshot-tourer-2020",name="Carmaintro Tourer",year="2020",currency="EUR",unit=DistanceUnit.KM)
        val record=LogEntry(id="store-screenshot-service",vehicleId=vehicle.id,kind=RecordKind.SERVICE,date="2026-11-01",title="",odometer="72500",unit=DistanceUnit.KM,amount="180.00",currency="EUR")
        runBlocking {dao.delete(vehicle);dao.save(vehicle)} // Only this explicitly owned QA fixture.
        try {
            for((tag,_) in AppLocales.choices) {
                prefs.edit().putString("language",tag).commit()
                ui.activityRule.scenario.recreate()
                val cta=ui.activity.getString(R.string.report_cta)
                ui.waitUntil(20000) {ui.onAllNodesWithText(cta).fetchSemanticsNodes().isNotEmpty()}
                // Preview state intentionally survives activity recreation; dismiss any restored
                // window before capturing the dashboard rather than asserting its obscured nodes.
                val previewTitle=ui.activity.getString(R.string.preview)
                if(ui.onAllNodesWithText(previewTitle).fetchSemanticsNodes().isNotEmpty()) {
                    ui.onNodeWithContentDescription(ui.activity.getString(R.string.close)).performClick()
                }
                ui.onNodeWithText(previewTitle).assertDoesNotExist()
                runBlocking {dao.save(record.copy(title=ui.activity.getString(R.string.service)))}
                val selected=runBlocking {dao.vehicles().first().first()}
                if(selected.id!=vehicle.id) {
                    ui.onAllNodesWithText(selected.name,substring=true).onFirst().performClick()
                    ui.onNodeWithText(vehicle.name).performClick()
                }
                ui.onAllNodesWithText(ui.activity.getString(R.string.service)).onFirst().assertExists()
                val mileage=java.text.NumberFormat.getNumberInstance().format(72500)+" km"
                ui.onAllNodesWithText(mileage).onFirst().assertIsDisplayed()
                capture(tag,"dashboard")
                ui.onNodeWithText(cta).performScrollTo().performClick()
                ui.onNodeWithText(ui.activity.getString(R.string.report_privacy)).assertExists()
                capture(tag,"privacy")
                ui.onNodeWithText(ui.activity.getString(R.string.generate_preview)).assertIsDisplayed().performClick()
                ui.waitUntil(20000) {ui.onAllNodesWithText(ui.activity.getString(R.string.preview)).fetchSemanticsNodes().isNotEmpty()}
                val next=ui.activity.getString(R.string.next)
                ui.waitUntil(20000) {runCatching {ui.onNodeWithText(next).assertIsEnabled();true}.getOrDefault(false)}
                ui.waitUntil(20000) {ui.onAllNodesWithContentDescription(ui.activity.getString(R.string.page_of,1,2)).fetchSemanticsNodes().isNotEmpty()}
                capture(tag,"report")
                ui.onNodeWithText(next).performClick()
                ui.waitUntil(20000) {ui.onAllNodesWithContentDescription(ui.activity.getString(R.string.page_of,2,2)).fetchSemanticsNodes().isNotEmpty()}
                capture(tag,"history")
                ui.onNodeWithContentDescription(ui.activity.getString(R.string.close)).performClick()
                ui.waitUntil(10000) {ui.onAllNodesWithText(previewTitle).fetchSemanticsNodes().isEmpty()}
            }
        } finally {
            runBlocking {dao.delete(vehicle)}
            prefs.edit().putString("language",previous).commit()
            ui.activityRule.scenario.recreate()
        }
    }

    private fun capture(locale:String,screen:String) {
        ui.waitForIdle()
        android.os.SystemClock.sleep(650) // Native dialog fades are outside Compose's clock.
        val target=File(ui.activity.getExternalFilesDir(null),"store-ui/$locale-$screen.png")
        target.parentFile!!.mkdirs()
        val image=InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        target.outputStream().use {image.compress(Bitmap.CompressFormat.PNG,100,it)}
        image.recycle()
    }
}
