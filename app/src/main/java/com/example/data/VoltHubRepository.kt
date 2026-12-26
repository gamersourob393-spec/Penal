package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class VoltHubRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    private fun sanitizeId(raw: String, prefix: String): String {
        val clean = raw.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9_\\-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .take(48)
        return if (clean.isNotBlank()) clean else "${prefix}_${System.currentTimeMillis()}"
    }

    private fun isValidHttps(url: String): Boolean =
        url.startsWith("https://") && url.length in 10..300

    private fun <T> Flow<T>.handleStreamError(
        uid: String,
        operation: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, operation, path)
        }
        throw error
    }

    // --- ADMIN STATUS CHECK ---
    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email.equals(StarterCatalog.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        val path = "admins/${user.uid}"
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Non-admins cleanly receive false if no marker exists
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // --- REALTIME STREAMS ---
    fun observeGames(): Flow<List<Game>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("games")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Game::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.title.lowercase(Locale.US) }
                }
                .handleStreamError(uid, OperationType.LIST, "games")
        )
    }

    fun observeCategories(): Flow<List<Category>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("categories")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .handleStreamError(uid, OperationType.LIST, "categories")
        )
    }

    fun observeBanners(): Flow<List<Banner>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("banners")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .handleStreamError(uid, OperationType.LIST, "banners")
        )
    }

    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("announcements")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, "announcements")
        )
    }

    fun observeFavorites(): Flow<List<FavoriteGame>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteGame::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeReadNotifications(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/readNotifications"
        emitAll(
            db.collection("users").document(uid).collection("readNotifications")
                .snapshots()
                .map { snap ->
                    snap.documents.map { it.id }.toSet()
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleStreamError(uid, OperationType.GET, path)
        )
    }

    // --- USER PROFILE ---
    suspend fun ensureUserProfile(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val docRef = db.collection("users").document(user.uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (user.displayName?.trim().takeUnless { it.isNullOrBlank() } ?: "VoltPlayer").take(60)
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to user.email?.take(120),
                    "bio" to "Official VoltHub player exploring verified Android games.",
                    "avatarKey" to "bolt",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(displayName: String, bio: String, avatarKey: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val trimmedName = displayName.trim()
            require(trimmedName.length in 1..60) { "Display name must be 1 to 60 characters" }
            val trimmedBio = bio.trim().take(240)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to trimmedName,
                    "bio" to trimmedBio,
                    "avatarKey" to avatarKey.take(40),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- FAVORITES ---
    suspend fun toggleFavorite(game: Game, currentlyFavorite: Boolean): Result<Unit> {
        var docPath = "users/unknown/favorites/${game.id}"
        return try {
            val uid = requireUserId()
            val gameId = sanitizeId(game.id, "game")
            val docRef = db.collection("users").document(uid).collection("favorites").document(gameId)
            docPath = docRef.path
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "gameId" to gameId,
                    "title" to game.title.trim().take(80),
                    "categoryId" to game.categoryId.trim().take(64).ifBlank { "action" },
                    "artworkKey" to game.artworkKey.trim().take(64).ifBlank { "cyber" },
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- READ NOTIFICATIONS ---
    suspend fun markNotificationRead(announcementId: String): Result<Unit> {
        var docPath = "users/unknown/readNotifications/$announcementId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeId(announcementId, "ann")
            val docRef = db.collection("users").document(uid).collection("readNotifications").document(safeId)
            docPath = docRef.path
            val payload = mapOf(
                "announcementId" to safeId,
                "readAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(announcements: List<Announcement>): Result<Unit> {
        if (announcements.isEmpty()) return Result.success(Unit)
        var docPath = "users/unknown/readNotifications"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/readNotifications"
            val batch = db.batch()
            announcements.take(100).forEach { ann ->
                val safeId = sanitizeId(ann.id, "ann")
                val ref = db.collection("users").document(uid).collection("readNotifications").document(safeId)
                batch.set(
                    ref,
                    mapOf(
                        "announcementId" to safeId,
                        "readAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN: SEED STARTER CATALOG ---
    suspend fun seedStarterCatalog(): Result<Unit> {
        val path = "starter_seed"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            StarterCatalog.categories.forEach { cat ->
                val ref = db.collection("categories").document(cat.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to cat.name,
                        "accentKey" to cat.accentKey,
                        "sortOrder" to cat.sortOrder,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            StarterCatalog.games.forEach { game ->
                val ref = db.collection("games").document(game.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to game.title,
                        "developer" to game.developer,
                        "categoryId" to game.categoryId,
                        "categoryName" to game.categoryName,
                        "platform" to game.platform,
                        "status" to game.status,
                        "featuredBadge" to game.featuredBadge,
                        "rating" to game.rating,
                        "downloadsLabel" to game.downloadsLabel,
                        "summary" to game.summary,
                        "highlights" to game.highlights,
                        "officialUrl" to game.officialUrl,
                        "artworkKey" to game.artworkKey,
                        "accentIndex" to game.accentIndex,
                        "screenshotKeys" to game.screenshotKeys,
                        "visibility" to "PUBLIC",
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            StarterCatalog.banners.forEach { banner ->
                val ref = db.collection("banners").document(banner.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to banner.title,
                        "subtitle" to banner.subtitle,
                        "badgeText" to banner.badgeText,
                        "ctaLabel" to banner.ctaLabel,
                        "artworkKey" to banner.artworkKey,
                        "targetGameId" to banner.targetGameId,
                        "targetUrl" to banner.targetUrl,
                        "sortOrder" to banner.sortOrder,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ).filterValues { it != null },
                )
            }
            StarterCatalog.announcements.forEach { ann ->
                val ref = db.collection("announcements").document(ann.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to ann.title,
                        "body" to ann.body,
                        "tag" to ann.tag,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN CRUD: GAMES ---
    suspend fun saveGame(game: Game, isNew: Boolean): Result<Unit> {
        var docPath = "games"
        return try {
            val uid = requireUserId()
            require(game.title.trim().length in 2..80) { "Title must be 2 to 80 characters" }
            require(game.developer.trim().length in 2..80) { "Developer must be 2 to 80 characters" }
            require(game.summary.trim().length in 4..600) { "Summary must be 4 to 600 characters" }
            require(isValidHttps(game.officialUrl.trim())) { "Official link must start with https://" }

            val docId = if (isNew) sanitizeId(game.title, "game") else sanitizeId(game.id, "game")
            val docRef = db.collection("games").document(docId)
            docPath = docRef.path

            val safeCategoryId = sanitizeId(game.categoryId, "action")
            val safePlatform = if (game.platform in listOf("ANDROID", "CROSS_PLATFORM")) game.platform else "ANDROID"
            val safeStatus = if (game.status in listOf("LIVE", "UPDATED", "FEATURED", "COMING_SOON")) game.status else "LIVE"
            val safeBadge = if (game.featuredBadge in listOf("HOT", "NEW", "TOP", "NONE")) game.featuredBadge else "NONE"
            val safeRating = game.rating.coerceIn(0.0, 5.0)
            val safeAccent = game.accentIndex.coerceIn(0, 5)
            val safeScreenshots = game.screenshotKeys.ifEmpty { listOf(game.artworkKey, "banner_arena") }.take(6)

            if (isNew) {
                val payload = mapOf(
                    "title" to game.title.trim().uppercase(Locale.US).take(80),
                    "developer" to game.developer.trim().take(80),
                    "categoryId" to safeCategoryId,
                    "categoryName" to game.categoryName.trim().uppercase(Locale.US).take(40),
                    "platform" to safePlatform,
                    "status" to safeStatus,
                    "featuredBadge" to safeBadge,
                    "rating" to safeRating,
                    "downloadsLabel" to game.downloadsLabel.trim().ifBlank { "1M+" }.take(32),
                    "summary" to game.summary.trim().take(600),
                    "highlights" to game.highlights.take(8),
                    "officialUrl" to game.officialUrl.trim(),
                    "artworkKey" to game.artworkKey.trim().ifBlank { "cyber" }.take(64),
                    "accentIndex" to safeAccent,
                    "screenshotKeys" to safeScreenshots,
                    "visibility" to "PUBLIC",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to game.title.trim().uppercase(Locale.US).take(80),
                        "developer" to game.developer.trim().take(80),
                        "categoryId" to safeCategoryId,
                        "categoryName" to game.categoryName.trim().uppercase(Locale.US).take(40),
                        "platform" to safePlatform,
                        "status" to safeStatus,
                        "featuredBadge" to safeBadge,
                        "rating" to safeRating,
                        "downloadsLabel" to game.downloadsLabel.trim().ifBlank { "1M+" }.take(32),
                        "summary" to game.summary.trim().take(600),
                        "highlights" to game.highlights.take(8),
                        "officialUrl" to game.officialUrl.trim(),
                        "artworkKey" to game.artworkKey.trim().ifBlank { "cyber" }.take(64),
                        "accentIndex" to safeAccent,
                        "screenshotKeys" to safeScreenshots,
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGame(gameId: String): Result<Unit> {
        val docPath = "games/$gameId"
        return try {
            requireUserId()
            db.collection("games").document(gameId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN CRUD: CATEGORIES ---
    suspend fun saveCategory(category: Category, isNew: Boolean): Result<Unit> {
        var docPath = "categories"
        return try {
            requireUserId()
            val trimmed = category.name.trim().uppercase(Locale.US)
            require(trimmed.length in 1..40) { "Category name must be 1 to 40 characters" }
            val docId = if (isNew) sanitizeId(trimmed, "cat") else sanitizeId(category.id, "cat")
            val docRef = db.collection("categories").document(docId)
            docPath = docRef.path
            if (isNew) {
                docRef.set(
                    mapOf(
                        "name" to trimmed,
                        "accentKey" to category.accentKey.ifBlank { "emerald" }.take(32),
                        "sortOrder" to category.sortOrder.coerceIn(0, 1000),
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to trimmed,
                        "accentKey" to category.accentKey.ifBlank { "emerald" }.take(32),
                        "sortOrder" to category.sortOrder.coerceIn(0, 1000),
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val docPath = "categories/$categoryId"
        return try {
            requireUserId()
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN CRUD: BANNERS ---
    suspend fun saveBanner(banner: Banner, isNew: Boolean): Result<Unit> {
        var docPath = "banners"
        return try {
            requireUserId()
            require(banner.title.trim().length in 2..80) { "Banner title must be 2 to 80 characters" }
            require(banner.subtitle.trim().length in 2..140) { "Subtitle must be 2 to 140 characters" }
            val url = banner.targetUrl?.trim().orEmpty()
            require(url.isEmpty() || isValidHttps(url)) { "Target URL must start with https://" }

            val docId = if (isNew) sanitizeId(banner.title, "banner") else sanitizeId(banner.id, "banner")
            val docRef = db.collection("banners").document(docId)
            docPath = docRef.path
            val base = mutableMapOf<String, Any?>(
                "title" to banner.title.trim().uppercase(Locale.US).take(80),
                "subtitle" to banner.subtitle.trim().take(140),
                "badgeText" to banner.badgeText.trim().uppercase(Locale.US).ifBlank { "FEATURED" }.take(24),
                "ctaLabel" to banner.ctaLabel.trim().uppercase(Locale.US).ifBlank { "EXPLORE" }.take(24),
                "artworkKey" to banner.artworkKey.ifBlank { "banner_arena" }.take(64),
                "targetGameId" to banner.targetGameId?.trim()?.takeIf { it.isNotEmpty() },
                "targetUrl" to url.takeIf { it.isNotEmpty() },
                "sortOrder" to banner.sortOrder.coerceIn(0, 100),
                "visibility" to "PUBLIC",
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isNew) {
                base["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(base.filterValues { it != null }).await()
            } else {
                docRef.update(base.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val docPath = "banners/$bannerId"
        return try {
            requireUserId()
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- ADMIN CRUD: ANNOUNCEMENTS ---
    suspend fun saveAnnouncement(ann: Announcement, isNew: Boolean): Result<Unit> {
        var docPath = "announcements"
        return try {
            requireUserId()
            require(ann.title.trim().length in 2..80) { "Title must be 2 to 80 characters" }
            require(ann.body.trim().length in 2..400) { "Body must be 2 to 400 characters" }
            val safeTag = if (ann.tag in listOf("UPDATE", "EVENT", "NEW_GAME", "INFO")) ann.tag else "INFO"
            val docId = if (isNew) sanitizeId(ann.title, "ann") else sanitizeId(ann.id, "ann")
            val docRef = db.collection("announcements").document(docId)
            docPath = docRef.path
            if (isNew) {
                docRef.set(
                    mapOf(
                        "title" to ann.title.trim().take(80),
                        "body" to ann.body.trim().take(400),
                        "tag" to safeTag,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to ann.title.trim().take(80),
                        "body" to ann.body.trim().take(400),
                        "tag" to safeTag,
                        "visibility" to "PUBLIC",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val docPath = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
