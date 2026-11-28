package com.carmaintro.app

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class WorldwideUiTests {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    @Test fun everyLocaleShowsDashboardAndPrivacyControlsWithRtlForArabic() {
        val dao=GarageDatabase.get(ui.activity).dao()
        val prefs=ui.activity.getSharedPreferences("preferences",0)
        val previous=prefs.getString("language","")
        val fixture=Vehicle(name="Carmaintro localization fixture ${System.nanoTime()}")
        runBlocking {dao.save(fixture)}
        try {
            for((tag,_) in AppLocales.choices) {
                prefs.edit().putString("language",tag).commit();ui.activityRule.scenario.recreate()
                val cta=ui.activity.getString(R.string.report_cta)
                ui.waitUntil(15000) {ui.onAllNodesWithText(cta).fetchSemanticsNodes().isNotEmpty()}
                val first=runBlocking {dao.vehicles().first().first()}
                if(first.id!=fixture.id) {
                    ui.onAllNodesWithText(first.name,substring=true).onFirst().performClick()
                    ui.onNodeWithText(fixture.name).performClick()
                }
                ui.onNodeWithText(fixture.name,substring=true).assertExists()
                if(tag=="ar") assertEquals(android.view.View.LAYOUT_DIRECTION_RTL,ui.activity.resources.configuration.layoutDirection)
                capture("$tag-dashboard.png")
                ui.onNodeWithText(cta).performScrollTo().performClick()
                ui.onNodeWithText(ui.activity.getString(R.string.report_privacy)).assertExists()
                ui.onNodeWithText(ui.activity.getString(R.string.include_vin)).performScrollTo().assertExists()
                capture("$tag-sharing.png")
            }
        } finally {
            runBlocking {dao.delete(fixture)}
            prefs.edit().putString("language",previous).commit();ui.activityRule.scenario.recreate()
        }
    }
    private fun capture(name:String) {
        ui.mainClock.advanceTimeBy(1000);ui.waitForIdle()
        // Dialog window fades run on Android's real clock, outside Compose's test clock.
        android.os.SystemClock.sleep(650)
        val target=File(ui.activity.getExternalFilesDir(null),"worldwide-ui/$name");target.parentFile!!.mkdirs()
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().let {image -> target.outputStream().use {image.compress(Bitmap.CompressFormat.PNG,100,it)};image.recycle()}
    }
}
