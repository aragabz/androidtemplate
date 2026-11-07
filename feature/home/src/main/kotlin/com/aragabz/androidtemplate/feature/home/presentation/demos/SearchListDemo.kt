package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.core.ui.screens.EmptyScreen
import com.aragabz.androidtemplate.feature.home.R

private val AvatarSize = 40.dp

/**
 * Searchable, filterable list grouped by initial letter with sticky-free section headers.
 */
@Composable
internal fun SearchListDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    var query by rememberSaveable { mutableStateOf("") }
    var team by rememberSaveable { mutableStateOf<Team?>(null) }
    val results =
        remember(query, team) {
            samplePeople.filter { person ->
                (team == null || person.team == team) &&
                    (query.isBlank() || person.name.contains(query.trim(), ignoreCase = true))
            }
        }

    DemoScaffold(title = stringResource(R.string.demo_list_title), onBack = onBack, modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.medium),
                placeholder = { Text(stringResource(R.string.list_search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.list_clear_search))
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.medium, vertical = spacing.small),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                item {
                    FilterChip(
                        selected = team == null,
                        onClick = { team = null },
                        label = { Text(stringResource(R.string.list_filter_all)) },
                    )
                }
                items(Team.entries) { entry ->
                    FilterChip(
                        selected = team == entry,
                        onClick = { team = if (team == entry) null else entry },
                        label = { Text(stringResource(entry.labelRes)) },
                    )
                }
            }
            if (results.isEmpty()) {
                EmptyScreen(
                    message = stringResource(R.string.list_no_results_title),
                    subtitle = stringResource(R.string.list_no_results_subtitle),
                )
            } else {
                PeopleList(results)
            }
        }
    }
}

@Composable
private fun PeopleList(people: List<Person>) {
    val spacing = LocalSpacing.current
    val groups = people.groupBy { it.name.first().uppercaseChar() }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        groups.forEach { (initial, members) ->
            item(key = "header-$initial") {
                Text(
                    text = initial.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small),
                )
            }
            items(members, key = { it.name }) { person ->
                ListItem(
                    headlineContent = { Text(person.name) },
                    supportingContent = { Text(person.role) },
                    leadingContent = { Avatar(person.name) },
                    trailingContent = {
                        Text(
                            text = stringResource(person.team.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = spacing.medium),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}

@Composable
internal fun Avatar(
    name: String,
    modifier: Modifier = Modifier,
) {
    val initials = name
        .split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")
    Box(
        modifier =
            modifier
                .size(AvatarSize)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
    }
}

@PreviewLightDark
@Composable
private fun SearchListDemoScreenPreview() {
    AppTheme {
        SearchListDemoScreen(onBack = {})
    }
}
