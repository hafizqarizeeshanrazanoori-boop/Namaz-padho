package com.namazpadho.app

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class AzanService : Service() {
    private var mp: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotifSched.ensureChannel(this)
        val title = intent?.getStringExtra("title") ?: "Azan"
        val body = intent?.getStringExtra("body") ?: ""
        val index = intent?.getIntExtra("index", -1) ?: -1
        val n: Notification = NotificationCompat.Builder(this, NotifSched.CH_AZAN)
            .setSmallIcon(R.drawable.namaz_logo)
            .setContentTitle(title)
            .setContentText(body.lines().first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7001, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(7001, n)
        }
        val now = System.currentTimeMillis()
        val playing = try { mp?.isPlaying == true } catch (x: Exception) { false }
        if (playing || now - lastStart < 120000L) {
            if (mp == null) stopSelf()
            return START_NOT_STICKY
        }
        lastStart = now
        play(index)
        return START_NOT_STICKY
    }

    // index: 0 Fajr, 1 Zohr, 2 Asr, 3 Maghrib, 4 Isha
    private fun play(index: Int) {
        mp?.release()
        val p = MediaPlayer()
        p.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        val sound = when (index) {
            0 -> R.raw.azan_fajr
            3 -> R.raw.azan_maghrib
            else -> R.raw.azan
        }
        val afd = resources.openRawResourceFd(sound)
        p.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        p.setOnCompletionListener { stopSelf() }
        p.prepare()
        p.start()
        mp = p
    }

    override fun onDestroy() {
        mp?.release()
        mp = null
        super.onDestroy()
    }

    companion object {
        private var lastStart = 0L

        fun start(c: Context, title: String, body: String, index: Int = -1) {
            val i = Intent(c, AzanService::class.java)
                .putExtra("title", title)
                .putExtra("body", body)
                .putExtra("index", index)
            ContextCompat.startForegroundService(c, i)
        }
    }
}
