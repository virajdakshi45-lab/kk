package com.example.mylauncher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.mylauncher.data.AppInfo

/**
 * A single app icon + optional label, used on both the home screen and in the app drawer.
 * Supports tap (launch), long-press (customization), and drag (via the caller wiring
 * pointerInput around this composable where reordering is enabled).
 */
@Composable
fun AppIconTile(
    app: AppInfo,
    iconSizeDp: Int,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelColor: Color = Color.White
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bitmap = remember(app.componentKey) {
        app.icon.toBitmap(width = 256, height = 256).asImageBitmap()
    }

    Column(
        modifier = modifier
            .width((iconSizeDp + 24).dp)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = rememberRipple(bounded = false, radius = (iconSizeDp / 2 + 8).dp),
                onClick = onClick,
                onLongClick = onLongClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = app.label,
            modifier = Modifier
                .size(iconSizeDp.dp)
                .clip(RoundedCornerShape((iconSizeDp * 0.22f).dp))
        )
        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = app.label,
                color = labelColor,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.35f), blurRadius = 8f)
                )
            )
        }
    }
}
