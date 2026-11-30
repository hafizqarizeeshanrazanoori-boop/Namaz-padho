package com.namazpadho.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object Links {
    // Yahan apna email likhna hai (abhi khaali hai)
    const val EMAIL = ""
    const val APP_ID = "com.namazpadho.app"

    fun mail(ctx: Context, subject: String) {
        val i = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            if (EMAIL.isNotBlank()) putExtra(Intent.EXTRA_EMAIL, arrayOf(EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
        }
        try {
            ctx.startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(ctx, "No mail app found", Toast.LENGTH_SHORT).show()
        }
    }

    fun share(ctx: Context) {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Namaz Padho: A Moment of Peace, A Life of Prayer\n" +
                    "https://play.google.com/store/apps/details?id=" + APP_ID
            )
        }
        ctx.startActivity(Intent.createChooser(i, "Namaz Padho"))
    }

    fun review(ctx: Context) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + APP_ID)))
        } catch (e: Exception) {
            try {
                ctx.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + APP_ID)
                    )
                )
            } catch (e2: Exception) {
                Toast.makeText(ctx, "Not available yet", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
