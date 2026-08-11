package com.example.mylauncher.ui.components

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Large modern clock + date, updating automatically every minute and respecting
 * the device locale and 12/24-hour system setting (never hard-coded).
 */
@Composable
fun ClockWidget(
    showClock: Boolean,
    showDate: Boolean,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    if (!showClock && !showDate) return

    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }

    LaunchedEffectTick { now = Date() }

    val is24Hour = DateFormat.is24HourFormat(context)
    val timePattern = if (is24Hour) "HH:mm" else "h:mm"
    val timeFormat = remember(is24Hour) { SimpleDateFormat(timePattern, Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()) }

    Column(
        modifier = modifier.padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showClock) {
            Text(
                text = timeFormat.format(now),
                color = textColor,
                fontSize = 76.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Light,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.displayLarge.copy(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.25f), blurRadius = 16f)
                )
            )
        }
        if (showDate) {
            Text(
                text = dateFormat.format(now),
                color = textColor.copy(alpha = 0.85f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.25f), blurRadius = 12f)
                )
            )
        }
    }
}

/** Ticks the given [onTick] callback once immediately, then every 30 seconds while composed. */
@Composable
private fun LaunchedEffectTick(onTick: () -> Unit) {
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            onTick()
            delay(30_000)
        }
    }
}
