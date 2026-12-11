package com.emreuyar.pattern.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri

private const val TAG = "PlayStoreUtils"
private const val SubscriptionsUrl = "https://play.google.com/store/account/subscriptions"

object PlayStoreUtils {
    /** Opens the user's subscriptions in Google Play, where they can change or cancel them. */
    fun openSubscriptions(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, SubscriptionsUrl.toUri()))
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "No app can open the subscriptions", e)
        }
    }
}
