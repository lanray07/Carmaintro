package com.carmaintro.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource as s
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable internal fun PremiumPanel(showTitle:Boolean=true) {
    val context=LocalContext.current
    val purchases=remember(context) {AmazonPurchases.get(context)}
    val state by purchases.state.collectAsState()
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        if(showTitle) Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Icon(AppIcons.Premium,null,modifier=Modifier.size(28.dp),tint=if(MaterialTheme.colorScheme.background.luminance()<0.5f) Color(0xFFE7CD90) else Color(0xFF99712B))
            Text(s(R.string.premium),style=MaterialTheme.typography.titleLarge)
        }
        Text(s(R.string.purchase_one_time))
        Text(s(state.message))
        if(state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.price?.let {price -> Button(onClick=purchases::purchase,enabled=state.configured && !state.busy && !state.premium) {Text(s(R.string.upgrade_price,price))}}
        OutlinedButton(onClick=purchases::restore,enabled=state.configured && !state.busy) {Text(s(R.string.restore_purchases))}
        Text(s(R.string.purchase_privacy),style=MaterialTheme.typography.bodySmall)
    }
}

@Composable internal fun PremiumRequiredDialog(onDismiss:()->Unit) {
    AlertDialog(onDismissRequest=onDismiss,title={Text(s(R.string.premium))},text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(s(R.string.premium_access_note))
            PremiumPanel(showTitle=false)
        }
    },confirmButton={TextButton(onClick=onDismiss) {Text(s(R.string.close))}})
}
