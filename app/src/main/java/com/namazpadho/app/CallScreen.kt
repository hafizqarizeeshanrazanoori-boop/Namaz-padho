package com.namazpadho.app

import android.app.NotificationManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

object CallFlag {
    var auto by mutableStateOf(false)
}

class CallActivity : ComponentActivity() {
    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private var speaker: Speaker? = null
    private var alarmId = -1
    private var answered = false
    private var ringSilenced = false
    private var screenOffReceiver: android.content.BroadcastReceiver? = null
    private val handler = Handler(Looper.getMainLooper())

    // 30 second tak koi jawab na mile to ringtone band
    private val timeoutTask = Runnable {
        if (!answered) {
            stopRinging()
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(7000 + alarmId)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val oldHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                getSharedPreferences("crash", MODE_PRIVATE).edit()
                    .putString("last", e.stackTraceToString()).commit()
            } catch (x: Exception) {
            }
            oldHandler?.uncaughtException(t, e)
        }
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        alarmId = intent.getIntExtra("id", -1)
        val name = intent.getStringExtra("name") ?: ""
        val task = intent.getStringExtra("task") ?: ""
        val vib = intent.getBooleanExtra("vibrate", true)
        CallFlag.auto = intent.getBooleanExtra("autoAnswer", false)

        speaker = Speaker(this)
        if (intent.getBooleanExtra("autoAnswer", false)) answer(name, task)

        // Power button dabane se screen band hoti hai: tab sirf ringtone band, call chalu
        try {
            val off = object : android.content.BroadcastReceiver() {
                override fun onReceive(c: android.content.Context, i: android.content.Intent) {
                    silenceRing()
                }
            }
            screenOffReceiver = off
            registerReceiver(off, android.content.IntentFilter(android.content.Intent.ACTION_SCREEN_OFF))
        } catch (e: Exception) {
        }

        handler.postDelayed(timeoutTask, 30_000)

