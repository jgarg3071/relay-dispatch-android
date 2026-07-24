package com.relayoperations.dispatch.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.relayoperations.dispatch.data.OperationalTone
import com.relayoperations.dispatch.ui.theme.RelayBlue
import com.relayoperations.dispatch.ui.theme.RelayBlueDark
import com.relayoperations.dispatch.ui.theme.StatusAmber
import com.relayoperations.dispatch.ui.theme.StatusAmberDark
import com.relayoperations.dispatch.ui.theme.StatusGreen
import com.relayoperations.dispatch.ui.theme.StatusGreenDark
import com.relayoperations.dispatch.ui.theme.StatusRed
import com.relayoperations.dispatch.ui.theme.StatusRedDark

val ScreenHorizontalPadding = 24.dp

@Immutable
data class TonePalette(
    val foreground: Color,
    val background: Color,
)

@Composable
fun tonePalette(tone: OperationalTone): TonePalette {
    val dark = isSystemInDarkTheme()
    val foreground = when (tone) {
        OperationalTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
        OperationalTone.Info -> if (dark) RelayBlueDark else RelayBlue
        OperationalTone.Success -> if (dark) StatusGreenDark else StatusGreen
        OperationalTone.Warning -> if (dark) StatusAmberDark else StatusAmber
        OperationalTone.Critical -> if (dark) StatusRedDark else StatusRed
    }
    return TonePalette(
        foreground = foreground,
        background = foreground.copy(alpha = if (dark) 0.15f else 0.09f),
    )
}

@Composable
fun RelayLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val mark = MaterialTheme.colorScheme.onPrimary
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary),
    ) {
        val dotRadius = this.size.minDimension * 0.09f
        val start = Offset(this.size.width * 0.28f, this.size.height * 0.38f)
        val end = Offset(this.size.width * 0.72f, this.size.height * 0.63f)
        val middleX = this.size.width * 0.55f
        val line = Path().apply {
            moveTo(start.x + dotRadius, start.y)
            lineTo(middleX, start.y)
            quadraticTo(
                this@Canvas.size.width * 0.63f,
                start.y,
                this@Canvas.size.width * 0.63f,
                this@Canvas.size.height * 0.51f,
            )
            lineTo(this@Canvas.size.width * 0.63f, end.y)
            lineTo(end.x - dotRadius, end.y)
        }
        drawPath(
            path = line,
            color = mark,
            style = Stroke(width = this.size.width * 0.075f, cap = StrokeCap.Round),
        )
        drawCircle(mark, dotRadius, start)
        drawCircle(mark, dotRadius, end)
    }
}

@Composable
fun ProductHeader(
    modifier: Modifier = Modifier,
    onNotificationClick: (() -> Unit)? = null,
) {
    var showsNotifications by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RelayLogo()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "RELAY OPERATIONS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Dispatch center · North region",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = {
                if (onNotificationClick != null) onNotificationClick() else showsNotifications = true
            },
            modifier = Modifier
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .size(40.dp),
        ) {
            Icon(
                Icons.Outlined.NotificationsNone,
                contentDescription = "Notifications",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.width(8.dp))
        InitialAvatar(initials = "AD", size = 40.dp)
    }
    if (showsNotifications) {
        AlertDialog(
            onDismissRequest = { showsNotifications = false },
            title = { Text("Operations updates") },
            text = { Text("No unread updates. Assignment and incident changes are saved on this device.") },
            confirmButton = {
                TextButton(onClick = { showsNotifications = false }) { Text("Done") }
            },
        )
    }
}

@Composable
fun PageTitle(
    eyebrow: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun RelayPanel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(clickModifier),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun StatusPill(
    text: String,
    tone: OperationalTone,
    modifier: Modifier = Modifier,
    showDot: Boolean = true,
) {
    val palette = tonePalette(tone)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(palette.background)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showDot) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(palette.foreground, CircleShape),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = palette.foreground,
            maxLines = 1,
        )
    }
}

@Composable
fun InitialAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    emphasized: Boolean = false,
) {
    val background = if (emphasized) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val foreground = if (emphasized) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    Box(
        modifier = modifier
            .size(size)
            .background(background, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = foreground,
        )
    }
}

