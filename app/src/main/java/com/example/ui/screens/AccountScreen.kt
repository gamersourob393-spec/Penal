package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.components.AdminBadgePill
import com.example.ui.theme.BadgeHotOrange
import com.example.ui.theme.VoltBorderSoft
import com.example.ui.theme.VoltEmerald
import com.example.ui.theme.VoltEmeraldBright
import com.example.ui.theme.VoltEmeraldDark
import com.example.ui.theme.VoltNavy
import com.example.ui.theme.VoltTextPrimary
import com.example.ui.theme.VoltTextSecondary

private val avatarOptions: List<Pair<String, ImageVector>> = listOf(
    "bolt" to Icons.Filled.Bolt,
    "gamepad" to Icons.Filled.SportsEsports,
    "rocket" to Icons.Filled.RocketLaunch,
    "shield" to Icons.Filled.Shield,
)

@Composable
fun AccountScreen(
    profile: UserProfile?,
    fallbackEmail: String?,
    fallbackName: String?,
    favoritesCount: Int,
    unreadCount: Int,
    isAdmin: Boolean,
    onUpdateProfile: (String, String, String) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: fallbackName ?: "VoltPlayer"
    val email = profile?.email ?: fallbackEmail ?: "Signed in with Google"
    val bio = profile?.bio?.takeIf { it.isNotBlank() } ?: "Verified VoltHub member"
    val avatarKey = profile?.avatarKey ?: "bolt"
    val avatarIcon = avatarOptions.firstOrNull { it.first == avatarKey }?.second ?: Icons.Filled.Bolt

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp, start = 14.dp, end = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "profile_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(VoltNavy, VoltEmeraldDark, VoltEmerald)))
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = avatarIcon,
                                contentDescription = "Player avatar",
                                tint = VoltEmeraldBright,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                                if (isAdmin) {
                                    AdminBadgePill()
                                }
                            }
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD2ECE0),
                            )
                        }
                    }

                    Text(
                        text = bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFEAF7F0),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniStatChip(Icons.Filled.Favorite, "$favoritesCount Saved")
                        MiniStatChip(Icons.Filled.Notifications, "$unreadCount Unread")
                    }

                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("edit_profile_button"),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("EDIT PROFILE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (isAdmin) {
            item(key = "admin_entry") {
                AccountActionRow(
                    icon = Icons.Filled.AdminPanelSettings,
                    iconTint = BadgeHotOrange,
                    title = "Admin Dashboard",
                    subtitle = "Add, edit, or remove games, categories, banners & alerts",
                    onClick = onOpenAdmin,
                    testTag = "open_admin_dashboard_button",
                )
            }
        }

        item(key = "notif_entry") {
            AccountActionRow(
                icon = Icons.Filled.Notifications,
                iconTint = VoltEmerald,
                title = "Notifications & Updates",
                subtitle = if (unreadCount > 0) "$unreadCount unread announcements" else "All caught up",
                onClick = onOpenNotifications,
                testTag = "account_notifications_button",
            )
        }

        item(key = "about_entry") {
            AccountActionRow(
                icon = Icons.Filled.Info,
                iconTint = VoltNavy,
                title = "Firebase & Official Policy",
                subtitle = "Native Android app, Google Sign-In, verified HTTPS store links",
                onClick = { showInfoDialog = true },
                testTag = "account_info_button",
            )
        }

        item(key = "sign_out") {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFEDF0),
                    contentColor = Color(0xFFC51B37),
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("SIGN OUT", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var bioInput by remember { mutableStateOf(bio) }
        var selectedAvatar by remember { mutableStateOf(avatarKey) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(60) },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it.take(240) },
                        label = { Text("Gamer Bio") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("Avatar Badge", style = MaterialTheme.typography.labelLarge, color = VoltNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        avatarOptions.forEach { (key, icon) ->
                            val selected = selectedAvatar == key
                            Surface(
                                shape = CircleShape,
                                color = if (selected) VoltEmerald else Color(0xFFEBF2F6),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedAvatar = key },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = key,
                                        tint = if (selected) Color.White else VoltNavy,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.trim().isNotEmpty()) {
                            onUpdateProfile(nameInput, bioInput, selectedAvatar)
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("CANCEL") }
            },
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("VoltHub Architecture", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "VoltHub runs natively on Android with Jetpack Compose, Cloud Firestore, and Google Sign-In via Credential Manager.\n\n" +
                        "• Only legitimate games with verified HTTPS links are permitted.\n" +
                        "• Admin writes are protected by strict Firestore security rules.\n" +
                        "• Optional Email/Password Auth, Firebase Storage uploads, or FCM push notifications can be enabled in the Firebase Console.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VoltTextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = { showInfoDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = VoltEmerald),
                ) { Text("GOT IT") }
            },
        )
    }
}

@Composable
private fun MiniStatChip(icon: ImageVector, text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.18f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = VoltEmeraldBright, modifier = Modifier.size(14.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
}

@Composable
private fun AccountActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, VoltBorderSoft),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = VoltTextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = VoltTextSecondary)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = VoltTextSecondary)
        }
    }
}
