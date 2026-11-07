package com.aragabz.androidtemplate.feature.home.presentation.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.aragabz.androidtemplate.core.designsystem.components.AppCard
import com.aragabz.androidtemplate.core.designsystem.theme.AppTheme
import com.aragabz.androidtemplate.core.designsystem.theme.LocalSpacing
import com.aragabz.androidtemplate.feature.home.R
import java.text.NumberFormat
import java.util.Currency

private val MinCellWidth = 160.dp

/**
 * Catalog grid: adapts its column count to the window width ([GridCells.Adaptive]).
 */
@Composable
internal fun GridDemoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalSpacing.current
    val favorites = remember { mutableStateListOf<String>() }
    val locale = LocalLocale.current.platformLocale
    val priceFormat =
        remember(locale) {
            NumberFormat.getCurrencyInstance(locale).apply { currency = Currency.getInstance("USD") }
        }

    DemoScaffold(title = stringResource(R.string.demo_grid_title), onBack = onBack, modifier = modifier) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(MinCellWidth),
            contentPadding = PaddingValues(spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            items(sampleProducts, key = { it.name }) { product ->
                val isFavorite = product.name in favorites
                ProductCard(
                    product = product,
                    price = priceFormat.format(product.price),
                    isFavorite = isFavorite,
                    onFavoriteChange = { if (it) favorites += product.name else favorites -= product.name },
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    price: String,
    isFavorite: Boolean,
    onFavoriteChange: (Boolean) -> Unit,
) {
    val spacing = LocalSpacing.current
    AppCard(onClick = {}) {
        Box {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                )
            }
            IconToggleButton(
                checked = isFavorite,
                onCheckedChange = onFavoriteChange,
                modifier = Modifier.align(Alignment.TopEnd),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.grid_favorite),
                )
            }
        }
        Column(modifier = Modifier.padding(spacing.small + spacing.extraSmall)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = price,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun GridDemoScreenPreview() {
    AppTheme {
        GridDemoScreen(onBack = {})
    }
}
