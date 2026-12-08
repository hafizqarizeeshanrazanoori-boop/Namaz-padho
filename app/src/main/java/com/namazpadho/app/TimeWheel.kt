package com.namazpadho.app

import android.os.Build
import android.widget.NumberPicker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun TimeWheel(hour: Int, minute: Int, onChange: (Int, Int) -> Unit) {
    val th = LocalTheme.current
    val color = th.text.toArgb()
    val curHour by rememberUpdatedState(hour)
    val curMin by rememberUpdatedState(minute)
    val cb by rememberUpdatedState(onChange)

    val h12 = if (hour % 12 == 0) 12 else hour % 12
    val pm = if (hour >= 12) 1 else 0

    fun style(p: NumberPicker) {
        p.descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
        if (Build.VERSION.SDK_INT >= 29) p.textColor = color
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        // Hour
        AndroidView(
            modifier = Modifier.weight(1f).height(150.dp),
            factory = { c ->
                NumberPicker(c).apply {
                    minValue = 1
                    maxValue = 12
                    style(this)
                    setOnValueChangedListener { _, _, n ->
                        val add = if (curHour >= 12) 12 else 0
                        cb((n % 12) + add, curMin)
                    }
                }
            },
            update = { it.value = h12 }
        )
        // Minute
        AndroidView(
            modifier = Modifier.weight(1f).height(150.dp),
            factory = { c ->
                NumberPicker(c).apply {
                    minValue = 0
                    maxValue = 59
                    displayedValues = Array(60) { i -> "%02d".format(i) }
                    style(this)
                    setOnValueChangedListener { _, _, n ->
                        cb(curHour, n)
                    }
                }
            },
            update = { it.value = minute }
        )
        // AM / PM
        AndroidView(
            modifier = Modifier.weight(1f).height(150.dp),
            factory = { c ->
                NumberPicker(c).apply {
                    minValue = 0
                    maxValue = 1
                    displayedValues = arrayOf("AM", "PM")
                    wrapSelectorWheel = false
                    style(this)
                    setOnValueChangedListener { _, _, n ->
                        val add = if (n == 1) 12 else 0
                        cb((curHour % 12) + add, curMin)
                    }
                }
            },
            update = { it.value = pm }
        )
    }
}
