package com.carmaintro.app

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Bitmap
import java.io.File
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class PremiumEnforcementTest {
    private class IntentProbe(private val actions:Set<String>):Instrumentation.ActivityMonitor() {
        val seen=AtomicInteger()
        override fun onStartActivity(intent:Intent):Instrumentation.ActivityResult? {
            if(intent.action !in actions) return null
            seen.incrementAndGet()
            return Instrumentation.ActivityResult(Activity.RESULT_CANCELED,null)
        }
    }
    private fun capture(name:String) {
        ui.waitForIdle();android.os.SystemClock.sleep(400)
        val folder=File(ui.activity.getExternalFilesDir(null),"premium-policy-qa").apply {mkdirs()}
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()?.let {shot ->
            File(folder,name).outputStream().use {shot.compress(Bitmap.CompressFormat.PNG,100,it)};shot.recycle()
        }
    }
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    private fun qa()=assumeTrue("Use isolated QA purchasing configuration",ui.activity.packageName.endsWith(".qa"))
    private fun label(id:Int)=ui.activity.getString(id)

    @Test fun overlappingFreeVehicleSavesCannotExceedOneAndExistingDataStaysEditable()=runBlocking {
        qa()
        val db=Room.inMemoryDatabaseBuilder(ui.activity,GarageDatabase::class.java).build()
        try {
            val dao=db.dao()
            val results=coroutineScope {
                (1..2).map {index -> async(Dispatchers.Default) {
                    try {dao.saveVehicleWithPolicy(Vehicle(name="Free concurrency $index",archived=true),false);true}
                    catch(_:PremiumRequiredException) {false}
                }}.awaitAll()
            }
            assertEquals(1,results.count {it});assertEquals(1,dao.vehicleCount())
            val existing=dao.vehicles().first().single()
            dao.saveVehicleWithPolicy(existing.copy(name="Still editable without Premium"),false)
            dao.saveVehicleWithPolicy(Vehicle(name="Verified Premium vehicle"),true)
            assertEquals(2,dao.vehicleCount())
            // A restore can preserve more than one existing vehicle; loss of Premium must not delete them.
            dao.saveVehicleWithPolicy(existing.copy(name="Existing above free limit"),false)
            assertEquals(2,dao.vehicleCount())
            try {dao.saveVehicleWithPolicy(Vehicle(name="Denied additional free vehicle"),false);fail("Limit bypassed")}
            catch(_:PremiumRequiredException) {}
            assertEquals(2,dao.vehicleCount())
        } finally {db.close()}
    }

    @Test fun freeReportPreviewIsAvailableButAllThreeExportsOpenThePaywall() {
        qa()
        val dao=GarageDatabase.get(ui.activity).dao()
        val v=Vehicle(name="Fictional free report QA")
        runBlocking {dao.save(v);dao.save(LogEntry(vehicleId=v.id,kind=RecordKind.SERVICE,date="2026-11-01",title="Fictional free service"))}
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val documentMonitor=IntentProbe(setOf(Intent.ACTION_CREATE_DOCUMENT,Intent.ACTION_CHOOSER)).also {instrumentation.addMonitor(it)}
        try {
            ui.waitUntil(10000){ui.onAllNodesWithText(v.name,substring=true).fetchSemanticsNodes().isNotEmpty()}
            ui.onNodeWithText(label(R.string.report_cta)).performScrollTo().performClick()
            ui.onNodeWithText(label(R.string.generate_preview)).performClick()
            ui.waitUntil(15000){ui.onAllNodesWithText(label(R.string.preview)).fetchSemanticsNodes().isNotEmpty()}
            for(id in listOf(R.string.export,R.string.share,R.string.save_csv)) {
                val action=ui.onNodeWithText(label(id));runCatching {action.performScrollTo()};action.performClick()
                ui.onNodeWithText(label(R.string.premium_access_note)).assertExists()
                if(id==R.string.export) capture("free-report-export-paywall.png")
                ui.onNodeWithText(label(R.string.close)).performClick()
                ui.onNodeWithText(label(R.string.preview)).assertExists()
            }
            assertEquals("Free export opened an external document writer",0,documentMonitor.seen.get())
            assertEquals(1,runBlocking {dao.vehicleCount()})
        } finally {instrumentation.removeMonitor(documentMonitor);runBlocking {dao.delete(v)}}
    }

    @Test fun freeAdditionalVehicleAndBackupCreationAreGatedButRestorePickerIsAvailable() {
        qa()
        val dao=GarageDatabase.get(ui.activity).dao()
        val v=Vehicle(name="Fictional retained vehicle QA",archived=true)
        runBlocking {dao.save(v)}
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val restoreMonitor=IntentProbe(setOf(Intent.ACTION_OPEN_DOCUMENT)).also {instrumentation.addMonitor(it)}
        try {
            ui.waitUntil(10000){ui.onAllNodesWithText(v.name,substring=true).fetchSemanticsNodes().isNotEmpty()}
            ui.onAllNodesWithContentDescription(label(R.string.add_vehicle)).onFirst().performClick()
            ui.onNodeWithText(label(R.string.premium_access_note)).assertExists()
            ui.onNodeWithText(label(R.string.close)).performClick()
            ui.onNodeWithText(label(R.string.more)).performClick()
            ui.onNodeWithText(label(R.string.create_backup)).performScrollTo().performClick()
            ui.onNodeWithText(label(R.string.premium_access_note)).assertExists()
            capture("free-backup-create-paywall.png")
            ui.onNodeWithText(label(R.string.close)).performClick()
            ui.onNodeWithText(label(R.string.restore_backup)).performScrollTo().performClick()
            ui.waitForIdle()
            assertEquals("Restore must stay available without Premium",1,restoreMonitor.seen.get())
            assertEquals(v,runBlocking {dao.vehicleById(v.id)})
        } finally {instrumentation.removeMonitor(restoreMonitor);runBlocking {dao.delete(v)}}
    }
}