@Composable
fun MetricCell(
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
    tone: OperationalTone = OperationalTone.Neutral,
) {
    val valueColor = if (tone == OperationalTone.Neutral) {
        MaterialTheme.colorScheme.onSurface
    } else {
        tonePalette(tone).foreground
    }
    Column(modifier.padding(16.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun RelayProgress(
    progress: Float,
    label: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

@Composable
fun ActiveRailRow(
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .animateContentSize(),
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(
                    if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                    RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp),
                ),
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .wrapContentHeight(),
            content = content,
        )
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f),
        )
    }
}

@Composable
fun FilterTabs(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelected(option) },
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                )
            }
        }
    }
}

@Composable
fun PrimaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun MapPreview(
    modifier: Modifier = Modifier,
) {
    val road = MaterialTheme.colorScheme.outlineVariant
    val minorRoad = MaterialTheme.colorScheme.surfaceVariant
    val route = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurfaceVariant
    val green = tonePalette(OperationalTone.Success).foreground
    val amber = tonePalette(OperationalTone.Warning).foreground

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            fun roadPath(points: List<Offset>, width: Float, color: Color) {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round))
            }

            val w = size.width
            val h = size.height
            roadPath(
                listOf(
                    Offset(-20f, h * 0.22f),
                    Offset(w * 0.28f, h * 0.36f),
                    Offset(w * 0.55f, h * 0.22f),
                    Offset(w + 30f, h * 0.32f),
                ),
                width = 18f,
                color = road,
            )
            roadPath(
                listOf(
                    Offset(w * 0.12f, -20f),
                    Offset(w * 0.24f, h * 0.4f),
                    Offset(w * 0.2f, h + 20f),
                ),
                width = 12f,
                color = minorRoad,
            )
            roadPath(
                listOf(
                    Offset(w * 0.72f, -20f),
                    Offset(w * 0.64f, h * 0.43f),
                    Offset(w * 0.84f, h + 20f),
                ),
                width = 14f,
                color = road,
            )
            roadPath(
                listOf(
                    Offset(-20f, h * 0.78f),
                    Offset(w * 0.31f, h * 0.68f),
                    Offset(w * 0.62f, h * 0.79f),
                    Offset(w + 20f, h * 0.66f),
                ),
                width = 10f,
                color = minorRoad,
            )
            roadPath(
                listOf(
                    Offset(w * 0.27f, h * 0.34f),
                    Offset(w * 0.45f, h * 0.52f),
                    Offset(w * 0.67f, h * 0.43f),
                ),
                width = 7f,
                color = route,
            )
            drawCircle(surface, radius = 10f, center = Offset(w * 0.27f, h * 0.34f))
            drawCircle(route, radius = 6f, center = Offset(w * 0.27f, h * 0.34f))
            drawCircle(surface, radius = 10f, center = Offset(w * 0.67f, h * 0.43f))
            drawCircle(green, radius = 6f, center = Offset(w * 0.67f, h * 0.43f))
            drawCircle(surface, radius = 10f, center = Offset(w * 0.45f, h * 0.52f))
            drawCircle(amber, radius = 6f, center = Offset(w * 0.45f, h * 0.52f))
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(14.dp, 14.dp),
            shape = RoundedCornerShape(7.dp),
            color = surface.copy(alpha = 0.94f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Place,
                    contentDescription = null,
                    tint = route,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "North coverage",
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurface,
                )
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset((-12).dp, (-12).dp),
            shape = RoundedCornerShape(7.dp),
            color = surface.copy(alpha = 0.94f),
        ) {
            Text(
                text = "7 live locations",
                style = MaterialTheme.typography.labelMedium,
                color = onSurface,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            )
        }
    }
}

@Composable
fun RelayTimelineNode(
    title: String,
    detail: String,
    complete: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = if (complete) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }
    Row(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.width(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .requiredSize(10.dp)
                    .background(color, CircleShape),
            )
            if (!isLast) {
                Box(
                    Modifier
                        .width(1.dp)
                        .height(42.dp)
                        .background(
                            if (complete) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.padding(bottom = if (isLast) 0.dp else 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun PanelDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
fun Chevron(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Icon(
        Icons.Outlined.ChevronRight,
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(20.dp),
    )
}
