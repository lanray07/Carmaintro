package com.carmaintro.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.room.Room
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.UUID

class BackupUiLifecycleTest {
    @get:Rule val ui=createAndroidComposeRule<MainActivity>()

    @Test fun failedRestoreFinishesAndReportsErrorAfterPanelLeavesComposition()=runBlocking<Unit> {
        assumeTrue(ui.activity.packageName.endsWith(".qa"))
        val source=Room.inMemoryDatabaseBuilder(ui.activity,GarageDatabase::class.java).build()
        val file=File(ui.activity.cacheDir,"backup-ui-${UUID.randomUUID()}.crmbackup")
        val live=GarageDatabase.get(ui.activity).dao()
        val marker=Vehicle(name="Backup UI retention fixture ${UUID.randomUUID()}")
        val operation=BackupOperationState()
        val showPanel=mutableStateOf(true)
        try {
            source.dao().save(Vehicle(name="Fictional backup source"))
            PortableBackup(ui.activity,source).export(Uri.fromFile(file),"valid-test-passphrase-123".toCharArray())
            live.save(marker)
            val before=live.vehicles().first().map {it.id}.toSet()
            val owner=object:ActivityResultRegistryOwner {
                override val activityResultRegistry=object:ActivityResultRegistry() {
                    override fun <I,O> onLaunch(requestCode:Int,contract:ActivityResultContract<I,O>,input:I,options:ActivityOptionsCompat?) {
                        dispatchResult(requestCode,Activity.RESULT_OK,Intent().setData(Uri.fromFile(file)))
                    }
                }
            }
            ui.runOnUiThread {ui.activity.setContent {
                val scope=rememberCoroutineScope()
                CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                    MaterialTheme {if(showPanel.value) BackupPanel(operation,scope)}
                }
            }}
            val restore=ui.activity.getString(R.string.restore_backup)
            ui.onNodeWithText(restore).performClick()
            ui.onNode(hasSetTextAction()).performTextInput("incorrect-test-passphrase")
            ui.onAllNodesWithText(restore).filter(hasClickAction()).onLast().performClick()
            ui.runOnIdle {assertTrue("Operation never started",operation.busy);showPanel.value=false}
            ui.waitUntil(30000) {!operation.busy && operation.message!=null}
            assertEquals(ui.activity.getString(R.string.backup_error),operation.message)
            assertEquals(before,live.vehicles().first().map {it.id}.toSet())
            ui.runOnIdle {showPanel.value=true}
            ui.onNodeWithText(ui.activity.getString(R.string.backup_error)).assertExists()
        } finally {
            live.delete(marker)
            source.close()
            file.delete()
        }
    }
}
