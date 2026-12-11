package com.emreuyar.pattern.utils

import android.content.Context
import android.content.Intent
import com.emreuyar.pattern.R

object ShareUtils {
    fun shareApp(context: Context) {
        val appPackageName = context.packageName
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(
                Intent.EXTRA_TEXT,
                context.getString(
                    R.string.share_message,
                    "https://play.google.com/store/apps/details?id=$appPackageName"
                )
            )
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title))
        context.startActivity(shareIntent)
    }
}