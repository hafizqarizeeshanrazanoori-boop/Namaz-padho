package com.namazpadho.app

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

object AskNotify {
    @Volatile
    var visible = false
    private var reg: ListenerRegistration? = null
    private var app: AppState? = null
    private const val CH = "ask_answers"

    fun start(ctx: Context, a: AppState) {
        app = a
        if (reg != null) return
        val c = ctx.applicationContext
        val auth = FirebaseAuth.getInstance()
        val u = auth.currentUser?.uid
        if (u != null) {
            listen(c, u)
        } else {
            auth.signInAnonymously().addOnSuccessListener { r ->
                r.user?.uid?.let { listen(c, it) }
            }
        }
    }

    private fun listen(c: Context, uid: String) {
        if (reg != null) return
        val prefs = c.getSharedPreferences("namaz", Context.MODE_PRIVATE)
        reg = FirebaseFirestore.getInstance().collection("questions")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snap, e ->
                if (e != null || snap == null) return@addSnapshotListener
                val done = (prefs.getStringSet("ask_notified", emptySet()) ?: emptySet()).toMutableSet()
                val firstRun = !prefs.getBoolean("ask_notif_init", false)
                var changed = false
                for (d in snap.documents) {
                    if (d.getString("status") != "approved" || d.id in done) continue
                    done.add(d.id)
                    changed = true
                    if (!firstRun && !visible) show(c, d.id)
                }
                if (changed || firstRun) {
                    prefs.edit()
                        .putStringSet("ask_notified", done)
                        .putBoolean("ask_notif_init", true)
                        .apply()
                }
            }
    }

    @SuppressLint("MissingPermission")
    private fun show(c: Context, id: String) {
        val a = app
        val lang = a?.lang ?: 0
        val name = ((a?.first ?: "") + " " + (a?.last ?: "")).trim()
        val body = when (lang) {
            1 -> (if (name.isEmpty()) "" else "$name, ") + "आपका जवाब आ गया है।"
            2 -> (if (name.isEmpty()) "" else "$name، ") + "آپ کا جواب آ گیا ہے۔"
            3 -> (if (name.isEmpty()) "" else "$name، ") + "وصل جوابك."
            else -> (if (name.isEmpty()) "" else "$name, ") + "your answer has arrived."
        }
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CH, "Ask", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val launch = c.packageManager.getLaunchIntentForPackage(c.packageName)
        val pi = launch?.let {
            PendingIntent.getActivity(
                c, 0, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val n = NotificationCompat.Builder(c, CH)
            .setSmallIcon(c.applicationInfo.icon)
            .setContentTitle("Namaz Padho")
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .build()
        try {
            NotificationManagerCompat.from(c).notify(id.hashCode(), n)
        } catch (e: Exception) {
        }
    }
}
