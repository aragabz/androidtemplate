package com.aragabz.androidtemplate.feature.home.presentation.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R
import com.aragabz.androidtemplate.feature.home.presentation.demos.ScreenDemo
import com.aragabz.androidtemplate.feature.home.presentation.demos.ScreenDemoSection

private val IconTileSize = 40.dp

/**
 * Home tab: a gallery of screen patterns. Each entry opens a demo through [onOpenDemo]. It has no app bar,
 * so it keeps clear of the system bars itself; the side the app's bar or rail covers is already consumed.
 */
@Composable
fun HomeScreen(onOpenDemo: (ScreenDemo) -> Unit) {
    HomeScreenContent(onOpenDemo = onOpenDemo, modifier = Modifier.safeDrawingPadding())
}

@Composable
internal fun HomeScreenContent(
    onOpenDemo: (ScreenDemo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val sections = ScreenDemo.entries.groupBy { it.section }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = spacing.large),
    ) {
        item {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.displaySmall,
                modifier =
                    Modifier
                        .padding(start = spacing.medium, end = spacing.medium, top = spacing.large)
                        .semantics { heading() },
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small),
            )
        }
        ScreenDemoSection.entries.forEach { section ->
            val demos = sections[section].orEmpty()
            item(key = section.name) { SectionHeader(stringResource(section.titleRes)) }
            items(demos, key = { it.name }) { demo ->
                DemoRow(demo = demo, onClick = { onOpenDemo(demo) })
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val spacing = LocalSpacing.current
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            Modifier
                .padding(start = spacing.medium, end = spacing.medium, top = spacing.large, bottom = spacing.small)
                .semantics { heading() },
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun DemoRow(
    demo: ScreenDemo,
    onClick: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(stringResource(demo.titleRes)) },
        supportingContent = { Text(stringResource(demo.descriptionRes)) },
        leadingContent = {
            Box(
                modifier =
                    Modifier
                        .size(IconTileSize)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = demo.icon, contentDescription = null)
            }
        },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        modifier = Modifier.clickable(onClick = onClick),
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@PreviewLightDark
@Composable
private fun HomeScreenContentPreview() {
    AppTheme {
        HomeScreenContent(onOpenDemo = {})
    }
}
