package com.namazpadho.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat

// Alarm ke waqt ringtone, vibrate aur Incoming Call notification chalata hai
class CallRingService : Service() {
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        @Volatile
        private var instance: CallRingService? = null

        fun start(ctx: Context, a: AlarmItem) {
            val i = Intent(ctx, CallRingService::class.java)
                .putExtra("id", a.id)
                .putExtra("task", a.task)
                .putExtra("name", a.name)
                .putExtra("vibrate", a.vibrate)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, CallRingService::class.java))
        }

        // Power ya volume button par: sirf ringtone aur vibration band.
        // Call (notification aur call screen) chalu rehti hai.
        fun silence() {
            instance?.silenceNow()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        val id = intent.getIntExtra("id", -1)
        val task = intent.getStringExtra("task") ?: ""
        val name = intent.getStringExtra("name") ?: ""
        val vib = intent.getBooleanExtra("vibrate", true)

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(
                AlarmPlanner.CHANNEL, "Calling Alarm", NotificationManager.IMPORTANCE_HIGH
            )
            ch.setSound(null, null)
            nm.createNotificationChannel(ch)
        }
        val open = Intent(this, CallActivity::class.java)
            .putExtra("id", id)
            .putExtra("task", task)
            .putExtra("name", name)
            .putExtra("vibrate", vib)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val full = PendingIntent.getActivity(
            this, id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val person = androidx.core.app.Person.Builder()
            .setName("Namaz Padho")
            .setIcon(androidx.core.graphics.drawable.IconCompat.createWithResource(this, R.drawable.namaz_logo))
            .setImportant(true)
            .build()
        val answerIntent = Intent(this, CallActivity::class.java)
            .putExtra("id", id)
            .putExtra("task", task)
            .putExtra("name", name)
            .putExtra("vibrate", vib)
            .putExtra("autoAnswer", true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val answerPi = PendingIntent.getActivity(
            this, id + 5000, answerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val declinePi = PendingIntent.getBroadcast(
            this, id + 6000,
            Intent(this, AlarmReceiver::class.java)
                .setAction("com.namazpadho.app.DECLINE")
                .putExtra("id", id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(this, AlarmPlanner.CHANNEL)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle("Namaz Padho")
            .setContentText("Incoming Call")
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .setContentIntent(full)
            .setFullScreenIntent(full, true)
            .setStyle(NotificationCompat.CallStyle.forIncomingCall(person, declinePi, answerPi))
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7000 + id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(7000 + id, n)
        }

        stopRinging()
        startRinging(vib)
        // "Display over other apps" allow ho to call screen khud khule
        try {
            startActivity(open)
        } catch (e: Exception) {
        }

        // 30 second tak koi jawab na mile to band
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ stopSelf() }, 30_000)
        return START_NOT_STICKY
    }

    // Sirf awaaz aur vibration band. Notification aur service chalu rehte hain,
    // taaki call screen bani rahe. Safai ke liye 3 minute baad service band ho jati hai
    // (tab tak agli snooze call bhi aa chuki hoti hai).
    private fun silenceNow() {
        stopRinging()
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ stopSelf() }, 180_000)
    }

    private fun startRinging(vib: Boolean) {
        try {
            val uri = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val r = RingtoneManager.getRingtone(this, uri)
            r.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (Build.VERSION.SDK_INT >= 28) r.isLooping = true
            r.play()
            ringtone = r
        } catch (e: Exception) {
        }
        if (vib) {
            try {
                val v: Vibrator = if (Build.VERSION.SDK_INT >= 31) {
                    (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    getSystemService(VIBRATOR_SERVICE) as Vibrator
                }
                if (Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 800, 800), 0))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(longArrayOf(0, 800, 800), 0)
                }
                vibrator = v
            } catch (e: Exception) {
            }
        }
    }

    private fun stopRinging() {
        try { ringtone?.stop() } catch (e: Exception) { }
        try { vibrator?.cancel() } catch (e: Exception) { }
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        stopRinging()
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
