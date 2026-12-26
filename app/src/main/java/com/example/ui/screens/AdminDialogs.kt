package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.Announcement
import com.example.data.ArtworkMapper
import com.example.data.Banner
import com.example.data.Category
import com.example.data.Game
import com.example.ui.theme.VoltEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameEditorDialog(
    initial: Game?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Game, Boolean) -> Unit,
) {
    val isNew = initial == null
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var developer by remember { mutableStateOf(initial?.developer ?: "") }
    var categoryId by remember { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: "action") }
    var status by remember { mutableStateOf(initial?.status ?: "LIVE") }
    var badge by remember { mutableStateOf(initial?.featuredBadge ?: "HOT") }
    var ratingText by remember { mutableStateOf((initial?.rating ?: 4.5).toString()) }
    var downloads by remember { mutableStateOf(initial?.downloadsLabel ?: "1M+") }
    var officialUrl by remember { mutableStateOf(initial?.officialUrl ?: "https://play.google.com/store/apps/details?id=") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var artworkKey by remember { mutableStateOf(initial?.artworkKey ?: "cyber") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Official Game" else "Edit Game") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Game Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = developer, onValueChange = { developer = it }, label = { Text("Studio / Developer") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = officialUrl, onValueChange = { officialUrl = it }, label = { Text("Official HTTPS URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = downloads, onValueChange = { downloads = it }, label = { Text("Installs (e.g. 10M+)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ratingText, onValueChange = { ratingText = it }, label = { Text("Rating (0 - 5)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Description") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                            label = { Text(cat.name) },
                        )
                    }
                }

                Text("Status", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LIVE", "UPDATED", "FEATURED", "COMING_SOON").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }

                Text("Badge", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("HOT", "NEW", "TOP", "NONE").forEach { b ->
                        FilterChip(selected = badge == b, onClick = { badge = b }, label = { Text(b) })
                    }
                }

                Text("Artwork", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArtworkMapper.availableKeys.forEach { (key, label) ->
                        FilterChip(selected = artworkKey == key, onClick = { artworkKey = key }, label = { Text(label) })
                    }
                }

                if (validationError != null) {
                    Text(validationError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    val trimmedDev = developer.trim()
                    val trimmedUrl = officialUrl.trim()
                    val trimmedSummary = summary.trim()
                    when {
                        trimmedTitle.length < 2 -> validationError = "Enter a valid game title (min 2 chars)."
                        trimmedDev.length < 2 -> validationError = "Enter the official developer/studio name."
                        !trimmedUrl.startsWith("https://") -> validationError = "URL must start with https://"
                        trimmedSummary.length < 4 -> validationError = "Enter a short game description."
                        else -> {
                            val catName = categories.firstOrNull { it.id == categoryId }?.name ?: categoryId.uppercase()
                            val game = Game(
                                id = initial?.id ?: "",
                                title = trimmedTitle,
                                developer = trimmedDev,
                                categoryId = categoryId,
                                categoryName = catName,
                                platform = initial?.platform ?: "ANDROID",
                                status = status,
                                featuredBadge = badge,
                                rating = ratingText.toDoubleOrNull()?.coerceIn(0.0, 5.0) ?: 4.5,
                                downloadsLabel = downloads.trim().ifBlank { "1M+" },
                                summary = trimmedSummary,
                                highlights = initial?.highlights?.ifEmpty {
                                    listOf("Verified official HTTPS link", "Regular studio updates")
                                } ?: listOf("Verified official HTTPS link", "Regular studio updates"),
                                officialUrl = trimmedUrl,
                                artworkKey = artworkKey,
                                accentIndex = initial?.accentIndex ?: (0..5).random(),
                                screenshotKeys = listOf(artworkKey, "banner_arena"),
                            )
                            onSave(game, isNew)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
            ) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    initial: Category?,
    onDismiss: () -> Unit,
    onSave: (Category, Boolean) -> Unit,
) {
    val isNew = initial == null
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var accent by remember { mutableStateOf(initial?.accentKey ?: "emerald") }
    var sortText by remember { mutableStateOf((initial?.sortOrder ?: 10).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Category" else "Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sortText, onValueChange = { sortText = it }, label = { Text("Sort Order") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Accent Color", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("emerald", "cyan", "amber", "indigo", "orange").forEach { key ->
                        FilterChip(selected = accent == key, onClick = { accent = key }, label = { Text(key.uppercase()) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(
                            Category(
                                id = initial?.id ?: "",
                                name = name.trim(),
                                accentKey = accent,
                                sortOrder = sortText.toIntOrNull()?.coerceIn(0, 1000) ?: 10,
                            ),
                            isNew,
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
            ) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BannerEditorDialog(
    initial: Banner?,
    onDismiss: () -> Unit,
    onSave: (Banner, Boolean) -> Unit,
) {
    val isNew = initial == null
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var badge by remember { mutableStateOf(initial?.badgeText ?: "FEATURED") }
    var cta by remember { mutableStateOf(initial?.ctaLabel ?: "EXPLORE") }
    var targetUrl by remember { mutableStateOf(initial?.targetUrl ?: "") }
    var artworkKey by remember { mutableStateOf(initial?.artworkKey ?: "banner_arena") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Banner" else "Edit Banner") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge Text") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cta, onValueChange = { cta = it }, label = { Text("Button Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetUrl, onValueChange = { targetUrl = it }, label = { Text("Optional HTTPS Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Artwork", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArtworkMapper.availableKeys.forEach { (key, label) ->
                        FilterChip(selected = artworkKey == key, onClick = { artworkKey = key }, label = { Text(label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2 && subtitle.trim().length >= 2) {
                        onSave(
                            Banner(
                                id = initial?.id ?: "",
                                title = title.trim(),
                                subtitle = subtitle.trim(),
                                badgeText = badge.trim().ifBlank { "FEATURED" },
                                ctaLabel = cta.trim().ifBlank { "EXPLORE" },
                                artworkKey = artworkKey,
                                targetGameId = initial?.targetGameId,
                                targetUrl = targetUrl.trim().takeIf { it.startsWith("https://") },
                                sortOrder = initial?.sortOrder ?: 0,
                            ),
                            isNew,
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
            ) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnnouncementEditorDialog(
    initial: Announcement?,
    onDismiss: () -> Unit,
    onSave: (Announcement, Boolean) -> Unit,
) {
    val isNew = initial == null
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var tag by remember { mutableStateOf(initial?.tag ?: "UPDATE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Post Announcement" else "Edit Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                Text("Tag", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPDATE", "EVENT", "NEW_GAME", "INFO").forEach { t ->
                        FilterChip(selected = tag == t, onClick = { tag = t }, label = { Text(t.replace('_', ' ')) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2 && body.trim().length >= 2) {
                        onSave(
                            Announcement(
                                id = initial?.id ?: "",
                                title = title.trim(),
                                body = body.trim(),
                                tag = tag,
                            ),
                            isNew,
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
            ) { Text("PUBLISH") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } },
    )
}
