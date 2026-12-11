package com.emreuyar.pattern.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.core.net.toUri
import com.emreuyar.pattern.R

object SupportUtils {
    fun sendSupportEmail(context: Context) {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf("uyar.em.eu@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.support_email_subject))
            putExtra(
                Intent.EXTRA_TEXT,
                "\n\n--- Device Info ---\nModel: ${Build.MODEL}\nVersion: ${Build.VERSION.RELEASE}"
            )
        }
        try {
            context.startActivity(Intent.createChooser(emailIntent, context.getString(R.string.support_chooser_title)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.support_no_email_app, Toast.LENGTH_SHORT).show()
        }
    }
}