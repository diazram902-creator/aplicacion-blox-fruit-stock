package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BloxFruit
import com.example.data.model.FruitRarity
import com.example.data.model.UserPreferences
import com.example.i18n.AppStrings
import com.example.ui.CatalogFilterState
import com.example.ui.FruitSortOption
import com.example.ui.components.FruitCard
import com.example.ui.components.rarityColor
import com.example.ui.theme.AbyssalBorder
import com.example.ui.theme.AbyssalCard
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OceanCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TreasureGold

@Composable
fun AllFruitsScreen(
    fruits: List<BloxFruit>,
    totalCatalogCount: Int = fruits.size,
    filterState: CatalogFilterState,
    prefs: UserPreferences,
    strings: AppStrings,
    onQueryChange: (String) -> Unit,
    onRaritySelect: (FruitRarity?) -> Unit,
    onTypeSelect: (String?) -> Unit = {},
    onMaxPriceSelect: (Long?) -> Unit,
    onOnlyAvailableChange: (Boolean) -> Unit,
    onSortChange: (FruitSortOption) -> Unit,
    onResetFilters: () -> Unit = {},
    onSelectFruit: (BloxFruit) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleAlert: (String) -> Unit
) {
    val favoriteSet = prefs.favoriteFruits.map { it.lowercase() }.toSet()
    val alertSet = prefs.alertFruits.map { it.lowercase() }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("all_fruits_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = filterState.query,
                onValueChange = onQueryChange,
                placeholder = { Text(strings.searchPlaceholder, color = TextSecondary) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TreasureGold)
                },
                trailingIcon = {
                    if (filterState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TreasureGold,
                    unfocusedBorderColor = AbyssalBorder,
                    focusedContainerColor = AbyssalCard,
                    unfocusedContainerColor = AbyssalCard
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fruit_search_input")
            )

            // Rarity Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterState.selectedRarity == null,
                        onClick = { onRaritySelect(null) },
                        label = { Text(strings.allRarities) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TreasureGold,
                            selectedLabelColor = ObsidianBg,
                            containerColor = AbyssalCard
                        )
                    )
                }
                items(FruitRarity.entries) { rarity ->
                    val rColor = rarityColor(rarity)
                    FilterChip(
                        selected = filterState.selectedRarity == rarity,
                        onClick = {
                            onRaritySelect(if (filterState.selectedRarity == rarity) null else rarity)
                        },
                        label = { Text(rarity.label(strings.isSpanish)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = rColor,
                            selectedLabelColor = ObsidianBg,
                            containerColor = AbyssalCard
                        )
                    )
                }
            }

            // Type Filter Chips (Natural / Elemental / Beast)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val typeOptions = listOf(
                    null to strings.allTypes,
                    "Natural" to "Natural",
                    "Elemental" to "Elemental",
                    "Beast" to "Beast"
                )
                items(typeOptions) { (typeVal, label) ->
                    FilterChip(
                        selected = filterState.selectedType?.equals(typeVal, ignoreCase = true) == true ||
                            (typeVal == null && filterState.selectedType == null),
                        onClick = { onTypeSelect(typeVal) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TreasureGold.copy(alpha = 0.24f),
                            selectedLabelColor = TreasureGold,
                            containerColor = AbyssalCard
                        )
                    )
                }
            }

            // Price & Sort Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val priceTiers = listOf(
                    null to (if (strings.isSpanish) "Cualquier precio" else "Any price"),
                    500_000L to "≤ $500K",
                    1_500_000L to "≤ $1.5M",
                    3_000_000L to "≤ $3M"
                )
                items(priceTiers) { (limit, label) ->
                    FilterChip(
                        selected = filterState.maxPriceBeli == limit,
                        onClick = { onMaxPriceSelect(limit) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OceanCyan,
                            selectedLabelColor = ObsidianBg,
                            containerColor = AbyssalCard
                        )
                    )
                }
            }

            // Sort options & Available only toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val sorts = listOf(
                        FruitSortOption.RARITY_DESC to strings.sortByRarity,
                        FruitSortOption.PRICE_DESC to strings.sortByPriceDesc,
                        FruitSortOption.PRICE_ASC to strings.sortByPriceAsc,
                        FruitSortOption.NAME_ASC to strings.sortByName
                    )
                    items(sorts) { (opt, label) ->
                        FilterChip(
                            selected = filterState.sortOption == opt,
                            onClick = { onSortChange(opt) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MysticViolet,
                                selectedLabelColor = Color.White,
                                containerColor = AbyssalCard
                            )
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = strings.onlyAvailable,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Switch(
                        checked = filterState.onlyAvailable,
                        onCheckedChange = onOnlyAvailableChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBg,
                            checkedTrackColor = TreasureGold
                        ),
                        modifier = Modifier.testTag("only_available_switch")
                    )
                }
            }

            val hasActiveFilters = filterState.query.isNotBlank() ||
                filterState.selectedRarity != null ||
                filterState.selectedType != null ||
                filterState.maxPriceBeli != null ||
                filterState.onlyAvailable
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (strings.isSpanish) {
                        "Mostrando ${fruits.size} de $totalCatalogCount frutas"
                    } else {
                        "Showing ${fruits.size} of $totalCatalogCount fruits"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                if (hasActiveFilters) {
                    TextButton(onClick = onResetFilters) {
                        Text(strings.clearFilters, color = TreasureGold)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (fruits.isEmpty()) {
                item {
                    Text(
                        text = if (strings.isSpanish) {
                            "Ninguna fruta coincide con los filtros actuales."
                        } else {
                            "No fruits match your active filters."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            } else {
                items(fruits, key = { "catalog_${it.id}" }) { fruit ->
                    FruitCard(
                        fruit = fruit,
                        isFavorite = fruit.name.lowercase() in favoriteSet,
                        isAlertActive = fruit.name.lowercase() in alertSet,
                        strings = strings,
                        onToggleFavorite = { onToggleFavorite(fruit.name) },
                        onToggleAlert = { onToggleAlert(fruit.name) },
                        onClick = { onSelectFruit(fruit) }
                    )
                }
            }
        }
    }
}
