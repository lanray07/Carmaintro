package com.carmaintro.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource as s
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable internal fun PremiumPanel() {
    val context=LocalContext.current
    val purchases=remember(context) {AmazonPurchases.get(context)}
    val state by purchases.state.collectAsState()
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(s(R.string.premium),style=MaterialTheme.typography.titleLarge)
        Text(s(R.string.purchase_one_time))
        Text(s(state.message))
        if(state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        state.price?.let {price -> Button(onClick=purchases::purchase,enabled=state.configured && !state.busy && !state.premium) {Text(s(R.string.upgrade_price,price))}}
        OutlinedButton(onClick=purchases::restore,enabled=state.configured && !state.busy) {Text(s(R.string.restore_purchases))}
        Text(s(R.string.purchase_privacy),style=MaterialTheme.typography.bodySmall)
    }
}
