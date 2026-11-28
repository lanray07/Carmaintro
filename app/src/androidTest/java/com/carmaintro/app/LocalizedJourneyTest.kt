package com.carmaintro.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import java.io.File

class LocalizedJourneyTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    private fun capture(name:String) {
        ui.waitForIdle()
        android.os.SystemClock.sleep(400) // Let the native window fade complete before pixel capture.
        ui.waitForIdle()
        val image=InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(ui.activity.getExternalFilesDir(null),name).outputStream().use {image.compress(Bitmap.CompressFormat.PNG,100,it)}
    }
    @Test fun frenchInterfaceAndReportPreviewUseFrenchResources() {
        val dao=GarageDatabase.get(ui.activity).dao()
        val v=Vehicle(name="Véhicule de démonstration",make="Exemple",model="Familiale",year="2020",currency="EUR",unit=DistanceUnit.KM)
        try {
            ui.activity.getSharedPreferences("preferences",0).edit().putString("language","fr").commit()
            ui.activityRule.scenario.recreate()
            runBlocking {
                dao.save(v)
                dao.save(LogEntry(vehicleId=v.id,kind=RecordKind.SERVICE,date="2026-11-01",title="Révision : vidange et remplacement du filtre",odometer="72500",unit=DistanceUnit.KM,amount="180.00",currency="EUR"))
            }
            ui.waitUntil(10000) {ui.onAllNodesWithText("Préparer le rapport de revente").fetchSemanticsNodes().isNotEmpty()}
            ui.onAllNodesWithText("Tableau de bord").onFirst().assertExists()
            capture("journey-dashboard-fr.png")
            ui.onNodeWithText("Préparer le rapport de revente").performScrollTo().performClick()
            ui.onNodeWithText("Inclure le VIN").performScrollTo().assertExists()
            capture("journey-report-privacy-fr.png")
            ui.onNodeWithText("Générer l’aperçu").performClick()
            ui.waitUntil(15000) {ui.onAllNodesWithText("Aperçu du rapport").fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText("Enregistrer le PDF").assertExists()
            ui.waitUntil(10000) {runCatching {ui.onNodeWithText("Suivant").assertIsEnabled();true}.getOrDefault(false)}
            capture("journey-report-preview-fr.png")
            ui.onNodeWithText("Suivant").performClick()
            ui.waitUntil(10000) {ui.onAllNodesWithContentDescription("Page 2 sur 2").fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText("Page 2 sur ",substring=true).assertExists()
            capture("journey-report-timeline-fr.png")
        } finally {
            runBlocking {dao.delete(v)}
            ui.activity.getSharedPreferences("preferences",0).edit().putString("language","").commit()
            ui.activityRule.scenario.recreate()
        }
    }
}
