package com.example.creatorlift.ui.insights

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.creatorlift.core.common.UiState
import com.example.creatorlift.domain.model.CreatorAnalytics
import com.example.creatorlift.ui.components.CreatorLiftCard
import com.example.creatorlift.ui.components.ErrorStateView
import com.example.creatorlift.ui.components.LoadingView
import com.example.creatorlift.ui.components.SectionHeader
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    uiState: UiState<CreatorAnalytics>,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Creator Insights") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is UiState.Loading -> LoadingView(
                message = "Loading creator insights...",
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Error -> ErrorStateView(
                message = uiState.message,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Empty -> Unit
            is UiState.Success -> {
                InsightsContent(
                    analytics = uiState.data,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun InsightsContent(
    analytics: CreatorAnalytics,
    modifier: Modifier = Modifier
) {
    val followerProducer = remember { CartesianChartModelProducer() }
    val reachProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(analytics.weeklyFollowerSeries) {
        if (analytics.weeklyFollowerSeries.isNotEmpty()) {
            followerProducer.runTransaction {
                lineSeries { series(analytics.weeklyFollowerSeries) }
            }
        }
    }

    LaunchedEffect(analytics.weeklyReachSeries) {
        if (analytics.weeklyReachSeries.isNotEmpty()) {
            reachProducer.runTransaction {
                columnSeries { series(analytics.weeklyReachSeries) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = if (analytics.isLiveConnectedData) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (analytics.isLiveConnectedData) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = analytics.sourceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (analytics.isLiveConnectedData) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile("Followers", analytics.followerCountLabel, Modifier.weight(1f))
            MetricTile("7-Day Reach", analytics.reachLabel, Modifier.weight(1f))
            MetricTile("Engagement", analytics.engagementRateLabel, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        SectionHeader(title = "Follower Growth (Last 7 Days)")
        Spacer(modifier = Modifier.height(8.dp))
        CreatorLiftCard {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(),
                    startAxis = VerticalAxis.rememberStart(),
                    bottomAxis = HorizontalAxis.rememberBottom()
                ),
                modelProducer = followerProducer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SectionHeader(title = "Daily Reach Breakdown")
        Spacer(modifier = Modifier.height(8.dp))
        CreatorLiftCard {
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberColumnCartesianLayer(),
                    startAxis = VerticalAxis.rememberStart(),
                    bottomAxis = HorizontalAxis.rememberBottom()
                ),
                modelProducer = reachProducer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
        }

        if (analytics.topContent.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Top Performing Content")
            Spacer(modifier = Modifier.height(8.dp))
            analytics.topContent.forEach { item ->
                CreatorLiftCard {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.format,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.viewsLabel} • ${item.engagementRate}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    CreatorLiftCard(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
