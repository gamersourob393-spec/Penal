package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.FavoriteGame
import com.example.data.Game
import com.example.ui.components.GlowingGameCard
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextPrimary
import com.example.ui.theme.VoltTextSecondary

@Composable
fun FavoritesScreen(
    games: List<Game>,
    favorites: List<FavoriteGame>,
    onGameClick: (String) -> Unit,
    onToggleFavorite: (Game, Boolean) -> Unit,
    onExploreGames: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val favoriteGames = remember(games, favorites) {
        val byId = games.associateBy { it.id }
        favorites.mapNotNull { fav ->
            byId[fav.gameId] ?: Game(
                id = fav.gameId,
                title = fav.title,
                developer = "Official Studio",
                categoryId = fav.categoryId,
                categoryName = fav.categoryId.uppercase(),
                artworkKey = fav.artworkKey,
                officialUrl = "https://play.google.com/store/games",
            )
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 620.dp -> 3
            else -> 2
        }
        val rows = remember(favoriteGames, columnCount) { favoriteGames.chunked(columnCount) }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "fav_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "SAVED FAVORITES",
                        style = MaterialTheme.typography.headlineMedium,
                        color = VoltNavy,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VoltEmerald.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "${favoriteGames.size} SAVED",
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            if (favoriteGames.isEmpty()) {
                item(key = "fav_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, VoltBorderSoft),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFEDF1)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFF4D6D),
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Text(
                                text = "No Favorites Yet",
                                style = MaterialTheme.typography.titleLarge,
                                color = VoltTextPrimary,
                            )
                            Text(
                                text = "Tap the heart icon on any game card to save it securely to your Cloud Firestore collection.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = VoltTextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = onExploreGames,
                                colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.testTag("favorites_explore_button"),
                            ) {
                                Text("BROWSE GAMES", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                items(rows.size, key = { idx -> "fav_row_$idx" }) { idx ->
                    val rowItems = rows[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { game ->
                            GlowingGameCard(
                                game = game,
                                isFavorite = true,
                                onDetailsClick = { onGameClick(game.id) },
                                onToggleFavorite = { onToggleFavorite(game, true) },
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
