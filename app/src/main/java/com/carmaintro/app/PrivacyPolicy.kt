package com.carmaintro.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

// Publish and verify this notice before distributing the prepared LAT candidate.
internal const val PRIVACY_POLICY_URL="https://carmaintro-privacy.lanraybanks.workers.dev/privacy"
internal fun openPrivacyPolicy(context:Context):Boolean=try {
    context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(PRIVACY_POLICY_URL)))
    true
} catch(_:ActivityNotFoundException) {false} catch(_:SecurityException) {false}
