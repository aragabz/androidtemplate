package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.aragabz.androidtemplate.core.designsystem.components.AppButton
import com.aragabz.androidtemplate.core.designsystem.components.AppButtonVariant
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R

private const val HERO_ASPECT_RATIO = 16f / 9f

/**
 * Long-form detail: a large top app bar that collapses on scroll, a hero image, metadata and body,
 * with a persistent bottom action bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var isSaved by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(SAMPLE_ARTICLE_TITLE, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { DemoBackButton(onBack) },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            DetailActions(isSaved = isSaved, onToggleSaved = { isSaved = !isSaved })
        },
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            item {
                Box(
                    modifier =
                        Modifier
                            .padding(horizontal = spacing.medium)
                            .fillMaxWidth()
                            .aspectRatio(HERO_ASPECT_RATIO)
                            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                }
            }
            item {
                Row(
                    modifier = Modifier.padding(spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(SAMPLE_ARTICLE_AUTHOR)
                    Spacer(Modifier.width(spacing.small + spacing.extraSmall))
                    Text(
                        text = SAMPLE_ARTICLE_AUTHOR,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.detail_read_time, SAMPLE_ARTICLE_READ_MINUTES),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = spacing.medium),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
            items(sampleArticleParagraphs) { paragraph ->
                Text(
                    text = paragraph,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = spacing.medium, end = spacing.medium, top = spacing.medium),
                )
            }
            item { Spacer(Modifier.padding(spacing.medium)) }
        }
    }
}

@Composable
private fun DetailActions(
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
) {
    val spacing = LocalSpacing.current
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                AppButton(
                    text = stringResource(if (isSaved) R.string.detail_saved else R.string.detail_save),
                    onClick = onToggleSaved,
                    variant = AppButtonVariant.SECONDARY,
                    leadingIcon = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    text = stringResource(R.string.detail_share),
                    onClick = {},
                    leadingIcon = Icons.Outlined.Share,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DetailDemoScreenPreview() {
    AppTheme {
        DetailDemoScreen(onBack = {})
    }
}
