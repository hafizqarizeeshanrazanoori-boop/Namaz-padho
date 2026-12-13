package com.namazpadho.app

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class AskPush : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        getSharedPreferences("namaz", Context.MODE_PRIVATE)
            .edit().putString("fcm_token", token).apply()
    }

    @SuppressLint("MissingPermission")
    override fun onMessageReceived(m: RemoteMessage) {
        if (m.data["type"] != "ask_answer") return
        val qid = m.data["qid"] ?: return
        val c = applicationContext
        val p = c.getSharedPreferences("namaz", Context.MODE_PRIVATE)

        val done = (p.getStringSet("ask_notified", emptySet()) ?: emptySet()).toMutableSet()
        val fresh = done.add(qid)
        p.edit().putStringSet("ask_notified", done).apply()
        if (!fresh || AskNotify.visible) return

        val lang = p.getInt("lang", 0)
        val name = ((p.getString("first", "") ?: "") + " " + (p.getString("last", "") ?: "")).trim()
        val body = when (lang) {
            1 -> (if (name.isEmpty()) "" else "$name, ") + "आपका जवाब आ गया है।"
            2 -> (if (name.isEmpty()) "" else "$name، ") + "آپ کا جواب آ گیا ہے۔"
            3 -> (if (name.isEmpty()) "" else "$name، ") + "وصل جوابك."
            else -> (if (name.isEmpty()) "" else "$name, ") + "your answer has arrived."
        }
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("ask_answers", "Ask", NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val launch = c.packageManager.getLaunchIntentForPackage(c.packageName)
        val pi = launch?.let {
            PendingIntent.getActivity(
                c, 0, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val n = NotificationCompat.Builder(c, "ask_answers")
            .setSmallIcon(c.applicationInfo.icon)
            .setContentTitle("Namaz Padho")
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .build()
        try {
            NotificationManagerCompat.from(c).notify(qid.hashCode(), n)
        } catch (e: Exception) {
        }
    }
}