        setContent {
            CallRoot(
                onAnswer = { answer(name, task) },
                onDecline = {
                    stopRinging()
                    AlarmPlanner.endCall(this, alarmId)
                    finish()
                },
                onEnd = {
                    release()
                    CallAudio.end(this)
                    finish()
                }
            )
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("autoAnswer", false)) {
            CallFlag.auto = true
            answer(
                intent.getStringExtra("name") ?: "",
                intent.getStringExtra("task") ?: ""
            )
        } else if (!answered) {
            // Nayi snooze call aayi: ringtone phir se bajegi, to dobara chup karana ho sake
            ringSilenced = false
            handler.removeCallbacks(timeoutTask)
            handler.postDelayed(timeoutTask, 30_000)
        }
    }

    // Volume button dabane par: sirf ringtone aur vibration band, call screen chalu
    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (!answered &&
            (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP ||
                keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN ||
                keyCode == android.view.KeyEvent.KEYCODE_VOLUME_MUTE)
        ) {
            silenceRing()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    // Sirf ringtone/vibration band. Call screen aur notification bane rehte hain.
    // Agli snooze call apne waqt par aayegi.
    private fun silenceRing() {
        if (answered || ringSilenced) return
        ringSilenced = true
        CallRingService.silence()
        handler.removeCallbacks(timeoutTask)
        handler.postDelayed(timeoutTask, 180_000)
    }

    private fun answer(name: String, task: String) {
        if (answered) return
        answered = true
        stopRinging()
        // Answer par agli snooze calls band nahi hoti
        AlarmPlanner.answerCall(this, alarmId)
        CallAudio.begin(this)
        val keep = object : Runnable {
            override fun run() {
                if (isFinishing || isDestroyed) return
                CallAudio.choose(this@CallActivity, CallAudio.current)
                handler.postDelayed(this, 1000)
            }
        }
        handler.postDelayed(keep, 400)
        val who = name.ifBlank { "भाई" }
        val text1 = AlarmSpeak.message(who, task)
        val text2 = AlarmSpeak.short(who, task)
        handler.postDelayed({
            speaker?.sayTwiceInCall(text1, text2, 1) {
                runOnUiThread {
                    release()
                    CallAudio.end(this)
                    finish()
                }
            }
        }, 1500)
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

    private fun release() {
        stopRinging()
        speaker?.stop()
        speaker = null
    }

    override fun onDestroy() {
        try {
            screenOffReceiver?.let { unregisterReceiver(it) }
        } catch (e: Exception) {
        }
        screenOffReceiver = null
        release()
        handler.removeCallbacksAndMessages(null)
        if (answered) CallAudio.end(this)
        super.onDestroy()
    }
}

@Composable
private fun CallBtn(label: String, glyph: String, on: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(66.dp)
                .clip(CircleShape)
                .background(if (on) Color(0xFF2E9E3F) else Color(0x4D0B3D14))
                .border(2.dp, Color(0xFF2E9E3F), CircleShape)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(glyph, color = Color.White, fontSize = 26.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
private fun CallRoot(onAnswer: () -> Unit, onDecline: () -> Unit, onEnd: () -> Unit) {
    val ctx = LocalContext.current
    var inCall by remember {
        mutableStateOf(
            (ctx as? android.app.Activity)?.intent?.getBooleanExtra("autoAnswer", false) ?: false
        )
    }
    androidx.compose.runtime.LaunchedEffect(CallFlag.auto) { if (CallFlag.auto) inCall = true }
    var keypadOpen by remember { mutableStateOf(false) }
    var typed by remember { mutableStateOf("") }
    var stopOn by remember { mutableStateOf(false) }
    var muteOn by remember { mutableStateOf(false) }
    var route by remember { mutableStateOf("Speaker") }
    var routeOpen by remember { mutableStateOf(false) }
    val tone = remember {
        try { ToneGenerator(AudioManager.STREAM_DTMF, 80) } catch (e: Exception) { null }
    }
    val rows = listOf(
        listOf("1", "2", "3"), listOf("4", "5", "6"),
        listOf("7", "8", "9"), listOf("*", "0", "#")
    )
    val toneOf = mapOf(
        "1" to ToneGenerator.TONE_DTMF_1, "2" to ToneGenerator.TONE_DTMF_2,
        "3" to ToneGenerator.TONE_DTMF_3, "4" to ToneGenerator.TONE_DTMF_4,
        "5" to ToneGenerator.TONE_DTMF_5, "6" to ToneGenerator.TONE_DTMF_6,
        "7" to ToneGenerator.TONE_DTMF_7, "8" to ToneGenerator.TONE_DTMF_8,
        "9" to ToneGenerator.TONE_DTMF_9, "*" to ToneGenerator.TONE_DTMF_S,
        "0" to ToneGenerator.TONE_DTMF_0, "#" to ToneGenerator.TONE_DTMF_P
    )

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                listOf(Color(0xFF031A0B), Color(0xFF0A3F12), Color(0xFF06240D))
            )
        )
    ) {
        Image(
            painter = painterResource(R.drawable.call_bg),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 90.dp)
        )
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                "Namaz Padho",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                "Incoming Call",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(1f))

            if (!inCall) {
                // Incoming screen
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(72.dp).clip(CircleShape).background(Color(0xFFE53935))
                                .clickable { onDecline() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📞", fontSize = 30.sp, modifier = Modifier.rotate(135f))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Decline", color = Color.White, fontSize = 16.sp)
                    }
                    Box(
                        Modifier.weight(1f).padding(horizontal = 8.dp).height(64.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color(0x4D0B3D14))
                            .pointerInput(Unit) {
                                var total = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { total = 0f },
                                    onDragEnd = {
                                        if (total > 80f) {
                                            inCall = true
                                            onAnswer()
                                        }
                                    },
                                    onDragCancel = { total = 0f },
                                    onHorizontalDrag = { _, d -> total += d }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(">>>", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Swipe to Answer", color = Color.White, fontSize = 15.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(72.dp).clip(CircleShape).background(Color(0xFF2ECC40))
                                .clickable {
                                    inCall = true
                                    onAnswer()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📞", fontSize = 30.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Answer", color = Color.White, fontSize = 16.sp)
                    }
                }
            } else {
                // In-call screen
                if (keypadOpen) {
                    Text(
                        typed,
                        color = Color.White,
                        fontSize = 28.sp,
                        modifier = Modifier.height(40.dp)
                    )
                    rows.forEach { r ->
                        Row(Modifier.padding(vertical = 4.dp)) {
                            r.forEach { k ->
                                Box(
                                    Modifier.padding(horizontal = 10.dp).size(58.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x4D0B3D14))
                                        .border(1.dp, Color(0xFF2E9E3F), CircleShape)
                                        .clickable {
                                            typed += k
                                            try { tone?.startTone(toneOf[k] ?: ToneGenerator.TONE_DTMF_0, 120) } catch (e: Exception) { }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(k, color = Color.White, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                    Text(
                        "Hide",
                        color = Color.White,
                        fontSize = 17.sp,
                        modifier = Modifier.clickable { keypadOpen = false }.padding(12.dp)
                    )
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly) {
                        CallBtn("Keypad", "⌨", false) { keypadOpen = true }
                        CallBtn("Stop", "■", stopOn) { stopOn = !stopOn }
                        CallBtn("Mute", if (muteOn) "🔇" else "🎤", muteOn) { muteOn = !muteOn }
                        CallBtn("Speaker", "🔊", route != "Phone") {
                            val opts = CallAudio.options(ctx)
                            if (opts.size > 2) {
                                routeOpen = true
                            } else {
                                val n = if (route == "Speaker") "Phone" else "Speaker"
                                CallAudio.choose(ctx, n)
                                route = n
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth(0.75f).height(60.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Color(0xFFE53935))
                        .clickable { onEnd() },
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📞", fontSize = 24.sp, modifier = Modifier.rotate(135f))
                    Spacer(Modifier.width(10.dp))
                    Text("End Call", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(28.dp).navigationBarsPadding())
            }
        }

        if (routeOpen) {
            Dialog(onDismissRequest = { routeOpen = false }) {
                Column(
                    Modifier.clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0B3D14))
                        .padding(20.dp)
                ) {
                    Text(
                        "Awaaz kahan sunni hai?",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    CallAudio.options(ctx).forEach { o ->
                        Text(
                            (if (o == route) "✓ " else "") + o,
                            color = Color.White,
                            fontSize = 18.sp,
                            modifier = Modifier.fillMaxWidth().clickable {
                                CallAudio.choose(ctx, o)
                                route = o
                                routeOpen = false
                            }.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
