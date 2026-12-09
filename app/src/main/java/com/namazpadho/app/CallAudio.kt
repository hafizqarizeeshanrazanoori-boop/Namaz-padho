package com.namazpadho.app

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build

object CallAudio {
      var current = "Speaker"
    private fun am(ctx: Context) = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private fun isBt(t: Int): Boolean {
        if (t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) return true
        return Build.VERSION.SDK_INT >= 31 && t == AudioDeviceInfo.TYPE_BLE_HEADSET
    }

    private fun btConnected(ctx: Context): Boolean {
        return try {
            am(ctx).getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { isBt(it.type) }
        } catch (e: Exception) {
            false
        }
    }

    // Phone, Speaker, aur Bluetooth (sirf jura ho tab)
    fun options(ctx: Context): List<String> {
        val l = mutableListOf("Phone", "Speaker")
        if (btConnected(ctx)) l.add("Bluetooth")
        return l
    }

    // Answer par: call jaisa audio mode, pehle phone ke kaan wale hisse se
    fun begin(ctx: Context) {
        am(ctx).mode = AudioManager.MODE_IN_COMMUNICATION
        choose(ctx, "Speaker")
    }

    @Suppress("DEPRECATION")
    fun choose(ctx: Context, name: String) {
        val a = am(ctx)
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                val dev = a.availableCommunicationDevices.firstOrNull { d ->
                    when (name) {
                        "Speaker" -> d.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                        "Bluetooth" -> isBt(d.type)
                        else -> d.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                    }
                }
                 val ok = dev != null && a.setCommunicationDevice(dev)
                if (!ok) a.isSpeakerphoneOn = (name == "Speaker")
            } else {
                when (name) {
                    "Bluetooth" -> {
                        a.isSpeakerphoneOn = false
                        a.startBluetoothSco()
                        a.isBluetoothScoOn = true
                    }
                    "Speaker" -> {
                        a.stopBluetoothSco()
                        a.isBluetoothScoOn = false
                        a.isSpeakerphoneOn = true
                    }
                    else -> {
                        a.stopBluetoothSco()
                        a.isBluetoothScoOn = false
                        a.isSpeakerphoneOn = false
                    }
                }
            }
        } catch (e: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    fun end(ctx: Context) {
        val a = am(ctx)
         current = name
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                a.clearCommunicationDevice()
            } else {
                a.stopBluetoothSco()
                a.isBluetoothScoOn = false
                a.isSpeakerphoneOn = false
            }
        } catch (e: Exception) {
        }
        a.mode = AudioManager.MODE_NORMAL
    }
}
