package com.carmaintro.app

import android.content.pm.ActivityInfo
import android.app.UiAutomation
import android.os.Build
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.util.Locale

/** Physical-device preview checks, isolated from the Amazon-installed app and its data. */
class ReportAccessibilityTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    @Test fun landscapeLargeTextKeepsReportAndActionsReachable()=check("en-GB",false)
    @Test fun portraitLargeTextKeepsReportAndActionsReachable()=check("en-GB",true)
    @Test fun germanLargeTextKeepsReportAndActionsReachable()=check("de",false)
    @Test fun arabicLargeTextKeepsReportAndActionsReachable()=check("ar",true)

    @Test fun compactPhoneLargeTextKeepsReportAndActionsReachable()=check("de",true,true)

    private fun check(tag:String,portrait:Boolean,compact:Boolean=false) {
        assumeTrue("Use the isolated QA variant",ui.activity.packageName.endsWith(".qa"))
        val orientation=ui.activity.requestedOrientation
        val previousLocale=Locale.getDefault()
        val expected=if(portrait) Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE
        val automation=InstrumentationRegistry.getInstrumentation().uiAutomation
        @Suppress("DEPRECATION") val originalRotation=ui.activity.windowManager.defaultDisplay.rotation
        val rotateDisplay=Build.VERSION.SDK_INT>=36 && ui.activity.resources.configuration.smallestScreenWidthDp>=600
        // Android 16 intentionally ignores activity orientation locks on tablets.
        // Exercise an actual display rotation instead of opting the app out of adaptive behavior.
        if(rotateDisplay) automation.setRotation(if(ui.activity.resources.configuration.orientation==expected) originalRotation else (originalRotation+1)%4)
        else ui.runOnUiThread {ui.activity.requestedOrientation=if(portrait) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}
        ui.waitUntil(10000){ui.activity.resources.configuration.orientation==expected}
        // The configuration value can change before the recreated activity's
        // initial composition has settled. Do not replace its content mid-launch.
        ui.waitForIdle()
        val locale=Locale.forLanguageTag(tag)
        val config=Configuration(ui.activity.resources.configuration).apply {setLocale(locale);setLayoutDirection(locale);fontScale=2f}
        val owner=ui.activity
        val originalConfig=Configuration(owner.resources.configuration)
        @Suppress("DEPRECATION")
        val local=owner.also {ui.runOnUiThread {it.resources.updateConfiguration(config,it.resources.displayMetrics)}}
        Locale.setDefault(locale)
        val folder=File(ui.activity.getExternalFilesDir(null),"report-accessibility").apply {mkdirs()}
        val stem="${if(compact) "compact-" else ""}$tag-${if(portrait) "portrait" else "landscape"}-2x"
        val file=File(folder,"$stem.pdf")
        val v=Vehicle(name="Fictional accessibility QA")
        val entry=LogEntry(vehicleId=v.id,kind=RecordKind.SERVICE,date="2026-11-01",title="Fictional service record",amount="180.00")
        val snapshot=ReportBuilder.snapshot(v,listOf(entry),emptyList(),emptyList(),ReportOptions(),LocalDate.of(2026,11,28))
        ReportPdf(local,locale).generate(snapshot,file)
        File(folder,"$stem.csv").writeText(ReportCsv.render(snapshot,listOf("Date","Category","Title","Odometer","Amount","Currency")) {local.getString(kindLabel(it))})
        try {
            ui.runOnUiThread {
                ui.activity.setContent {
                    val density=LocalDensity.current
                    CompositionLocalProvider(LocalContext provides local,LocalConfiguration provides config,
                        LocalActivityResultRegistryOwner provides owner,
                        LocalDensity provides Density(density.density,2f),
                        LocalLayoutDirection provides if(tag=="ar") LayoutDirection.Rtl else LayoutDirection.Ltr) {
                        MaterialTheme {ReportPreview(file,modifier=if(compact) Modifier.size(360.dp,640.dp) else Modifier) {}}
                    }
                }
            }
            val page=local.getString(R.string.page_of,1,2)
            try {
                ui.waitUntil(15000){ui.onAllNodesWithContentDescription(page).fetchSemanticsNodes().isNotEmpty()}
            } catch(error:Throwable) {
                capture(folder,"$stem-failure.png")
                File(folder,"$stem-failure-semantics.txt").writeText(ui.onAllNodes(isRoot(),useUnmergedTree=true).fetchSemanticsNodes().joinToString("\n"))
                throw error
            }
            // Measure in dp: Android 14+ nonlinear font scaling and different display
            // densities make a fixed 50-pixel threshold invalid. The normal title line is 28dp.
            val enlargedTitleMinimum=32f*ui.activity.resources.displayMetrics.density
            assertTrue("Dialog did not enlarge the title",ui.onNodeWithText(local.getString(R.string.preview)).fetchSemanticsNode().boundsInRoot.height>=enlargedTitleMinimum)
            val image=ui.onNodeWithContentDescription(page)
            runCatching {image.performScrollTo()}
            capture(folder,"$stem-preview.png")
            image.assertIsDisplayed()
            assertTrue("Report page collapsed at 200% text",image.fetchSemanticsNode().boundsInRoot.height>=180f)
            for(id in listOf(R.string.next,R.string.export,R.string.share,R.string.save_csv,R.string.spoken_feedback)) {
                val action=ui.onNodeWithText(local.getString(id))
                try {
                    action.performScrollTo()
                    action.assertIsDisplayed().assertHasClickAction()
                } catch(error:Throwable) {
                    capture(folder,"$stem-action-$id-failure.png")
                    throw AssertionError("Report action ${local.getString(id)} is not reachable",error)
                }
            }
            capture(folder,"$stem-actions.png")
            ui.onNodeWithContentDescription(local.getString(R.string.close)).assertExists()
        } finally {
            Locale.setDefault(previousLocale)
            ui.runOnUiThread {
                @Suppress("DEPRECATION")
                ui.activity.resources.updateConfiguration(originalConfig,ui.activity.resources.displayMetrics)
                ui.activity.requestedOrientation=orientation
            }
            if(rotateDisplay) {automation.setRotation(originalRotation);automation.setRotation(UiAutomation.ROTATION_UNFREEZE)}
        }
    }
    private fun capture(folder:File,name:String) {
        ui.waitForIdle()
        // Android dialog fade is outside the Compose animation clock.
        android.os.SystemClock.sleep(400)
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()?.let {shot ->
            File(folder,name).outputStream().use {shot.compress(Bitmap.CompressFormat.PNG,100,it)}
            shot.recycle()
        }
    }
}
