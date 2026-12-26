package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Banner
import com.example.data.Category
import com.example.data.Game
import com.example.ui.components.ArtworkImage
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.GlowingGameCard
import com.example.ui.theme.BadgeHotOrange
import com.example.ui.theme.BadgeNewCyan
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltEmeraldBright
import com.example.ui.theme.VoltEmeraldDark
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextMuted
import com.example.ui.theme.VoltTextPrimary
import com.example.ui.theme.VoltTextSecondary
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    banners: List<Banner>,
    categories: List<Category>,
    games: List<Game>,
    favoriteIds: Set<String>,
    selectedCategoryId: String,
    searchQuery: String,
    isShowingStarterPreview: Boolean,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onGameClick: (String) -> Unit,
    onBannerClick: (Banner) -> Unit,
    onToggleFavorite: (Game, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryCounts = remember(games, categories) {
        val map = mutableMapOf<String, Int>()
        games.forEach { g ->
            map[g.categoryId] = (map[g.categoryId] ?: 0) + 1
        }
        map
    }

    val filteredGames = remember(games, selectedCategoryId, searchQuery) {
        games.filter { game ->
            val matchesCat = selectedCategoryId == "all" || game.categoryId == selectedCategoryId
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                game.title.contains(q, ignoreCase = true) ||
                game.developer.contains(q, ignoreCase = true) ||
                game.categoryName.contains(q, ignoreCase = true)
            matchesCat && matchesSearch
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
            contentPadding = PaddingValues(top = 6.dp, bottom = 112.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Auto-advancing swipeable promotional banner slider
            if (banners.isNotEmpty()) {
                item(key = "hero_slider") {
                    PromoBannerSlider(
                        banners = banners,
                        onBannerClick = onBannerClick,
                    )
                }
            }

            // Starter preview indicator only when Firestore catalog is empty
            if (isShowingStarterPreview) {
                item(key = "preview_notice") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFE7F6EE),
                        border = BorderStroke(1.dp, VoltEmerald.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = VoltEmeraldDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Showing curated starter catalog. Admins can publish or customize entries in Account > Admin Dashboard.",
                                style = MaterialTheme.typography.bodySmall,
                                color = VoltEmeraldDark,
                            )
                        }
                    }
                }
            }

            // Search bar
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            "Search official games, genres, studios...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VoltTextMuted,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = VoltEmerald,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(26.dp),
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
                        .testTag("home_search_input"),
                )
            }

            // Wrapping horizontal category filter pills with item counts (matches reference screenshot!)
            item(key = "category_chips") {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CategoryFilterChip(
                        label = "ALL",
                        count = games.size,
                        selected = selectedCategoryId == "all",
                        dotColor = VoltEmeraldBright,
                        onClick = { onSelectCategory("all") },
                    )
                    categories.forEach { cat ->
                        val dotColor = when (cat.accentKey.lowercase()) {
                            "cyan" -> BadgeNewCyan
                            "orange", "amber" -> BadgeHotOrange
                            "indigo" -> Color(0xFF536DFE)
                            else -> VoltEmerald
                        }
                        CategoryFilterChip(
                            label = cat.name,
                            count = categoryCounts[cat.id] ?: 0,
                            selected = selectedCategoryId == cat.id,
                            dotColor = dotColor,
                            onClick = { onSelectCategory(cat.id) },
                        )
                    }
                }
            }

            // Section header
            item(key = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = VoltEmerald,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (selectedCategoryId == "all") "OFFICIAL RELEASES" else {
                                categories.firstOrNull { it.id == selectedCategoryId }?.name ?: "GAMES"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = VoltNavy,
                        )
                    }
                    Text(
                        text = "${filteredGames.size} TITLES",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltTextSecondary,
                    )
                }
            }

            // Responsive game card grid
            if (rows.isEmpty()) {
                item(key = "empty_state") {
                    EmptyGamesCard(
                        message = "No games match your current filter. Try another category or search term.",
                    )
                }
            } else {
                items(
                    count = rows.size,
                    key = { index -> "row_${rows[index].joinToString("_") { it.id }}" },
                ) { rowIndex ->
                    val rowGames = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowGames.forEach { game ->
                            val isFav = favoriteIds.contains(game.id)
                            GlowingGameCard(
                                game = game,
                                isFavorite = isFav,
                                onDetailsClick = { onGameClick(game.id) },
                                onToggleFavorite = { onToggleFavorite(game, isFav) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columnCount - rowGames.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PromoBannerSlider(
    banners: List<Banner>,
    onBannerClick: (Banner) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4500L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("promo_banner_pager"),
        ) { page ->
            val banner = banners[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = VoltNavy.copy(alpha = 0.25f),
                        spotColor = VoltEmerald.copy(alpha = 0.22f),
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(listOf(VoltEmeraldBright, BadgeNewCyan))
                    )
                    .padding(1.5.dp)
                    .clip(RoundedCornerShape(20.5.dp))
                    .aspectRatio(16f / 9f)
                    .clickable { onBannerClick(banner) }
                    .testTag("banner_slide_${banner.id}"),
            ) {
                ArtworkImage(
                    artworkKey = banner.artworkKey,
                    contentDescription = banner.title,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD9061828), Color(0x66061828), Color.Transparent)
                            )
                        ),
                )
                // Top-left live pill badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = VoltEmerald,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                        )
                        Text(
                            text = banner.badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }

                // Bottom content overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.76f)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = banner.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = banner.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD8E8F4),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Bottom-right CTA pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE5253F),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = banner.ctaLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Indicator dots (pill for active, circle for inactive, matching reference screenshot)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(banners.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 22.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (active) VoltNavy else Color(0xFFCAD6E2)),
                )
            }
        }
    }
}

@Composable
fun EmptyGamesCard(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, VoltBorderSoft),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE7F6EE)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.SportsEsports,
                    contentDescription = null,
                    tint = VoltEmerald,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = "No Games Found",
                style = MaterialTheme.typography.titleMedium,
                color = VoltTextPrimary,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = VoltTextSecondary,
            )
        }
    }
}
