package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val bio: String? = null,
    val avatarKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FavoriteGame(
    @DocumentId val id: String = "",
    val gameId: String = "",
    val title: String = "",
    val categoryId: String = "",
    val artworkKey: String = "cyber",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReadNotification(
    @DocumentId val id: String = "",
    val announcementId: String = "",
    @ServerTimestamp val readAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Game(
    @DocumentId val id: String = "",
    val title: String = "",
    val developer: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val platform: String = "ANDROID",
    val status: String = "LIVE",
    val featuredBadge: String = "HOT",
    val rating: Double = 4.6,
    val downloadsLabel: String = "10M+",
    val summary: String = "",
    val highlights: List<String> = emptyList(),
    val officialUrl: String = "https://play.google.com/store/games",
    val artworkKey: String = "cyber",
    val accentIndex: Int = 0,
    val screenshotKeys: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val accentKey: String = "emerald",
    val sortOrder: Int = 0,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badgeText: String = "FEATURED",
    val ctaLabel: String = "EXPLORE",
    val artworkKey: String = "banner_arena",
    val targetGameId: String? = null,
    val targetUrl: String? = null,
    val sortOrder: Int = 0,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val tag: String = "INFO",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

object ArtworkMapper {
    val availableKeys: List<Pair<String, String>> = listOf(
        "banner_arena" to "Cyber Arena",
        "sky" to "Sky Islands",
        "cyber" to "Neon Velocity",
        "realm" to "Emerald Realm",
    )

    @DrawableRes
    fun drawableFor(key: String?): Int = when (key?.lowercase()) {
        "banner_arena", "arena" -> R.drawable.img_banner_arena_1798282951587
        "sky" -> R.drawable.img_game_sky_1798282952049
        "cyber" -> R.drawable.img_game_cyber_1798282951494
        "realm" -> R.drawable.img_game_realm_1798282949725
        else -> R.drawable.img_banner_arena_1798282951587
    }
}
