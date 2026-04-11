package com.example.fundpulse.presentation.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fundpulse.model.MutualFund
import com.example.fundpulse.model.NavData
import com.example.fundpulse.presentation.components.ErrorView
import com.example.fundpulse.presentation.components.ShimmerBox
import com.example.fundpulse.presentation.explore.ChartPeriod
import com.example.fundpulse.presentation.explore.FundDetailViewModel
import com.example.fundpulse.ui.theme.CardNavy
import com.example.fundpulse.ui.theme.LocalThemeIsDark
import com.example.fundpulse.ui.theme.CardNavyLight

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
        targetValue = if (isInWatchlist) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Row {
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
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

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
                    // Hero Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = if (isDark) listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        MaterialTheme.colorScheme.background
                                    ) else listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                                        MaterialTheme.colorScheme.background
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        // AMC Badge
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = fund.fundHouse.take(30),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (fund.schemeType.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = fund.schemeType,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = fund.schemeName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 30.sp
                        )

                        Spacer(Modifier.height(16.dp))

                        // NAV display
                        Row(verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text(
                                    text = "Latest NAV",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (fund.latestNav != "N/A") "₹${fund.latestNav}" else "N/A",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 36.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            if (fund.latestNavDate.isNotBlank()) {
                                Text(
                                    text = "as of ${fund.latestNavDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                    }

                    // Chart Section
                    ChartSection(
                        navData = uiState.chartData,
                        selectedPeriod = uiState.selectedPeriod,
                        onPeriodSelected = viewModel::onPeriodSelected,
                        isDark = isDark
                    )

                    Spacer(Modifier.height(24.dp))

                    // Fund Info Cards
                    FundInfoSection(fund = fund, isDark = isDark)

                    Spacer(Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
private fun ChartSection(
    navData: List<NavData>,
    selectedPeriod: ChartPeriod,
    onPeriodSelected: (ChartPeriod) -> Unit,
    isDark: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        // Period selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChartPeriod.values().forEach { period ->
                val isSelected = period == selectedPeriod
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { onPeriodSelected(period) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = period.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Chart
        if (navData.isNotEmpty()) {
            NAVLineChart(
                navData = navData,
                isDark = isDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) CardNavy else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No chart data available",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NAVLineChart(
    navData: List<NavData>,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = if (isDark) CardNavy else MaterialTheme.colorScheme.surfaceVariant
    val lineColor = primaryColor
    val fillStartColor = primaryColor.copy(alpha = 0.3f)
    val fillEndColor = primaryColor.copy(alpha = 0f)

    // Sample data for performance - take every Nth point for large datasets
    val sampledData = remember(navData) {
        if (navData.size <= 200) navData
        else {
            val step = navData.size / 200
            navData.filterIndexed { index, _ -> index % step == 0 }
        }
    }

    val minNav = remember(sampledData) { sampledData.minOfOrNull { it.nav } ?: 0f }
    val maxNav = remember(sampledData) { sampledData.maxOfOrNull { it.nav } ?: 1f }
    val range = maxNav - minNav

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(surfaceColor)
            .padding(16.dp)
    ) {
        if (sampledData.size < 2) return@Canvas

        val width = size.width
        val height = size.height
        val stepX = width / (sampledData.size - 1)

        val points = sampledData.mapIndexed { index, navData ->
            val x = index * stepX
            val y = if (range > 0) {
                height - ((navData.nav - minNav) / range * height)
            } else height / 2
            Offset(x, y)
        }

        // Draw fill
        val fillPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(points.first().x, height)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillStartColor, fillEndColor),
                startY = 0f,
                endY = height
            )
        )

        // Draw line
        for (i in 0 until points.size - 1) {
            drawLine(
                color = lineColor,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 2.5.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        // Dots at start and end
        drawCircle(color = lineColor, radius = 4.dp.toPx(), center = points.first())
        drawCircle(color = lineColor, radius = 5.dp.toPx(), center = points.last())
        drawCircle(
            color = surfaceColor,
            radius = 3.dp.toPx(),
            center = points.last()
        )
    }
}

@Composable
private fun FundInfoSection(
    fund: MutualFund,
    isDark: Boolean
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "Fund Details",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val cardBg = if (isDark) CardNavy else MaterialTheme.colorScheme.surface
        val borderColor = if (isDark) CardNavyLight else MaterialTheme.colorScheme.outline

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                InfoRow("Fund House", fund.fundHouse.ifBlank { "N/A" })
                HorizontalDivider(color = borderColor, thickness = 0.5.dp)
                InfoRow("Scheme Type", fund.schemeType.ifBlank { "N/A" })
                HorizontalDivider(color = borderColor, thickness = 0.5.dp)
                InfoRow("Category", fund.schemeCategory.ifBlank { "N/A" })
                HorizontalDivider(color = borderColor, thickness = 0.5.dp)
                InfoRow("Scheme Code", fund.schemeCode.toString())
                HorizontalDivider(color = borderColor, thickness = 0.5.dp)
                InfoRow("Latest NAV", if (fund.latestNav != "N/A") "₹${fund.latestNav}" else "N/A")
                HorizontalDivider(color = borderColor, thickness = 0.5.dp)
                InfoRow("NAV Date", fund.latestNavDate.ifBlank { "N/A" })
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            maxLines = 2
        )
    }
}

@Composable
private fun FundDetailShimmer() {
    Column(modifier = Modifier.padding(20.dp)) {
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.5f).height(20.dp))
        Spacer(Modifier.height(12.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.9f).height(28.dp))
        Spacer(Modifier.height(6.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(0.7f).height(24.dp))
        Spacer(Modifier.height(24.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(200.dp))
        Spacer(Modifier.height(24.dp))
        repeat(5) {
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(44.dp))
            Spacer(Modifier.height(8.dp))
        }
    }
}