package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Category
import com.example.data.Game
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.GlowingGameCard
import com.example.ui.theme.BadgeHotOrange
import com.example.ui.theme.BadgeNewCyan
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltEmeraldBright
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextMuted
import com.example.ui.theme.VoltTextPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamesScreen(
    games: List<Game>,
    categories: List<Category>,
    favoriteIds: Set<String>,
    selectedCategoryId: String,
    selectedStatusFilter: String,
    searchQuery: String,
    onSelectCategory: (String) -> Unit,
    onSelectStatus: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onGameClick: (String) -> Unit,
    onToggleFavorite: (Game, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statuses = listOf("ALL", "LIVE", "UPDATED", "FEATURED")

    val filteredGames = remember(games, selectedCategoryId, selectedStatusFilter, searchQuery) {
        games.filter { game ->
            val matchCat = selectedCategoryId == "all" || game.categoryId == selectedCategoryId
            val matchStatus = selectedStatusFilter == "ALL" || game.status == selectedStatusFilter
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                game.title.contains(q, ignoreCase = true) ||
                game.developer.contains(q, ignoreCase = true) ||
                game.categoryName.contains(q, ignoreCase = true)
            matchCat && matchStatus && matchQuery
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 620.dp -> 3
            else -> 2
        }
        val rows = remember(filteredGames, columnCount) { filteredGames.chunked(columnCount) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "games_header") {
                Text(
                    text = "EXPLORE GAMES",
                    style = MaterialTheme.typography.headlineMedium,
                    color = VoltNavy,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            item(key = "games_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search by title, studio, genre...", color = VoltTextMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = VoltEmerald) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = VoltEmerald,
                        unfocusedBorderColor = VoltBorderSoft,
                        focusedTextColor = VoltTextPrimary,
                        unfocusedTextColor = VoltTextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("games_search_input"),
                )
            }

            item(key = "status_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    statuses.forEach { status ->
                        val count = if (status == "ALL") games.size else games.count { it.status == status }
                        CategoryFilterChip(
                            label = status,
                            count = count,
                            selected = selectedStatusFilter == status,
                            dotColor = if (status == "LIVE") VoltEmeraldBright else BadgeHotOrange,
                            onClick = { onSelectStatus(status) },
                        )
                    }
                }
            }

            item(key = "cat_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CategoryFilterChip(
                        label = "ALL GENRES",
                        count = games.size,
                        selected = selectedCategoryId == "all",
                        dotColor = BadgeNewCyan,
                        onClick = { onSelectCategory("all") },
                    )
                    categories.forEach { cat ->
                        CategoryFilterChip(
                            label = cat.name,
                            count = games.count { it.categoryId == cat.id },
                            selected = selectedCategoryId == cat.id,
                            dotColor = VoltEmerald,
                            onClick = { onSelectCategory(cat.id) },
                        )
                    }
                }
            }

            if (rows.isEmpty()) {
                item(key = "games_empty") {
                    EmptyGamesCard("No official titles matched your selected filters.")
                }
            } else {
                items(rows.size, key = { idx -> "games_row_$idx" }) { idx ->
                    val rowItems = rows[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { game ->
                            val isFav = favoriteIds.contains(game.id)
                            GlowingGameCard(
                                game = game,
                                isFavorite = isFav,
                                onDetailsClick = { onGameClick(game.id) },
                                onToggleFavorite = { onToggleFavorite(game, isFav) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columnCount - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
