package com.carmaintro.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource as s
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BackupOperationState {
    var busy by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)
}

@Composable fun BackupPanel(operation:BackupOperationState,scope:CoroutineScope) {
    val context=LocalContext.current
    val purchases=remember(context) {AmazonPurchases.get(context)}
    var premiumRequired by remember {mutableStateOf(false)}
    fun canCreate():Boolean=PremiumPolicy.allows(PremiumAction.CREATE_BACKUP,purchases.state.value.premium).also {if(!it) premiumRequired=true}
    var mode by remember {mutableStateOf<String?>(null)}
    var password by remember {mutableStateOf("")}
    var uri by remember {mutableStateOf<android.net.Uri?>(null)}
    val busy=operation.busy
    fun execute(target:android.net.Uri,restore:Boolean) {
        if(!restore && !canCreate()) {password="";mode=null;return}
        operation.busy=true
        operation.message=null
        val pass=password.toCharArray();password="";mode=null
        scope.launch {
            try {withContext(Dispatchers.IO) {val backup=PortableBackup(context);if(restore) backup.restore(target,pass) else backup.export(target,pass)};operation.message=context.getString(R.string.backup_success)}
            catch(cancelled:kotlinx.coroutines.CancellationException){throw cancelled}
            catch(_:Exception){operation.message=context.getString(R.string.backup_error)}
            finally {pass.fill('\u0000');operation.busy=false;uri=null}
        }
    }
    val create=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) {result -> if(result!=null) execute(result,false) else {password="";mode=null}}
    val open=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {result -> if(result!=null){uri=result;mode="restore"}}
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(s(R.string.encrypted_backup),style=MaterialTheme.typography.titleLarge)
        Text(s(R.string.backup_note),style=MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {OutlinedButton(enabled=!busy,onClick={if(canCreate()) mode="export"}) {Text(s(R.string.create_backup))};OutlinedButton(enabled=!busy,onClick={open.launch(arrayOf("*/*"))}) {Text(s(R.string.restore_backup))}}
        if(busy) CircularProgressIndicator()
        operation.message?.let {Text(it)}
    }
    if(premiumRequired) PremiumRequiredDialog {premiumRequired=false}
    if(mode!=null) AlertDialog(onDismissRequest={password="";mode=null;uri=null},title={Text(s(if(mode=="restore") R.string.restore_backup else R.string.create_backup))},text={Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(s(R.string.backup_password_note));OutlinedTextField(password,onValueChange={password=it},label={Text(s(R.string.backup_password))},visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password,autoCorrectEnabled=false),singleLine=true,modifier=Modifier.fillMaxWidth())
        if(mode=="restore") Text(s(R.string.restore_replace_warning),color=MaterialTheme.colorScheme.error)
    }},confirmButton={Button(enabled=password.length in 12..256,onClick={if(mode=="restore") execute(requireNotNull(uri),true) else if(canCreate()) create.launch("Carmaintro-encrypted-backup.crmbackup")}) {Text(s(if(mode=="restore") R.string.restore_backup else R.string.create_backup))}},dismissButton={TextButton(onClick={password="";mode=null;uri=null}) {Text(s(R.string.cancel))}})
}
