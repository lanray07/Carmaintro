package com.carmaintro.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Uses an explicitly named fictional test vehicle; never bundled as production seed data. */
class UserJourneyTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    private fun capture(name:String) {
        ui.waitForIdle()
        android.os.SystemClock.sleep(400) // Compose idleness does not include native window animation.
        ui.waitForIdle()
        val shot=InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(ui.activity.getExternalFilesDir(null),name).outputStream().use {shot.compress(Bitmap.CompressFormat.PNG,100,it)}
    }
    @Test fun createVehicleRecordAndPreviewResaleReport() {
        val dao=GarageDatabase.get(ui.activity).dao()
        var id:String?=null
        try {
            ui.onAllNodesWithContentDescription("Add vehicle").onFirst().performClick()
            ui.onNodeWithText("Vehicle nickname").performTextInput("Fictional journey vehicle")
            ui.onNodeWithText("Manufacturer").performTextInput("Example")
            ui.onNodeWithText("Model").performTextInput("Tourer")
            ui.onNodeWithText("Save").performClick()
            ui.waitUntil(10000) { ui.onAllNodesWithText("Add record").fetchSemanticsNodes().isNotEmpty() && ui.onAllNodesWithText("Vehicle nickname").fetchSemanticsNodes().isEmpty() }
            id=runBlocking { dao.vehicles().first().first {it.name=="Fictional journey vehicle"}.id }
            ui.onNodeWithText("Add record").performScrollTo().performClick()
            val recognition=android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            if(ui.activity.packageManager.resolveActivity(recognition,0)==null) {
                ui.onNodeWithText("Dictate a record description").performScrollTo().performClick()
                ui.onNodeWithText("Speech input is unavailable on this device. Use the form instead.").assertExists()
            }
            ui.onNodeWithText("Work completed / description").performTextInput("Oil and filter service")
            ui.onNodeWithText("Odometer").performTextInput("48250")
            ui.onNodeWithText("Amount (optional)").performScrollTo().performTextInput("180.00")
            ui.onNodeWithText("Save").performClick()
            ui.waitUntil(10000) { ui.onAllNodesWithText("Oil and filter service").fetchSemanticsNodes().isNotEmpty() }
            capture("journey-dashboard-en.png")
            ui.onNodeWithText("Prepare resale report").performScrollTo().performClick()
            ui.onNodeWithText("Include VIN").performScrollTo().assertExists()
            capture("journey-report-privacy-en.png")
            ui.onNodeWithText("Generate preview").performClick()
            ui.waitUntil(15000) { ui.onAllNodesWithText("Report preview").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Save PDF").assertExists();ui.onNodeWithText("Share PDF").assertExists()
            ui.waitUntil(10000) {runCatching {ui.onNodeWithText("Next").assertIsEnabled();true}.getOrDefault(false)}
            ui.onNodeWithText("Zoom to width").performClick()
            ui.onNodeWithText("Fit page").performClick()
            capture("journey-report-preview-en.png")
            ui.onNodeWithText("Next").performClick()
            ui.waitUntil(10000) {ui.onAllNodesWithContentDescription("Page 2 of 2").fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText("Page 2 of 2").assertExists()
            capture("journey-report-timeline-en.png")
            ui.onNodeWithContentDescription("Close").performClick()
        } finally {
            id?.let { identifier -> runBlocking { dao.vehicles().first().find { it.id==identifier }?.let {dao.delete(it)} } }
        }
    }
}
