package com.example.fundpulse.presentation.screens

import com.example.fundpulse.presentation.explore.FundDetailViewModel
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fundpulse.model.NavData
import com.example.fundpulse.presentation.components.ErrorView
import com.example.fundpulse.presentation.components.ShimmerBox
import com.example.fundpulse.presentation.explore.ChartPeriod
import com.example.fundpulse.ui.theme.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundDetailScreen(
    schemeCode: Int,
    onBack: () -> Unit,
    viewModel: FundDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isInWatchlist by viewModel.isInWatchlist.collectAsState()
    val isDark = LocalThemeIsDark.current

    val bookmarkColor by animateColorAsState(
        targetValue = if (isInWatchlist) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(300),
        label = "bookmark_color"
    )

    if (uiState.showWatchlistSheet) {
        val fund = viewModel.getFundAsSearchResult()
        if (fund != null) {
            AddToWatchlistBottomSheet(
                fund = fund,
                onDismiss = viewModel::dismissWatchlistSheet
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Slim TopAppBar — consistent with other screens ──────
        TopAppBar(
            title = {
                Text(
                    text = uiState.fund?.schemeName ?: "Fund Details",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
            actions = {
                if (uiState.error != null) {
                    IconButton(onClick = viewModel::loadFundDetails) {
                        Icon(Icons.Outlined.Refresh, "Retry", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                IconButton(onClick = viewModel::toggleWatchlistSheet) {
                    Icon(
                        imageVector = if (isInWatchlist) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isInWatchlist) "Remove from watchlist" else "Add to watchlist",
                        tint = bookmarkColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        when {
            uiState.isLoading -> FundDetailShimmer()
            uiState.error != null -> ErrorView(
                message = uiState.error!!,
                onRetry = viewModel::loadFundDetails,
                modifier = Modifier.fillMaxSize()
            )
            uiState.fund != null -> {
                val fund = uiState.fund!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // ── NAV hero ──────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = if (isDark) listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                        MaterialTheme.colorScheme.background
                                    ) else listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        // Badges
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (fund.fundHouse.isNotBlank()) {
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(fund.fundHouse.take(26), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (fund.schemeType.isNotBlank()) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(fund.schemeType.take(20), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // NAV value
                        Row(verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text("Latest NAV", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (fund.latestNav.isNotBlank() && fund.latestNav != "N/A") "₹${fund.latestNav}" else "N/A",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 34.sp
                                )
                            }
                            if (fund.latestNavDate.isNotBlank()) {
                                Spacer(Modifier.width(10.dp))
                                Text("as of ${fund.latestNavDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 5.dp))
                            }
                        }
                    }

                    // ── Chart ─────────────────────────────────────
                    ChartSection(
                        navData = uiState.chartData,
                        selectedPeriod = uiState.selectedPeriod,
                        onPeriodSelected = viewModel::onPeriodSelected,
                        isDark = isDark
                    )

                    Spacer(Modifier.height(20.dp))

                    // ── Info table ────────────────────────────────
                    FundInfoSection(fund = fund, isDark = isDark)

                    Spacer(Modifier.height(40.dp))
                }
            }
        }
    }
}

// ── Chart section ─────────────────────────────────────────────────────────────
@Composable
private fun ChartSection(
    navData: List<NavData>,
    selectedPeriod: ChartPeriod,
    onPeriodSelected: (ChartPeriod) -> Unit,
    isDark: Boolean
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        // Period pills
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ChartPeriod.values().forEach { period ->
                val sel = period == selectedPeriod
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onPeriodSelected(period) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = period.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (navData.isNotEmpty()) {
            NAVLineChart(navData = navData, isDark = isDark, modifier = Modifier.fillMaxWidth().height(200.dp))
        } else {
            Box(
                Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) CardNavy else MaterialTheme.colorScheme.surfaceVariant),
                Alignment.Center
            ) { Text("No chart data", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun NAVLineChart(navData: List<NavData>, isDark: Boolean, modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val bg = if (isDark) CardNavy else MaterialTheme.colorScheme.surfaceVariant
    val fillStart = primaryColor.copy(alpha = 0.25f)
    val fillEnd = primaryColor.copy(alpha = 0f)

    val sampled = remember(navData) {
        if (navData.size <= 200) navData
        else { val s = navData.size / 200; navData.filterIndexed { i, _ -> i % s == 0 } }
    }
    val minNav = remember(sampled) { sampled.minOfOrNull { it.nav } ?: 0f }
    val maxNav = remember(sampled) { sampled.maxOfOrNull { it.nav } ?: 1f }
    val range = maxNav - minNav

    Canvas(modifier.clip(RoundedCornerShape(16.dp)).background(bg).padding(16.dp)) {
        if (sampled.size < 2) return@Canvas
        val w = size.width; val h = size.height
        val step = w / (sampled.size - 1)
        val pts = sampled.mapIndexed { i, d ->
            Offset(i * step, if (range > 0) h - ((d.nav - minNav) / range * h) else h / 2)
        }
        // Fill
        val path = Path().apply {
            moveTo(pts.first().x, h); pts.forEach { lineTo(it.x, it.y) }
            lineTo(pts.last().x, h); close()
        }
        drawPath(path, Brush.verticalGradient(listOf(fillStart, fillEnd), 0f, h))
        // Line
        for (i in 0 until pts.size - 1) {
            drawLine(primaryColor, pts[i], pts[i + 1], 2.5.dp.toPx(), StrokeCap.Round)
        }
        drawCircle(primaryColor, 4.dp.toPx(), pts.first())
        drawCircle(primaryColor, 5.dp.toPx(), pts.last())
        drawCircle(bg, 3.dp.toPx(), pts.last())
    }
}

// ── Fund info table ───────────────────────────────────────────────────────────
@Composable
private fun FundInfoSection(fund: com.example.fundpulse.model.MutualFund, isDark: Boolean) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        Text("Fund Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(bottom = 10.dp))
        val bg = if (isDark) CardNavy else MaterialTheme.colorScheme.surface
        val border = if (isDark) CardNavyLight else MaterialTheme.colorScheme.outline
        Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardColors(bg), CardDefaults.cardElevation(0.dp)) {
            Column(
                Modifier.fillMaxWidth().border(1.dp, border, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoRow("Fund House", fund.fundHouse.ifBlank { "—" }, border)
                InfoRow("Scheme Type", fund.schemeType.ifBlank { "—" }, border)
                InfoRow("Category", fund.schemeCategory.ifBlank { "—" }, border)
                InfoRow("Scheme Code", fund.schemeCode.toString(), border)
                InfoRow("Latest NAV", if (fund.latestNav.isNotBlank() && fund.latestNav != "N/A") "₹${fund.latestNav}" else "—", border)
                InfoRow("NAV Date", fund.latestNavDate.ifBlank { "—" }, border, showDivider = false)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, dividerColor: androidx.compose.ui.graphics.Color, showDivider: Boolean = true) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f), textAlign = TextAlign.End, maxLines = 2)
    }
    if (showDivider) HorizontalDivider(color = dividerColor, thickness = 0.5.dp, modifier = Modifier.padding(top = 12.dp))
}

// ── Shimmer ───────────────────────────────────────────────────────────────────
@Composable
private fun FundDetailShimmer() {
    Column(Modifier.padding(20.dp)) {
        ShimmerBox(Modifier.fillMaxWidth(0.5f).height(18.dp))
        Spacer(Modifier.height(10.dp))
        ShimmerBox(Modifier.width(100.dp).height(36.dp))
        Spacer(Modifier.height(20.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(200.dp))
        Spacer(Modifier.height(20.dp))
        repeat(5) { ShimmerBox(Modifier.fillMaxWidth().height(40.dp)); Spacer(Modifier.height(8.dp)) }
    }
}