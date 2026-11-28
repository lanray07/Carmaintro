package com.carmaintro.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File

class PremiumIconTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()
    @Test fun adaptiveIconRendersAndPremiumSectionKeepsLocalizedLabel() {
        val context=ui.activity
        val drawable=context.getDrawable(R.mipmap.ic_launcher)!!
        assertTrue(drawable is AdaptiveIconDrawable)
        val bitmap=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888)
        drawable.setBounds(0,0,512,512);drawable.draw(Canvas(bitmap))
        assertNotEquals(0,bitmap.getPixel(256,256))
        File(context.getExternalFilesDir(null),"premium-launcher-native.png").outputStream().use {bitmap.compress(Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()
        val mask=context.getDrawable(R.drawable.ic_brand_monochrome_premium)!!
        val mono=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);mask.setBounds(0,0,512,512);mask.draw(Canvas(mono))
        File(context.getExternalFilesDir(null),"premium-monochrome-native.png").outputStream().use {mono.compress(Bitmap.CompressFormat.PNG,100,it)};mono.recycle()
        ui.onNodeWithText(context.getString(R.string.more)).performClick()
        ui.onNodeWithText(context.getString(R.string.premium)).performScrollTo().assertExists()
        ui.waitForIdle();android.os.SystemClock.sleep(650)
        val image=InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        File(context.getExternalFilesDir(null),"premium-panel-native.png").outputStream().use {image.compress(Bitmap.CompressFormat.PNG,100,it)};image.recycle()
    }
}
