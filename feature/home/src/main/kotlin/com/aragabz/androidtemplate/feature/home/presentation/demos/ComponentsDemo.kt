package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.aragabz.androidtemplate.core.designsystem.components.AppButton
import com.aragabz.androidtemplate.core.designsystem.components.AppButtonVariant
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R

private const val SAMPLE_PROGRESS = 0.6f
private const val RADIO_OPTIONS = 3

/**
 * Reference sheet of the design system's building blocks in their monochrome style.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ComponentsDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    var filterSelected by rememberSaveable { mutableStateOf(true) }
    var switchOn by rememberSaveable { mutableStateOf(true) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var radio by rememberSaveable { mutableIntStateOf(0) }
    var slider by rememberSaveable { mutableFloatStateOf(SAMPLE_PROGRESS) }

    DemoScaffold(title = stringResource(R.string.demo_components_title), onBack = onBack, modifier = modifier) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Section(stringResource(R.string.components_buttons)) {
                AppButton(
                    text = stringResource(R.string.home_button_primary),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )
                AppButton(
                    text = stringResource(R.string.home_button_secondary),
                    onClick = {},
                    variant = AppButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppButton(
                    text = stringResource(R.string.home_button_ghost),
                    onClick = {},
                    variant = AppButtonVariant.GHOST,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppButton(
                    text = stringResource(R.string.home_button_destructive),
                    onClick = {},
                    variant = AppButtonVariant.DESTRUCTIVE,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppButton(
                    text = stringResource(R.string.home_button_loading),
                    onClick = {},
                    isLoading = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Section(stringResource(R.string.components_chips)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                    FilterChip(
                        selected = filterSelected,
                        onClick = { filterSelected = !filterSelected },
                        label = { Text(stringResource(R.string.components_chip_filter)) },
                        leadingIcon =
                            if (filterSelected) {
                                { Icon(Icons.Default.Check, contentDescription = null) }
                            } else {
                                null
                            },
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(stringResource(R.string.components_chip_assist)) },
                        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                    )
                    InputChip(
                        selected = false,
                        onClick = {},
                        label = { Text(stringResource(R.string.components_chip_input)) },
                    )
                }
            }

            Section(stringResource(R.string.components_selection)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = switchOn, onCheckedChange = { switchOn = it })
                    Checkbox(checked = checked, onCheckedChange = { checked = it })
                    repeat(RADIO_OPTIONS) { index ->
                        RadioButton(selected = radio == index, onClick = { radio = index })
                    }
                }
                Slider(value = slider, onValueChange = { slider = it })
            }

            Section(stringResource(R.string.components_progress)) {
                LinearProgressIndicator(progress = { slider }, modifier = Modifier.fillMaxWidth())
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                    CircularProgressIndicator(progress = { slider })
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    val spacing = LocalSpacing.current
    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
        HorizontalDivider(
            modifier = Modifier.padding(top = spacing.small),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun ComponentsDemoScreenPreview() {
    AppTheme {
        ComponentsDemoScreen(onBack = {})
    }
}
