package com.aragabz.androidtemplate.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.designsystem.R

enum class AppButtonVariant {
    PRIMARY,
    SECONDARY,
    GHOST,
    DESTRUCTIVE,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.PRIMARY,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    val loadingStateDescription = stringResource(R.string.button_loading_state)
    val accessibilityModifier =
        modifier.semantics {
            if (isLoading) {
                stateDescription = loadingStateDescription
            }
        }

    when (variant) {
        AppButtonVariant.PRIMARY ->
            Button(
                onClick = onClick,
                modifier = accessibilityModifier,
                enabled = enabled && !isLoading,
                contentPadding = contentPadding,
                shape = MaterialTheme.shapes.small,
            ) {
                ButtonContent(text, isLoading, leadingIcon)
            }
        AppButtonVariant.SECONDARY ->
            OutlinedButton(
                onClick = onClick,
                modifier = accessibilityModifier,
                enabled = enabled && !isLoading,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                border =
                    BorderStroke(
                        width = 1.dp,
                        color =
                            if (enabled && !isLoading) {
                                MaterialTheme.colorScheme.outline
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                    ),
                contentPadding = contentPadding,
                shape = MaterialTheme.shapes.small,
            ) {
                ButtonContent(text, isLoading, leadingIcon)
            }
        AppButtonVariant.GHOST ->
            TextButton(
                onClick = onClick,
                modifier = accessibilityModifier,
                enabled = enabled && !isLoading,
                contentPadding = contentPadding,
                shape = MaterialTheme.shapes.small,
            ) {
                ButtonContent(text, isLoading, leadingIcon)
            }
        AppButtonVariant.DESTRUCTIVE ->
            Button(
                onClick = onClick,
                modifier = accessibilityModifier,
                enabled = enabled && !isLoading,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                contentPadding = contentPadding,
                shape = MaterialTheme.shapes.small,
            ) {
                ButtonContent(text, isLoading, leadingIcon)
            }
    }
}

@Composable
private fun ButtonContent(
    text: String,
    isLoading: Boolean,
    leadingIcon: ImageVector?,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = LocalContentColor.current,
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
