package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EcoCritical
import com.example.ui.theme.EcoCriticalContainer
import com.example.ui.theme.EcoEmerald
import com.example.ui.theme.EcoForestGreen
import com.example.ui.theme.EcoGold
import com.example.ui.theme.EcoGoldContainer
import com.example.ui.theme.EcoMint
import com.example.ui.theme.EcoNavy
import com.example.ui.theme.EcoNormal
import com.example.ui.theme.EcoNormalContainer
import com.example.ui.theme.EcoOnCriticalContainer
import com.example.ui.theme.EcoOnGoldContainer
import com.example.ui.theme.EcoOnNormalContainer
import com.example.ui.theme.EcoOnWarningContainer
import com.example.ui.theme.EcoWarning
import com.example.ui.theme.EcoWarningContainer

@Composable
fun EcoTrackLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    backgroundColor: Color = EcoForestGreen,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            // Shield contour
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.88f, h * 0.22f)
                lineTo(w * 0.84f, h * 0.58f)
                quadraticTo(w * 0.72f, h * 0.82f, w * 0.50f, h * 0.94f)
                quadraticTo(w * 0.28f, h * 0.82f, w * 0.16f, h * 0.58f)
                lineTo(w * 0.12f, h * 0.22f)
                close()
            }
            drawPath(
                path = shield,
                color = Color.White,
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Eco pulse wave
            val pulse = Path().apply {
                moveTo(w * 0.22f, h * 0.54f)
                lineTo(w * 0.36f, h * 0.54f)
                lineTo(w * 0.46f, h * 0.32f)
                lineTo(w * 0.57f, h * 0.70f)
                lineTo(w * 0.67f, h * 0.48f)
                lineTo(w * 0.79f, h * 0.48f)
            }
            drawPath(
                path = pulse,
                color = EcoMint,
                style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.055f,
                center = Offset(w * 0.79f, h * 0.48f)
            )
        }
    }
}

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, label) = when (status.lowercase()) {
        "critical" -> Triple(EcoCriticalContainer, EcoOnCriticalContainer, "Critical")
        "warning" -> Triple(EcoWarningContainer, EcoOnWarningContainer, "Warning")
        "offline" -> Triple(EcoCriticalContainer, EcoOnCriticalContainer, "Offline")
        "suspended" -> Triple(EcoCriticalContainer, EcoOnCriticalContainer, "Suspended")
        "resolved" -> Triple(EcoNormalContainer, EcoOnNormalContainer, "Resolved")
        "unresolved" -> Triple(EcoWarningContainer, EcoOnWarningContainer, "Unresolved")
        "online" -> Triple(EcoNormalContainer, EcoOnNormalContainer, "Online")
        "active" -> Triple(EcoNormalContainer, EcoOnNormalContainer, "Active")
        else -> Triple(EcoNormalContainer, EcoOnNormalContainer, "Normal")
    }
    val dotColor = when (status.lowercase()) {
        "critical", "offline", "suspended" -> EcoCritical
        "warning", "unresolved" -> EcoWarning
        else -> EcoNormal
    }

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SimulatedBadge(
    label: String = "Simulated OBD-II Mode",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = Color(0xFFE0F2FE),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color(0xFFBAE6FD))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Sensors,
                contentDescription = "Simulated mode indicator",
                tint = Color(0xFF0369A1),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF0369A1),
                maxLines = 1
            )
        }
    }
}

@Composable
fun GoldCoinsPill(
    coins: Long,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = EcoGoldContainer,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, EcoGold.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "EcoCoins",
                tint = EcoGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$coins",
                style = MaterialTheme.typography.labelLarge,
                color = EcoOnGoldContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color = EcoForestGreen,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = EcoNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EcoCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.5.dp
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun FuelTypeChipBadge(
    fuelType: String,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (fuelType) {
        "EV" -> Color(0xFFD1FAE5) to EcoEmerald
        "Gas" -> Color(0xFFE0F2FE) to Color(0xFF0284C7)
        "Diesel" -> Color(0xFFFEF3C7) to EcoWarning
        else -> Color(0xFFE2E8F0) to EcoNavy
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = fuelType,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
