package com.aragabz.androidtemplate.feature.home.presentation.demos

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.aragabz.androidtemplate.core.designsystem.components.AppButton
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R
import kotlinx.coroutines.launch

private enum class Plan(
    @StringRes val labelRes: Int,
) {
    Free(R.string.form_plan_free),
    Pro(R.string.form_plan_pro),
    Team(R.string.form_plan_team),
}

/**
 * Sign-up style form: fields validate once the user has tried to submit, the submit button stays
 * disabled until the terms are accepted, and success is reported in a snackbar.
 *
 * Validation lives in the composable here only to keep the demo self-contained; in a feature it
 * belongs in the ViewModel (see `AddTodoViewModel`).
 */
@Composable
internal fun FormDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val successMessage = stringResource(R.string.form_success)

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var plan by rememberSaveable { mutableStateOf(Plan.Free) }
    var updates by rememberSaveable { mutableStateOf(true) }
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val nameError = showErrors && name.isBlank()
    val emailError = showErrors && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    DemoScaffold(
        title = stringResource(R.string.demo_form_title),
        onBack = onBack,
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.form_name)) },
                isError = nameError,
                supportingText = { if (nameError) Text(stringResource(R.string.form_name_error)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.form_email)) },
                isError = emailError,
                supportingText = { if (emailError) Text(stringResource(R.string.form_email_error)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(R.string.form_plan), style = MaterialTheme.typography.titleSmall)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                Plan.entries.forEachIndexed { index, entry ->
                    SegmentedButton(
                        selected = plan == entry,
                        onClick = { plan = entry },
                        shape = SegmentedButtonDefaults.itemShape(index, Plan.entries.size),
                        label = { Text(stringResource(entry.labelRes)) },
                    )
                }
            }

            LabeledToggle(
                label = stringResource(R.string.form_updates),
                checked = updates,
                onCheckedChange = { updates = it },
                role = Role.Switch,
            ) { Switch(checked = updates, onCheckedChange = null) }

            LabeledToggle(
                label = stringResource(R.string.form_terms),
                checked = acceptedTerms,
                onCheckedChange = { acceptedTerms = it },
                role = Role.Checkbox,
            ) { Checkbox(checked = acceptedTerms, onCheckedChange = null) }

            AppButton(
                text = stringResource(R.string.form_submit),
                enabled = acceptedTerms,
                onClick = {
                    showErrors = true
                    val valid = name.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                    if (valid) scope.launch { snackbarHostState.showSnackbar(successMessage) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** A row whose whole area toggles [control]; the control itself passes a null callback. */
@Composable
private fun LabeledToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    role: Role,
    control: @Composable () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .toggleable(value = checked, onValueChange = onCheckedChange, role = role),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        control()
    }
}

@PreviewLightDark
@Composable
private fun FormDemoScreenPreview() {
    AppTheme {
        FormDemoScreen(onBack = {})
    }
}
