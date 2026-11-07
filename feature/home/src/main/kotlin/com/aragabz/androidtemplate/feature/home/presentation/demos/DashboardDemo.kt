package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.designsystem.components.AppCard
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R
import java.time.DayOfWeek
import java.time.format.TextStyle

private data class Stat(
    @StringRes val labelRes: Int,
    val value: String,
)

private val stats =
    listOf(
        Stat(R.string.dashboard_stat_tasks, "24"),
        Stat(R.string.dashboard_stat_focus, "18.5h"),
        Stat(R.string.dashboard_stat_streak, "6"),
        Stat(R.string.dashboard_stat_projects, "4"),
    )

private val ChartHeight = 140.dp
private const val BAR_WIDTH_FRACTION = 0.5f

/**
 * Overview screen: a greeting, a 2x2 grid of stat tiles, a bar chart and a recent-activity list.
 */
@Composable
internal fun DashboardDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    DemoScaffold(title = stringResource(R.string.demo_dashboard_title), onBack = onBack, modifier = modifier) {
        LazyColumn(
            contentPadding = PaddingValues(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            item {
                Text(stringResource(R.string.dashboard_greeting), style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = stringResource(R.string.dashboard_overview),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(stats.chunked(2)) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    row.forEach { stat -> StatTile(stat, Modifier.weight(1f)) }
                }
            }
            item { ActivityChart(values = sampleWeeklyActivity) }
            item {
                Text(
                    text = stringResource(R.string.dashboard_recent),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = spacing.small),
                )
            }
            items(sampleActivity) { activity ->
                ListItem(
                    headlineContent = { Text(activity.title) },
                    trailingContent = { Text(activity.time, style = MaterialTheme.typography.labelMedium) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun StatTile(
    stat: Stat,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(spacing.medium)) {
            Text(stat.value, style = MaterialTheme.typography.headlineLarge)
            Text(
                text = stringResource(stat.labelRes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ActivityChart(values: List<Int>) {
    val spacing = LocalSpacing.current
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val max = values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val locale = LocalLocale.current.platformLocale
    val chartDescription = stringResource(R.string.dashboard_chart_description, values.sum())

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(spacing.medium)) {
            Text(stringResource(R.string.dashboard_chart_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(spacing.medium))
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(ChartHeight)
                        .semantics { contentDescription = chartDescription },
            ) {
                val slot = size.width / values.size
                val barWidth = slot * BAR_WIDTH_FRACTION
                val radius = CornerRadius(barWidth / 2, barWidth / 2)
                values.forEachIndexed { index, value ->
                    val left = slot * index + (slot - barWidth) / 2
                    drawRoundRect(trackColor, Offset(left, 0f), Size(barWidth, size.height), radius)
                    val barHeight = size.height * value / max
                    drawRoundRect(barColor, Offset(left, size.height - barHeight), Size(barWidth, barHeight), radius)
                }
            }
            Spacer(Modifier.height(spacing.small))
            Row {
                DayOfWeek.entries.forEach { day ->
                    Text(
                        text = day.getDisplayName(TextStyle.NARROW, locale),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DashboardDemoScreenPreview() {
    AppTheme {
        DashboardDemoScreen(onBack = {})
    }
}
