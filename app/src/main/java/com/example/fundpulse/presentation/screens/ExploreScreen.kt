package com.example.fundpulse.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.fundpulse.model.FundCategory
import com.example.fundpulse.presentation.components.ErrorView
import com.example.fundpulse.presentation.components.FundGridCard
import com.example.fundpulse.presentation.components.SectionHeader
import com.example.fundpulse.presentation.components.ShimmerBox
import com.example.fundpulse.ui.theme.CardNavy
import com.example.fundpulse.ui.theme.CardNavyLight
import com.example.fundpulse.ui.theme.LocalThemeIsDark
import com.example.fundpulse.ui.theme.LocalThemeToggle
import com.example.fundpulse.presentation.explore.ExploreViewModel
import com.example.fundpulse.presentation.explore.CategoryState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    onFundClick: (Int) -> Unit,
    onViewAllClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDark = LocalThemeIsDark.current
    val toggleTheme = LocalThemeToggle.current

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = viewModel::loadAllCategories,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                ExploreHeader(
                    isDark = isDark,
                    onSearchClick = onSearchClick,
                    onToggleTheme = toggleTheme
                )
            }

            FundCategory.values().forEach { category ->
                val state = uiState.categories[category] ?: CategoryState(isLoading = true)

                item(key = "hdr_${category.name}") {
                    SectionHeader(
                        title = category.displayName,
                        onViewAll = { onViewAllClick(category.name) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                    )
                }
                item(key = "body_${category.name}") {
                    CategoryContent(
                        state = state,
                        onFundClick = onFundClick,
                        onRetry = { viewModel.refreshCategory(category) }
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}


@Composable
private fun ExploreHeader(
    isDark: Boolean,
    onSearchClick: () -> Unit,
    onToggleTheme: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(195.dp)
    ) {
        // Safe vertical gradient (no Float.MAX_VALUE)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isDark) listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            MaterialTheme.colorScheme.background
                        ) else listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        )
        // Decorative blobs — solid color, no gradient
        Box(
            Modifier
                .size(180.dp)
                .offset(x = 230.dp, y = (-40).dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.08f else 0.05f))
        )
        Box(
            Modifier
                .size(100.dp)
                .offset(x = 290.dp, y = 50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.06f else 0.04f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Title row with theme toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FundPulse",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Discover. Invest. Grow.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Theme toggle icon button
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isDark) CardNavy else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    // Live NAV chip
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Live NAV",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) CardNavy else MaterialTheme.colorScheme.surface)
                    .border(1.dp, if (isDark) CardNavyLight else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Search mutual funds...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Category content ──────────────────────────────────────────────────────────
@Composable
private fun CategoryContent(
    state: CategoryState,
    onFundClick: (Int) -> Unit,
    onRetry: () -> Unit
) {
    when {
        state.isLoading -> {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) { ShimmerBox(Modifier.weight(1f).height(140.dp), RoundedCornerShape(18.dp)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) { ShimmerBox(Modifier.weight(1f).height(140.dp), RoundedCornerShape(18.dp)) }
                }
            }
        }
        state.error != null -> ErrorView(message = state.error, onRetry = onRetry, modifier = Modifier.padding(horizontal = 20.dp))
        state.funds.isEmpty() -> Box(Modifier.fillMaxWidth().height(100.dp), Alignment.Center) {
            Text("No funds available", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> {
            val rows = state.funds.chunked(2)
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowFunds ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowFunds.forEach { fund ->
                            FundGridCard(fund = fund, onClick = { onFundClick(fund.schemeCode) }, modifier = Modifier.weight(1f))
                        }
                        if (rowFunds.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}