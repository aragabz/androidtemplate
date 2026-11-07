package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.ui.screens.EmptyScreen
import com.aragabz.androidtemplate.feature.home.R
import kotlinx.coroutines.launch

private enum class InboxTab(
    @StringRes val labelRes: Int,
    val filter: (Notification) -> Boolean,
) {
    All(R.string.tabs_all, { !it.isArchived }),
    Unread(R.string.tabs_unread, { !it.isRead && !it.isArchived }),
    Archived(R.string.tabs_archived, { it.isArchived }),
}

private val UnreadDotSize = 8.dp

/**
 * Tabs synced with a swipeable [HorizontalPager]: tapping a tab scrolls the pager, swiping moves the indicator.
 */
@Composable
internal fun TabsDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { InboxTab.entries.size }
    val scope = rememberCoroutineScope()

    DemoScaffold(title = stringResource(R.string.demo_tabs_title), onBack = onBack, modifier = modifier) {
        Column {
            PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                InboxTab.entries.forEachIndexed { index, tab ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val tab = InboxTab.entries[page]
                NotificationList(sampleNotifications.filter(tab.filter))
            }
        }
    }
}

@Composable
private fun NotificationList(notifications: List<Notification>) {
    if (notifications.isEmpty()) {
        EmptyScreen(message = stringResource(R.string.tabs_empty))
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(notifications, key = { it.title }) { notification ->
            ListItem(
                headlineContent = {
                    Text(
                        text = notification.title,
                        fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.SemiBold,
                    )
                },
                supportingContent = { Text(notification.body) },
                trailingContent = {
                    if (!notification.isRead) {
                        Box(
                            Modifier
                                .size(UnreadDotSize)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                        )
                    }
                },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@PreviewLightDark
@Composable
private fun TabsDemoScreenPreview() {
    AppTheme {
        TabsDemoScreen(onBack = {})
    }
}
