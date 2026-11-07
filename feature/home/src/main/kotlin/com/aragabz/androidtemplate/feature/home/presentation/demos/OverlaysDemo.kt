package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.aragabz.androidtemplate.core.designsystem.components.AppButton
import com.aragabz.androidtemplate.core.designsystem.components.AppButtonVariant
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R
import kotlinx.coroutines.launch

/**
 * Transient surfaces: a confirmation dialog, a modal bottom sheet and a snackbar with an action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OverlaysDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarMessage = stringResource(R.string.overlays_snackbar_message)
    val snackbarAction = stringResource(R.string.overlays_snackbar_action)
    val undoneMessage = stringResource(R.string.overlays_snackbar_undone)

    DemoScaffold(
        title = stringResource(R.string.demo_overlays_title),
        onBack = onBack,
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            AppButton(
                text = stringResource(R.string.overlays_show_dialog),
                onClick = { showDialog = true },
                variant = AppButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
            )
            AppButton(
                text = stringResource(R.string.overlays_show_sheet),
                onClick = { showSheet = true },
                variant = AppButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
            )
            AppButton(
                text = stringResource(R.string.overlays_show_snackbar),
                onClick = {
                    scope.launch {
                        val result =
                            snackbarHostState.showSnackbar(
                                message = snackbarMessage,
                                actionLabel = snackbarAction,
                                duration = SnackbarDuration.Short,
                            )
                        if (result == SnackbarResult.ActionPerformed) snackbarHostState.showSnackbar(undoneMessage)
                    }
                },
                variant = AppButtonVariant.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(stringResource(R.string.overlays_dialog_title)) },
            text = { Text(stringResource(R.string.overlays_dialog_body)) },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.overlays_dialog_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(stringResource(R.string.overlays_dialog_dismiss)) }
            },
            shape = MaterialTheme.shapes.large,
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Text(
                text = stringResource(R.string.overlays_sheet_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = spacing.medium),
            )
            listOf(
                Icons.Outlined.Link to R.string.overlays_sheet_copy_link,
                Icons.Outlined.Email to R.string.overlays_sheet_email,
                Icons.AutoMirrored.Outlined.Message to R.string.overlays_sheet_messages,
            ).forEach { (icon, labelRes) ->
                ListItem(
                    headlineContent = { Text(stringResource(labelRes)) },
                    leadingContent = { Icon(icon, contentDescription = null) },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.padding(bottom = spacing.extraSmall),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun OverlaysDemoScreenPreview() {
    AppTheme {
        OverlaysDemoScreen(onBack = {})
    }
}
