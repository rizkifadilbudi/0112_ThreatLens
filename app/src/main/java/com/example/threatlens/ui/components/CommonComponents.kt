package com.example.threatlens.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.threatlens.ui.theme.*

@Composable
fun ThreatLensBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    tint: Color = TextPrimary,
    accent: Color = BrandIndigo
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = w * 0.075f

        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            lineTo(w * 0.88f, h * 0.22f)
            lineTo(w * 0.88f, h * 0.52f)
            cubicTo(w * 0.88f, h * 0.74f, w * 0.72f, h * 0.88f, w * 0.5f, h * 0.94f)
            cubicTo(w * 0.28f, h * 0.88f, w * 0.12f, h * 0.74f, w * 0.12f, h * 0.52f)
            lineTo(w * 0.12f, h * 0.22f)
            close()
        }
        drawPath(path = shield, color = tint, style = Stroke(width = strokeW))

        val center = Offset(w * 0.5f, h * 0.50f)
        drawCircle(color = accent, radius = w * 0.20f, center = center, style = Stroke(width = strokeW * 0.9f))
        drawCircle(color = tint, radius = w * 0.06f, center = center)
    }
}

@Composable
fun SectionEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextMuted
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontFamily = MonoFontFamily,
        letterSpacing = 1.1.sp,
        color = color,
        modifier = modifier
    )
}

@Composable
fun StatusBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    val normalized = label.lowercase()
    val fgColor = when (normalized) {
        "approved", "aktif", "rendah" -> StatusApproved
        "pending", "sedang" -> StatusPending
        "rejected", "tinggi", "nonaktif" -> StatusRejected
        "kritis" -> StatusCritical
        "edited", "admin" -> StatusEdited
        else -> TextSecondary
    }

    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        color = fgColor,
        maxLines = 1,
        modifier = modifier
    )
}

@Composable
fun SharpFilterTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) BrandIndigo else SurfacePaper
    val fg = if (selected) Color.White else TextSecondary
    val border = if (selected) BrandIndigo else OutlineSlate

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "Cari",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Hapus pencarian",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = SurfaceSubtle,
            unfocusedContainerColor = SurfaceSubtle,
            focusedBorderColor = BrandIndigo,
            unfocusedBorderColor = OutlineSlate,
            cursorColor = BrandIndigo
        )
    )
}

@Composable
fun IndicatorCodeLine(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = MonoFontFamily,
        color = CyberBlueAccent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceSubtle)
            .padding(horizontal = 7.dp, vertical = 4.dp)
    )
}

@Composable
fun MetricCell(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    labelColor: Color = TextMuted,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontFamily = MonoFontFamily,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Globally clears active text-field focus whenever the soft keyboard is dismissed
 * (e.g. when the user presses the device Back button).
 */
/**
 * Input validation limits aligned with SRS Section 6.1.3 PostgreSQL schema.
 */
object InputLimits {
    const val MIN_NAME = 3
    const val MAX_NAME = 100
    const val MAX_EMAIL = 100
    const val MIN_PASSWORD = 8
    const val MAX_PASSWORD = 64

    const val MIN_REPORT_TITLE = 5
    const val MAX_REPORT_TITLE = 150
    const val MIN_TARGET = 3
    const val MAX_TARGET = 255
    const val MIN_DESCRIPTION = 10
    const val MAX_DESCRIPTION = 2000

    const val MIN_NOTE = 5
    const val MAX_NOTE = 1000

    const val MIN_CATEGORY_NAME = 3
    const val MAX_CATEGORY_NAME = 80
    const val MAX_CATEGORY_DESC = 500

    const val MIN_INDICATOR = 3
    const val MAX_INDICATOR = 255
    const val MIN_INDICATOR_TYPE = 2
    const val MAX_INDICATOR_TYPE = 50
}

@Composable
fun FieldCounterText(
    current: Int,
    max: Int,
    error: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = error ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = if (error != null) StatusRejected else TextMuted
        )
        Text(
            text = "$current/$max",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = MonoFontFamily,
            color = if (current >= max) StatusPending else TextMuted
        )
    }
}

@Composable
fun ClearFocusOnImeDismiss() {
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var wasImeVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isImeVisible) {
        if (wasImeVisible && !isImeVisible) {
            focusManager.clearFocus(force = true)
        }
        wasImeVisible = isImeVisible
    }
}

@Composable
fun HairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = HairlineBorder
) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = color)
}

@Composable
fun EmptyStateView(
    message: String,
    code: String = "NO_RECORDS",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.Start
    ) {
        SectionEyebrow(text = code, color = TextMuted)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String = "Ya, Lanjutkan",
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(8.dp),
        containerColor = SurfacePaper,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) StatusRejected else BrandIndigo,
                    contentColor = Color.White
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, OutlineSlate)
            ) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}
