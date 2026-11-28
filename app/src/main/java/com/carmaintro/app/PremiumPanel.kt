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

@Composable internal fun PremiumPanel() {
    val context=LocalContext.current
    val purchases=remember(context) {AmazonPurchases.get(context)}
    val state by purchases.state.collectAsState()
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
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
