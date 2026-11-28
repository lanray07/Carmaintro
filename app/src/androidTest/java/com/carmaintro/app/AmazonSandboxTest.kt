package com.carmaintro.app

import android.graphics.Bitmap
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Opt-in integration test: uses Amazon App Tester and the deployed sandbox RVS, never a fake verifier. */
@RunWith(AndroidJUnit4::class)
class AmazonSandboxTest {
    private val instrumentation=InstrumentationRegistry.getInstrumentation()
    private fun root():AccessibilityNodeInfo?=instrumentation.uiAutomation.windows.mapNotNull {it.root}.firstOrNull {it.packageName?.toString()=="com.amazon.sdktestclient"}?:instrumentation.uiAutomation.rootInActiveWindow
    private fun waitFor(timeout:Long=30000,condition:()->Boolean) {
        val deadline=android.os.SystemClock.elapsedRealtime()+timeout
        while(!condition()) {
            if(android.os.SystemClock.elapsedRealtime()>=deadline) {capture("timeout");fail("Sandbox condition timed out; inspect the device capture")}
            android.os.SystemClock.sleep(150)
        }
    }
    private fun capture(name:String) {
        val context=instrumentation.targetContext
        File(context.getExternalFilesDir(null),"amazon-$name-state.txt").writeText(AmazonPurchases.get(context).state.value.toString())
        val root=root()
        val lines=mutableListOf<String>()
        fun visit(node:AccessibilityNodeInfo?) {
            if(node==null)return
            lines.add(listOf(node.packageName,node.text,node.contentDescription,node.viewIdResourceName,if(node.isCheckable) "checked=${node.isChecked}" else "").joinToString(" | "))
            for(i in 0 until node.childCount)visit(node.getChild(i))
        }
        visit(root)
        File(context.getExternalFilesDir(null),"amazon-$name-window.txt").writeText(lines.joinToString("\n"))
        instrumentation.uiAutomation.takeScreenshot()?.let {image->
            File(context.getExternalFilesDir(null),"amazon-$name.png").outputStream().use {image.compress(Bitmap.CompressFormat.PNG,100,it)}
            image.recycle()
        }
    }
    private fun clickTesterText(text:String):Boolean {
        var backwards=false
        fun find(node:AccessibilityNodeInfo?):Boolean {
            if(node==null)return false
            val label=node.text?.toString()?.replace(Regex("^\\d+\\.\\s*"),"")
            if(node.packageName?.toString()=="com.amazon.sdktestclient" && label.equals(text,true) && !node.isVisibleToUser) {
                val bounds=android.graphics.Rect();node.getBoundsInScreen(bounds);backwards=bounds.bottom<=0
            }
            if(node.packageName?.toString()=="com.amazon.sdktestclient" && node.isVisibleToUser && label.equals(text,true)) {
                var target:AccessibilityNodeInfo?=node
                while(target!=null && !target.isClickable)target=target.parent
                if(target?.performAction(AccessibilityNodeInfo.ACTION_CLICK)==true)return true
                // App Tester's accordion headings expose touch handling without ACTION_CLICK.
                val bounds=android.graphics.Rect();node.getBoundsInScreen(bounds)
                if(bounds.isEmpty)return false
                val time=android.os.SystemClock.uptimeMillis()
                for((offset,action) in listOf(0L to android.view.MotionEvent.ACTION_DOWN,60L to android.view.MotionEvent.ACTION_UP)) {
                    val event=android.view.MotionEvent.obtain(time,time+offset,action,bounds.exactCenterX(),bounds.exactCenterY(),0)
                    event.source=android.view.InputDevice.SOURCE_TOUCHSCREEN
                    instrumentation.uiAutomation.injectInputEvent(event,true);event.recycle()
                }
                return true
            }
            for(i in 0 until node.childCount)if(find(node.getChild(i)))return true
            return false
        }
        val window=root()
        if(find(window))return true
        fun scroll(node:AccessibilityNodeInfo?):Boolean {
            if(node==null)return false
            if(node.isScrollable && node.packageName?.toString()=="com.amazon.sdktestclient")return node.performAction(if(backwards) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
            for(i in 0 until node.childCount)if(scroll(node.getChild(i)))return true
            return false
        }
        scroll(window)
        return false
    }
    private fun cancelCarmaintroTransaction() {
        val window=root()?:error("App Tester window unavailable")
        val sku=window.findAccessibilityNodeInfosByViewId("com.amazon.sdktestclient:id/sku").single {it.text?.toString()==BuildConfig.AMAZON_SKU}
        var row:AccessibilityNodeInfo?=sku.parent
        while(row!=null) {
            val packages=row.findAccessibilityNodeInfosByViewId("com.amazon.sdktestclient:id/package_name")
            val buttons=row.findAccessibilityNodeInfosByViewId("com.amazon.sdktestclient:id/cancel_button")
            if(packages.size==1 && packages.single().text?.toString()=="com.carmaintro.app" && buttons.size==1) {
                assertTrue("Cancel only this app's sandbox transaction",buttons.single().performAction(AccessibilityNodeInfo.ACTION_CLICK));return
            }
            row=row.parent
        }
        error("No uniquely scoped Carmaintro transaction cancel button")
    }
    @Test fun catalogPurchaseAndRestoreAgainstAmazonSandbox() {
        val args=InstrumentationRegistry.getArguments()
        assumeTrue("Requires explicit local Amazon sandbox setup",args.getString("carmaintroAmazonSandbox")=="true")
        val info=instrumentation.uiAutomation.serviceInfo
        info.flags=info.flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
        instrumentation.uiAutomation.serviceInfo=info
        val mode=instrumentation.uiAutomation.executeShellCommand("getprop debug.amazon.sandboxmode").use {descriptor->
            android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).bufferedReader().readText().trim()
        }
        assertEquals("Never run purchasing outside App Tester", "debug",mode)
        assertTrue(BuildConfig.DEBUG)
        val action=args.getString("amazonAction")?:"catalog"
        if(action=="tester" || action=="revoke-tester") {
            val text=args.getString("testerText")
            if(action=="revoke-tester") {
                cancelCarmaintroTransaction()
            } else if(text==null) {
                val context=instrumentation.targetContext
                context.startActivity(context.packageManager.getLaunchIntentForPackage("com.amazon.sdktestclient")!!)
            } else {
                val allowed=setOf("Appstore SDK APIs","Appstore SDK API's","User Account Settings","Amazon User ID","Amazon User 1","Amazon User 2","Amazon User 3","User Marketplace","GB","US","Manage Transactions","carmaintro_premium_lifetime","Cancel","OK","IAP API Response Settings","Purchase API","DEFAULT","SUCCESSFUL","FAILED","ALREADY_PURCHASED","GetUserData API","GetPurchaseUpdates API")
                require(text in allowed)
                capture("tester-before")
                waitFor {clickTesterText(text)}
            }
            android.os.SystemClock.sleep(1000)
            capture("tester")
            return
        }
        clickTesterText("Close") // Finish any previous App Tester thank-you screen.
        ActivityScenario.launch(MainActivity::class.java).use {
            val purchases=AmazonPurchases.get(instrumentation.targetContext)
            waitFor {purchases.state.value.configured && !purchases.state.value.busy && purchases.state.value.price!=null}
            assertNotNull(purchases.state.value.price)
            if(action=="purchase" || action=="cancel") {
                assertFalse("Use a fresh sandbox account for this case",purchases.state.value.premium)
                instrumentation.runOnMainSync {purchases.purchase()}
                waitFor {clickTesterText(if(action=="cancel") "Cancel" else "Get Item")}
                if(action=="purchase")waitFor {clickTesterText("Close")}
                waitFor(45000) {!purchases.state.value.busy}
                assertEquals(action=="purchase",purchases.state.value.premium)
            }
            if(action=="purchase" || action=="restore") {
                instrumentation.runOnMainSync {purchases.restore()}
                waitFor(45000) {!purchases.state.value.busy}
                assertTrue("Restore must verify the real sandbox receipt",purchases.state.value.premium)
            }
            if(action=="revoked")assertFalse("Canceled sandbox entitlement must not unlock Premium",purchases.state.value.premium)
            capture(action)
            File(instrumentation.targetContext.getExternalFilesDir(null),"amazon-$action-result.txt").writeText(
                "action=$action\nconfigured=${purchases.state.value.configured}\nprice=${purchases.state.value.price}\npremium=${purchases.state.value.premium}\nmessage=${purchases.state.value.message}\n"
            )
        }
    }
}
