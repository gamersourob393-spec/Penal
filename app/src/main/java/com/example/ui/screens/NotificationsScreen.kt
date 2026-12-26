package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.ui.theme.BadgeHotOrange
import com.example.ui.theme.BadgeNewCyan
import com.example.ui.theme.VoltBackground
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltEmeraldBright
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextPrimary
import com.example.ui.theme.VoltTextSecondary

@Composable
fun NotificationsScreen(
    announcements: List<Announcement>,
    readIds: Set<String>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VoltBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("notifications_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = VoltNavy,
                        )
                    }
                    Text(
                        text = "NOTIFICATIONS",
                        style = MaterialTheme.typography.titleLarge,
                        color = VoltNavy,
                    )
                }
                TextButton(
                    onClick = onMarkAllRead,
                    modifier = Modifier.testTag("mark_all_read_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DoneAll,
                        contentDescription = null,
                        tint = VoltEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = " MARK READ",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltEmerald,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (announcements.isEmpty()) {
                item {
                    EmptyGamesCard("You're all caught up! New game releases and events will appear here.")
                }
            } else {
                items(announcements, key = { it.id }) { ann ->
                    val isUnread = !readIds.contains(ann.id)
                    val (icon, tint) = when (ann.tag) {
                        "UPDATE" -> Icons.Filled.SystemUpdate to BadgeNewCyan
                        "EVENT" -> Icons.Filled.Event to BadgeHotOrange
                        "NEW_GAME" -> Icons.Filled.NewReleases to VoltEmerald
                        else -> Icons.Filled.Campaign to VoltNavy
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onMarkRead(ann.id) }
                            .testTag("notification_item_${ann.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isUnread) Color(0xFFF3FCF6) else Color.White,
                        border = BorderStroke(
                            width = if (isUnread) 1.5.dp else 1.dp,
                            color = if (isUnread) VoltEmeraldBright else VoltBorderSoft,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = tint.copy(alpha = 0.14f),
                                    ) {
                                        Text(
                                            text = ann.tag.replace('_', ' '),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tint,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    if (isUnread) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(VoltEmeraldBright),
                                        )
                                    }
                                }
                                Text(
                                    text = ann.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VoltTextPrimary,
                                )
                                Text(
                                    text = ann.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VoltTextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
