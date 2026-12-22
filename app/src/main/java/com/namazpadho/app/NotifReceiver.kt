package com.namazpadho.app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object NotifSched {
    const val CH = "namaz_times"
    const val CH_AZAN = "namaz_azan2"
    const val ACT_ALARM = "com.namazpadho.app.ALARM"
    const val ACT_ANS = "com.namazpadho.app.ANS"
    private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    fun ensureChannel(c: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CH, "Namaz", NotificationManager.IMPORTANCE_HIGH)
            )
            val ac = NotificationChannel(CH_AZAN, "Azan", NotificationManager.IMPORTANCE_LOW)
            ac.setSound(null, null)
            nm.createNotificationChannel(ac)
        }
    }

    // Agla notification ka alarm lagata hai
    fun schedule(c: Context, after: Long = System.currentTimeMillis()) {
        NotifCfg.load(c)
        val e = NotifPlan.next(after) ?: return
        NotifTest.log(c, "dbgS", java.util.Date(e.time).toString() + " type " + e.type)
        val i = Intent(c, NotifReceiver::class.java)
            .setAction(ACT_ALARM)
            .putExtra("time", e.time)
            .putExtra("type", e.type)
            .putExtra("index", e.index)
            .putExtra("dk", e.dateKey)
            .putExtra("title", e.title)
            .putExtra("body", e.body)
        val pi = PendingIntent.getBroadcast(c, 1, i, FLAGS)
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        try {
            if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.time, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.time, pi)
        } catch (x: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, e.time, pi)
        }
    }

    private fun ans(c: Context, id: Int, index: Int, dk: String, a: Int): PendingIntent {
        val i = Intent(c, NotifReceiver::class.java)
            .setAction(ACT_ANS)
            .putExtra("id", id)
            .putExtra("index", index)
            .putExtra("dk", dk)
            .putExtra("ans", a)
        return PendingIntent.getBroadcast(c, id * 2 + a, i, FLAGS)
    }

    // type: 0 waqt ka message, 1 aur 2 Han/Na sawal, 3 azan
    fun show(c: Context, id: Int, type: Int, index: Int, dk: String, title: String, body: String) {
        ensureChannel(c)
        if (type == 3) {
            AzanService.start(c, title, body)
            return
        }
        val b = NotificationCompat.Builder(c, CH)
            .setSmallIcon(R.drawable.namaz_logo)
            .setLargeIcon(android.graphics.BitmapFactory.decodeResource(c.resources, R.drawable.namaz_logo))
            .setContentTitle(title)
            .setContentText(body.lines().first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
        val open = c.packageManager.getLaunchIntentForPackage(c.packageName)
        if (open != null) {
            b.setContentIntent(PendingIntent.getActivity(c, 0, open, FLAGS))
        }
        if (type == 1 || type == 2) {
            b.addAction(0, NotifPlan.YES[NotifCfg.lang], ans(c, id, index, dk, 1))
            b.addAction(0, NotifPlan.NO[NotifCfg.lang], ans(c, id, index, dk, 2))
        }
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(id, b.build())
    }
}

class NotifReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        when (intent.action) {
            NotifSched.ACT_ALARM -> {
                NotifCfg.load(c)
                val time = intent.getLongExtra("time", 0L)
                val type = intent.getIntExtra("type", 0)
                val index = intent.getIntExtra("index", 0)
                val dk = intent.getStringExtra("dk") ?: ""
                val title = intent.getStringExtra("title") ?: ""
                val body = intent.getStringExtra("body") ?: ""
                val id = (time / 60000L).toInt() * 4 + type
                var skip = false
                if (type == 1 || type == 2) {
                    OmrData.load(c)
                    if (OmrData.get(dk, index) != 0) skip = true
                }
                if (!skip) {
    try {
        NotifSched.show(c, id, type, index, dk, title, body)
        NotifTest.log(c, "dbgR", "OK type " + type + " at " + java.util.Date())
    } catch (x: Throwable) {
        NotifTest.log(c, "dbgR", "ERR type " + type + ": " + x)
    }
                }
                NotifPlan.events()
    .filter { it.time == time && it.type != type && (it.type == 0 || it.type == 3) }
    .forEach {
        NotifSched.show(c, (it.time / 60000L).toInt() * 4 + it.type, it.type, it.index, it.dateKey, it.title, it.body)
    }
                NotifSched.schedule(c, maxOf(time, System.currentTimeMillis()))
            }
            NotifSched.ACT_ANS -> {
                val id = intent.getIntExtra("id", 0)
                val index = intent.getIntExtra("index", 0)
                val dk = intent.getStringExtra("dk") ?: ""
                val a = intent.getIntExtra("ans", 0)
                OmrData.load(c)
                OmrData.set(c, dk, index, a)
                val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(id)
            }
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                NotifSched.schedule(c)
            }
        }
    }
}
