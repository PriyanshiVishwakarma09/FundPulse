package com.example.fundpulse.presentation.components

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fundpulse.model.FundSearchResult
import com.example.fundpulse.ui.theme.*

private val avatarPalette = listOf(
    Color(0xFF6C5CE7) to Color(0xFFEDE9FF),
    Color(0xFF00B894) to Color(0xFFD4F5EC),
    Color(0xFF0984E3) to Color(0xFFD4EAFF),
    Color(0xFFE17055) to Color(0xFFFFEAE5),
    Color(0xFFF9CA24) to Color(0xFFFFF8DC),
    Color(0xFFE84393) to Color(0xFFFFE0F0),
    Color(0xFF00CEC9) to Color(0xFFD4F8F7),
    Color(0xFF6D4C41) to Color(0xFFEFEBE9),
)

private fun avatarColors(name: String): Pair<Color, Color> =
    avatarPalette[(name.firstOrNull()?.code ?: 0) % avatarPalette.size]

private fun initials(name: String) = name
    .split(" ").filter { it.isNotBlank() }.take(2)
    .joinToString("") { it.first().uppercaseChar().toString() }

@Composable
fun FundCard(
    fund: FundSearchResult,
    isInWatchlist: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeIsDark.current
    val cardBg = if (isDark) CardNavy else MaterialTheme.colorScheme.surface
    val border = if (isDark) CardNavyLight else MaterialTheme.colorScheme.outline
    val (iconColor, iconBg) = avatarColors(fund.schemeName)

    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, border, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coloured initials avatar
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials(fund.schemeName),
                    fontWeight = FontWeight.ExtraBold,
                    color = iconColor,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fund.schemeName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
                if (fund.fundHouse.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = fund.fundHouse,
                        style = MaterialTheme.typography.labelSmall,
                        color = iconColor.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 10.sp
                    )
                }
                if (fund.schemeCategory.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = fund.schemeCategory,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "NAV",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (fund.latestNav.isNotBlank() && fund.latestNav != "N/A")
                        "₹${fund.latestNav}" else "—",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isInWatchlist) {
                    Spacer(Modifier.height(4.dp))
                    Icon(Icons.Filled.Bookmark, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
fun FundGridCard(
    fund: FundSearchResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalThemeIsDark.current
    val cardBg = if (isDark) CardNavy else MaterialTheme.colorScheme.surface
    val border = if (isDark) CardNavyLight else MaterialTheme.colorScheme.outline
    val (iconColor, iconBg) = avatarColors(fund.schemeName)

    Card(
        modifier = modifier.aspectRatio(1f).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, border, RoundedCornerShape(18.dp))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials(fund.schemeName),
                        fontWeight = FontWeight.ExtraBold,
                        color = iconColor,
                        fontSize = 16.sp
                    )
                }
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier
                                .width(3.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(iconColor.copy(alpha = 0.7f))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = fund.schemeName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 14.sp
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    // NAV pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(iconColor.copy(alpha = 0.15f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (fund.latestNav.isNotBlank() && fund.latestNav != "N/A")
                                "₹${fund.latestNav}" else "N/A",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = iconColor
                        )
                    }
                }
            }
        }
    }
}

// ── Shimmer skeleton ──────────────────────────────────────────────────────────
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(12.dp)
) {
    val isDark = LocalThemeIsDark.current
    val colors = if (isDark) listOf(CardNavy, CardNavyLight, CardNavy)
    else listOf(Color(0xFFE8EDF5), Color(0xFFF5F7FF), Color(0xFFE8EDF5))
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "x"
    )
    Box(modifier = modifier.clip(shape).background(
        Brush.linearGradient(colors, Offset(x - 200f, 0f), Offset(x, 0f))
    ))
}

@Composable
fun FundCardShimmer(modifier: Modifier = Modifier) {
    val isDark = LocalThemeIsDark.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CardNavy else MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ShimmerBox(Modifier.size(46.dp), RoundedCornerShape(14.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                ShimmerBox(Modifier.fillMaxWidth(0.75f).height(14.dp))
                Spacer(Modifier.height(7.dp))
                ShimmerBox(Modifier.fillMaxWidth(0.45f).height(11.dp))
            }
            Spacer(Modifier.width(8.dp))
            ShimmerBox(Modifier.width(52.dp).height(18.dp))
        }
    }
}

// ── Section header ────────────────────────────────────────────────────────────
@Composable
fun SectionHeader(title: String, onViewAll: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        TextButton(onClick = onViewAll) {
            Text("View All", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
}


@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("⚠️", fontSize = 42.sp)
        Spacer(Modifier.height(14.dp))
        Text("Something went wrong", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRetry, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Try Again", color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

// ── Trend chip ────────────────────────────────────────────────────────────────
@Composable
fun NavChangeChip(label: String, change: Float?, modifier: Modifier = Modifier) {
    val pos = (change ?: 0f) >= 0f
    Box(modifier.clip(RoundedCornerShape(8.dp)).background((if (pos) GainGreen else LossRed).copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (pos) Icons.Outlined.TrendingUp else Icons.Outlined.TrendingDown, null, tint = if (pos) GainGreen else LossRed, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (pos) GainGreen else LossRed)
        }
    }
}