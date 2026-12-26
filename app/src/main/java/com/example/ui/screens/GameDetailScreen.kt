package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Game
import com.example.ui.components.ArtworkImage
import com.example.ui.theme.BadgeHotOrange
import com.example.ui.theme.BadgeLiveGreen
import com.example.ui.theme.BadgeTopAmber
import com.example.ui.theme.VoltBackground
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltEmeraldBright
import com.example.ui.theme.VoltEmeraldDark
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextPrimary
import com.example.ui.theme.VoltTextSecondary
import java.util.Locale

@Composable
fun GameDetailScreen(
    game: Game,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val screenshots = if (game.screenshotKeys.isNotEmpty()) game.screenshotKeys else listOf(game.artworkKey)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoltBackground),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
        ) {
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f)
                        .background(VoltNavy),
                ) {
                    ArtworkImage(
                        artworkKey = game.artworkKey,
                        contentDescription = game.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x8804121F),
                                        Color.Transparent,
                                        Color(0xDD061726),
                                    )
                                )
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("detail_favorite_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                                    tint = if (isFavorite) Color(0xFFFF4D6D) else Color.White,
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(10.dp), color = BadgeLiveGreen) {
                                Text(
                                    text = game.status.replace('_', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.92f)) {
                                Text(
                                    text = game.categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VoltNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                        )
                        Text(
                            text = "By ${game.developer}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VoltEmeraldBright,
                        )
                    }
                }
            }

            item(key = "stats_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatPill(
                        label = "RATING",
                        value = String.format(Locale.US, "%.1f ★", game.rating),
                        accent = BadgeTopAmber,
                        modifier = Modifier.weight(1f),
                    )
                    StatPill(
                        label = "INSTALLS",
                        value = game.downloadsLabel,
                        accent = VoltEmerald,
                        modifier = Modifier.weight(1f),
                    )
                    StatPill(
                        label = "PLATFORM",
                        value = if (game.platform == "CROSS_PLATFORM") "MULTI" else "ANDROID",
                        accent = BadgeHotOrange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "about_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, VoltBorderSoft),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "ABOUT THIS GAME",
                            style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.8.sp),
                            color = VoltNavy,
                        )
                        Text(
                            text = game.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = VoltTextSecondary,
                        )
                    }
                }
            }

            item(key = "screenshots_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "PREVIEW SCREENSHOTS",
                        style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.8.sp),
                        color = VoltNavy,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(screenshots) { key ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, VoltEmeraldBright.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .width(240.dp)
                                    .aspectRatio(16f / 10f),
                            ) {
                                ArtworkImage(
                                    artworkKey = key,
                                    contentDescription = "${game.title} screenshot",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }

            if (game.highlights.isNotEmpty()) {
                item(key = "highlights") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, VoltBorderSoft),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "KEY HIGHLIGHTS",
                                style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 0.8.sp),
                                color = VoltNavy,
                            )
                            game.highlights.forEach { item ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = VoltEmerald,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = VoltTextPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "safety_notice") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFE7F6EE),
                    border = BorderStroke(1.dp, VoltEmerald.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            tint = VoltEmeraldDark,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Verified official HTTPS store link. VoltHub does not host APKs, mods, or cheats.",
                            style = MaterialTheme.typography.bodySmall,
                            color = VoltEmeraldDark,
                        )
                    }
                }
            }
        }

        // Sticky bottom official download action bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            color = Color.White,
            shadowElevation = 12.dp,
            border = BorderStroke(1.dp, VoltBorderSoft),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {
                        val url = game.officialUrl.trim()
                        if (!url.startsWith("https://")) {
                            onOpenError("Only verified HTTPS store links are allowed.")
                            return@Button
                        }
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            onOpenError("No app available to open official store link.")
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("official_download_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "OFFICIAL PLAY / DOWNLOAD",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, VoltBorderSoft),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = VoltTextSecondary,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (accent == BadgeTopAmber) Color(0xFFB37400) else accent,
                maxLines = 1,
            )
        }
    }
}
