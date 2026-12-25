package com.namazpadho.app

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

fun Modifier.omrSwipe(onMove: (Int) -> Unit): Modifier = composed {
    val move by rememberUpdatedState(onMove)
    pointerInput(Unit) {
        var total = 0f
        detectHorizontalDragGestures(
            onDragStart = { total = 0f },
            onDragEnd = {
                if (total < -60.dp.toPx()) move(1)
                else if (total > 60.dp.toPx()) move(-1)
            }
        ) { change, amount ->
            change.consume()
            total += amount
        }
    }
}
