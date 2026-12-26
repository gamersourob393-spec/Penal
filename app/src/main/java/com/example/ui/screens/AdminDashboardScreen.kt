package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.Banner
import com.example.data.Category
import com.example.data.Game
import com.example.ui.theme.AlertRed
import com.example.ui.theme.VoltBackground
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextPrimary
import com.example.ui.theme.VoltTextSecondary

@Composable
fun AdminDashboardScreen(
    games: List<Game>,
    categories: List<Category>,
    banners: List<Banner>,
    announcements: List<Announcement>,
    isBusy: Boolean,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onSeedStarter: () -> Unit,
    onSaveGame: (Game, Boolean, () -> Unit) -> Unit,
    onDeleteGame: (String) -> Unit,
    onSaveCategory: (Category, Boolean, () -> Unit) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveBanner: (Banner, Boolean, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveAnnouncement: (Announcement, Boolean, () -> Unit) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Games", "Categories", "Banners", "Alerts")

    var editingGame by remember { mutableStateOf<Pair<Game?, Boolean>?>(null) }
    var editingCategory by remember { mutableStateOf<Pair<Category?, Boolean>?>(null) }
    var editingBanner by remember { mutableStateOf<Pair<Banner?, Boolean>?>(null) }
    var editingAnn by remember { mutableStateOf<Pair<Announcement?, Boolean>?>(null) }

    if (!isAdmin) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(VoltBackground)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmptyGamesCard("Admin privileges are required to modify the catalog.")
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
                modifier = Modifier.padding(top = 16.dp),
            ) { Text("GO BACK") }
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = VoltBackground,
        contentWindowInsets = WindowInsets.statusBars,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> editingGame = null to true
                        1 -> editingCategory = null to true
                        2 -> editingBanner = null to true
                        3 -> editingAnn = null to true
                    }
                },
                containerColor = VoltEmerald,
                contentColor = Color.White,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("admin_add_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add item")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Surface(color = Color.White, shadowElevation = 4.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = VoltNavy)
                            }
                            Text("ADMIN DASHBOARD", style = MaterialTheme.typography.titleLarge, color = VoltNavy)
                        }
                        Button(
                            onClick = onSeedStarter,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = VoltNavy),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_seed_button"),
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SEED", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    PrimaryTabRow(selectedTabIndex = selectedTab, containerColor = Color.White) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                                selectedContentColor = VoltEmerald,
                                unselectedContentColor = VoltTextSecondary,
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (selectedTab) {
                    0 -> {
                        items(games, key = { it.id }) { game ->
                            AdminItemRow(
                                title = game.title,
                                subtitle = "${game.categoryName} • ${game.status} • ${game.developer}",
                                onEdit = { editingGame = game to false },
                                onDelete = { onDeleteGame(game.id) },
                            )
                        }
                    }
                    1 -> {
                        items(categories, key = { it.id }) { cat ->
                            AdminItemRow(
                                title = cat.name,
                                subtitle = "Order ${cat.sortOrder} • Accent: ${cat.accentKey}",
                                onEdit = { editingCategory = cat to false },
                                onDelete = { onDeleteCategory(cat.id) },
                            )
                        }
                    }
                    2 -> {
                        items(banners, key = { it.id }) { banner ->
                            AdminItemRow(
                                title = banner.title,
                                subtitle = "${banner.badgeText} • ${banner.subtitle}",
                                onEdit = { editingBanner = banner to false },
                                onDelete = { onDeleteBanner(banner.id) },
                            )
                        }
                    }
                    3 -> {
                        items(announcements, key = { it.id }) { ann ->
                            AdminItemRow(
                                title = ann.title,
                                subtitle = "${ann.tag} • ${ann.body}",
                                onEdit = { editingAnn = ann to false },
                                onDelete = { onDeleteAnnouncement(ann.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    editingGame?.let { (initial, _) ->
        GameEditorDialog(
            initial = initial,
            categories = categories,
            onDismiss = { editingGame = null },
            onSave = { game, isNew -> onSaveGame(game, isNew) { editingGame = null } },
        )
    }

    editingCategory?.let { (initial, _) ->
        CategoryEditorDialog(
            initial = initial,
            onDismiss = { editingCategory = null },
            onSave = { cat, isNew -> onSaveCategory(cat, isNew) { editingCategory = null } },
        )
    }

    editingBanner?.let { (initial, _) ->
        BannerEditorDialog(
            initial = initial,
            onDismiss = { editingBanner = null },
            onSave = { banner, isNew -> onSaveBanner(banner, isNew) { editingBanner = null } },
        )
    }

    editingAnn?.let { (initial, _) ->
        AnnouncementEditorDialog(
            initial = initial,
            onDismiss = { editingAnn = null },
            onSave = { ann, isNew -> onSaveAnnouncement(ann, isNew) { editingAnn = null } },
        )
    }
}

@Composable
private fun AdminItemRow(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, VoltBorderSoft),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = VoltTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = VoltTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = VoltEmerald)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = AlertRed)
                }
            }
        }
    }
}
