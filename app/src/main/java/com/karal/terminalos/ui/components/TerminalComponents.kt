package com.karal.terminalos.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karal.terminalos.ui.theme.T
import kotlinx.coroutines.delay

@Composable
fun TerminalDivider(label: String? = null) {
    val c = T.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(c.border)
        )
        if (!label.isNullOrBlank()) {
            Text(
                text = " $label ",
                color = c.primaryDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(c.border)
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    val c = T.colors
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = "> $title",
            color = c.primary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = "  $subtitle",
                color = c.textDim,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    val c = T.colors
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label.padEnd(14, ' '),
            color = c.primaryDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
        Text(
            text = ": ",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
        Text(
            text = value,
            color = c.text,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
    }
}

@Composable
fun TerminalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    val c = T.colors
    val bg = if (accent) c.primary.copy(alpha = 0.12f) else c.bgAlt
    val border = if (accent) c.primary else c.border
    Box(
        modifier = modifier
            .border(1.dp, border, RoundedCornerShape(4.dp))
            .background(bg, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (accent) c.primary else c.text,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = if (accent) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun TerminalChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = T.colors
    Box(
        modifier = modifier
            .border(1.dp, if (selected) c.primary else c.border, RoundedCornerShape(4.dp))
            .background(if (selected) c.primary.copy(alpha = 0.15f) else c.bgAlt, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = if (selected) "[$text]" else " $text ",
            color = if (selected) c.primary else c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp
        )
    }
}

@Composable
fun BlinkingCursor(visible: Boolean = true) {
    val c = T.colors
    val transition = rememberInfiniteTransition(label = "cursor")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )
    if (visible) {
        Text(
            text = "█",
            color = c.cursor.copy(alpha = alpha),
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp
        )
    }
}

@Composable
fun TypedText(
    fullText: String,
    modifier: Modifier = Modifier,
    charDelayMs: Long = 28L,
    style: TextStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp),
    color: androidx.compose.ui.graphics.Color = T.colors.primary
) {
    var shown by remember(fullText) { mutableStateOf("") }
    LaunchedEffect(fullText) {
        shown = ""
        for (i in fullText.indices) {
            shown = fullText.substring(0, i + 1)
            delay(charDelayMs)
        }
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(text = shown, style = style, color = color)
        if (shown.length < fullText.length) {
            BlinkingCursor()
        }
    }
}

@Composable
fun TerminalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val c = T.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, c.border, RoundedCornerShape(4.dp))
            .background(c.bgAlt, RoundedCornerShape(4.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "> ", color = c.primary, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = c.textDim,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = c.text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(c.cursor),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ProgressBarLine(
    label: String,
    percent: Int,
    modifier: Modifier = Modifier
) {
    val c = T.colors
    val p = percent.coerceIn(0, 100)
    val totalBlocks = 20
    val filled = (p * totalBlocks) / 100
    val empty = totalBlocks - filled
    val bar = "█".repeat(filled) + "░".repeat(empty)
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = c.primaryDim, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            Text(text = "$p%", color = c.text, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
        Text(
            text = "[$bar]",
            color = c.primary,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
fun EmptyState(message: String) {
    val c = T.colors
    Box(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "[ $message ]",
            color = c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp
        )
    }
}

@Composable
fun SettingToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val c = T.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = c.text, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = description, color = c.textDim, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = if (checked) "[ON ]" else "[OFF]",
            color = if (checked) c.primary else c.textDim,
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
