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
import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val act = intent.action
        // Jaanch ke liye: receiver ko kab alarm mila
        ctx.getSharedPreferences("dbg", 0).edit()
            .putString(
                "recv",
                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()) +
                    " id=" + intent.getIntExtra("id", -9) + " r=" + intent.getIntExtra("round", -9)
            )
            .apply()
        if (act == "com.namazpadho.app.DECLINE") {
            // Reject: ye call band aur aage koi call nahi aayegi
            AlarmPlanner.endCall(ctx, intent.getIntExtra("id", -1))
            return
        }
        if (act == Intent.ACTION_BOOT_COMPLETED || act == Intent.ACTION_MY_PACKAGE_REPLACED) {
            AlarmPlanner.rescheduleAll(ctx)
            return
        }
        val id = intent.getIntExtra("id", -1)
        val round = intent.getIntExtra("round", 0)
        // Ye snooze call ab aa gayi: "agli call ka waqt" ka nishan hata do
        // (agli snooze lagi to neeche naya nishan lag jayega)
        if (round > 0) AlarmPlanner.clearSnoozeMark(ctx, id)
        if (id == -2) {
            AlarmPlanner.showCall(
                ctx,
                AlarmItem(-2, 0, 0, "Namaz", emptyList(), true, true, 3, 3, "Mr Saifi")
            )
            return
        }
        val a = AlarmStore.load(ctx).firstOrNull { it.id == id } ?: return
        if (round == 0 && !a.enabled) return

        // Agli snooze call lagao
        if (round < a.snoozeTimes) AlarmPlanner.scheduleSnooze(ctx, a, round + 1)
        if (round == 0) {
            if (a.days.isNotEmpty()) {
                AlarmPlanner.scheduleAlarm(ctx, a) // agla din
            } else {
               AlarmStore.toggle(ctx, a.id, false, false) // ek baar wala alarm band
            }
        }
        AlarmPlanner.showCall(ctx, a)
    }
}

object AlarmPlanner {
    const val CHANNEL = "calling_alarm"

    private fun pi(ctx: Context, id: Int, round: Int): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java)
            .putExtra("id", id)
            .putExtra("round", round)
        return PendingIntent.getBroadcast(
            ctx, id * 100 + round, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun setAt(ctx: Context, at: Long, p: PendingIntent) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            val show = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), p)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        }
    }

    // Agla waqt jab alarm bajna hai
    fun nextTime(a: AlarmItem): Long {
        val now = System.currentTimeMillis()
      for (add in 0..14) {
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, add)
            c.set(Calendar.HOUR_OF_DAY, a.hour)
            c.set(Calendar.MINUTE, a.minute)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            val dow = c.get(Calendar.DAY_OF_WEEK)
        if (c.timeInMillis > now && c.timeInMillis != a.skipAt && (a.days.isEmpty() || a.days.contains(dow))) {
                return c.timeInMillis
            }
        }
        return now + 24 * 60 * 60 * 1000L
    }
        // Aaj (add = 0) ya kal (add = 1) ka alarm waqt, agar us din bajna hai warna null
    fun dayTime(a: AlarmItem, add: Int): Long? {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, add)
        c.set(Calendar.HOUR_OF_DAY, a.hour)
        c.set(Calendar.MINUTE, a.minute)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        val dow = c.get(Calendar.DAY_OF_WEEK)
        if (c.timeInMillis > System.currentTimeMillis() &&
            (a.days.isEmpty() || a.days.contains(dow))
        ) return c.timeInMillis
        return null
    }
    fun scheduleAlarm(ctx: Context, a: AlarmItem) {
        setAt(ctx, nextTime(a), pi(ctx, a.id, 0))
    }

    fun scheduleSnooze(ctx: Context, a: AlarmItem, round: Int) {
        val at = System.currentTimeMillis() + a.snoozeMin * 60_000L
        setAt(ctx, at, pi(ctx, a.id, round))
        // "Next alarm in ..." dikhane ke liye agli call ka waqt yaad rakho
        ctx.getSharedPreferences("snooze_times", Context.MODE_PRIVATE)
            .edit().putLong("t" + a.id, at).apply()
    }

    // Agli snooze call ka waqt (agar lagi hai), warna 0
    fun pendingSnooze(ctx: Context, id: Int): Long {
        val t = ctx.getSharedPreferences("snooze_times", Context.MODE_PRIVATE)
            .getLong("t" + id, 0L)
        return if (t > System.currentTimeMillis()) t else 0L
    }

    fun clearSnoozeMark(ctx: Context, id: Int) {
        ctx.getSharedPreferences("snooze_times", Context.MODE_PRIVATE)
            .edit().remove("t" + id).apply()
    }

    fun cancelMain(ctx: Context, id: Int) {
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(ctx, id, 0))
    }

    fun cancelSnooze(ctx: Context, id: Int) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (r in 1..10) am.cancel(pi(ctx, id, r))
        clearSnoozeMark(ctx, id)
    }

    fun cancelAll(ctx: Context, id: Int) {
        cancelMain(ctx, id)
        cancelSnooze(ctx, id)
    }

    // REJECT (Decline) par: agli snooze calls band aur notification hatao.
    // Pehli baar reject karne par bhi dobara call nahi aati.
    fun endCall(ctx: Context, id: Int) {
        CallRingService.stop(ctx)
        cancelSnooze(ctx, id)
        (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .cancel(7000 + id)
    }

    // ANSWER par: sirf ye call ki ringtone/notification band.
    // Snooze calls band NAHI hoti, to set ki hui baar tak call dobara aati rahegi.
    fun answerCall(ctx: Context, id: Int) {
        CallRingService.stop(ctx)
        (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .cancel(7000 + id)
    }

    fun rescheduleAll(ctx: Context) {
        AlarmStore.load(ctx).forEach { a ->
            if (a.enabled) scheduleAlarm(ctx, a) else cancelMain(ctx, a.id)
        }
    }

    fun showCall(ctx: Context, a: AlarmItem) {
        CallRingService.start(ctx, a)
    }

    // Purani, sirf notification wali call (ab istemal nahi hoti)
    fun postCallNotification(ctx: Context, a: AlarmItem) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, "Calling Alarm", NotificationManager.IMPORTANCE_HIGH)
            ch.setSound(null, null)
            nm.createNotificationChannel(ch)
        }
        val i = Intent(ctx, CallActivity::class.java)
            .putExtra("id", a.id)
            .putExtra("task", a.task)
            .putExtra("name", a.name)
            .putExtra("vibrate", a.vibrate)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val full = PendingIntent.getActivity(
            ctx, a.id, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle(a.task)
            .setContentText("Incoming Call")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setContentIntent(full)
            .setFullScreenIntent(full, true)
            .build()
        nm.notify(7000 + a.id, n)
    }
}
