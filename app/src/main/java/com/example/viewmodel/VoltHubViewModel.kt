package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.Banner
import com.example.data.Category
import com.example.data.FavoriteGame
import com.example.data.Game
import com.example.data.StarterCatalog
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VoltHubRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VoltHubViewModel(
    private val repository: VoltHubRepository,
) : ViewModel() {

    private val _selectedCategoryId = MutableStateFlow("all")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow("ALL")
    val selectedStatusFilter: StateFlow<String> = _selectedStatusFilter.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private fun <T> unwrapFirestoreErrors(
        error: Throwable,
        fallbackMessage: String,
    ): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        return UiState.Error(rootError.message ?: fallbackMessage)
    }

    val gamesState: StateFlow<UiState<List<Game>>> = repository.observeGames()
        .map<List<Game>, UiState<List<Game>>> { list ->
            UiState.Success(list)
        }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load games")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val categoriesState: StateFlow<UiState<List<Category>>> = repository.observeCategories()
        .map<List<Category>, UiState<List<Category>>> { list ->
            UiState.Success(list)
        }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load categories")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bannersState: StateFlow<UiState<List<Banner>>> = repository.observeBanners()
        .map<List<Banner>, UiState<List<Banner>>> { list ->
            UiState.Success(list)
        }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load banners")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val announcementsState: StateFlow<UiState<List<Announcement>>> = repository.observeAnnouncements()
        .map<List<Announcement>, UiState<List<Announcement>>> { list ->
            UiState.Success(list)
        }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load announcements")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val favoritesState: StateFlow<UiState<List<FavoriteGame>>> = repository.observeFavorites()
        .map<List<FavoriteGame>, UiState<List<FavoriteGame>>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load favorites")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val readNotificationsState: StateFlow<UiState<Set<String>>> = repository.observeReadNotifications()
        .map<Set<String>, UiState<Set<String>>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load read status")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreErrors(it, "Failed to load profile")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            val admin = repository.checkIsAdmin()
            _isAdmin.value = admin
        }
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectStatusFilter(status: String) {
        _selectedStatusFilter.value = status
    }

    fun effectiveGames(state: UiState<List<Game>>): Pair<List<Game>, Boolean> = when (state) {
        is UiState.Success -> if (state.data.isNotEmpty()) state.data to false else StarterCatalog.games to true
        else -> StarterCatalog.games to true
    }

    fun effectiveCategories(state: UiState<List<Category>>): List<Category> = when (state) {
        is UiState.Success -> state.data.ifEmpty { StarterCatalog.categories }
        else -> StarterCatalog.categories
    }

    fun effectiveBanners(state: UiState<List<Banner>>): List<Banner> = when (state) {
        is UiState.Success -> state.data.ifEmpty { StarterCatalog.banners }
        else -> StarterCatalog.banners
    }

    fun effectiveAnnouncements(state: UiState<List<Announcement>>): List<Announcement> = when (state) {
        is UiState.Success -> state.data.ifEmpty { StarterCatalog.announcements }
        else -> StarterCatalog.announcements
    }

    fun toggleFavorite(game: Game, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(game, currentlyFavorite)
            result.onSuccess {
                _snackbarEvents.tryEmit(
                    if (currentlyFavorite) "Removed from Favorites" else "Saved to Favorites"
                )
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update favorites")
            }
        }
    }

    fun markNotificationRead(announcementId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(announcementId)
        }
    }

    fun markAllNotificationsRead(announcements: List<Announcement>) {
        viewModelScope.launch {
            val result = repository.markAllNotificationsRead(announcements)
            result.onSuccess {
                _snackbarEvents.tryEmit("All notifications marked as read")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not mark all read")
            }
        }
    }

    fun updateProfile(displayName: String, bio: String, avatarKey: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateUserProfile(displayName, bio, avatarKey)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Profile updated")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Could not update profile")
            }
        }
    }

    fun seedStarterCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.seedStarterCatalog()
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit("Starter catalog published to Firestore!")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Admin permission required to seed catalog")
            }
        }
    }

    fun saveGame(game: Game, isNew: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveGame(game, isNew)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit(if (isNew) "Game added" else "Game updated")
                onDone()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save game")
            }
        }
    }

    fun deleteGame(gameId: String) {
        viewModelScope.launch {
            val result = repository.deleteGame(gameId)
            result.onSuccess {
                _snackbarEvents.tryEmit("Game removed")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to delete game")
            }
        }
    }

    fun saveCategory(category: Category, isNew: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveCategory(category, isNew)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit(if (isNew) "Category added" else "Category updated")
                onDone()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save category")
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            val result = repository.deleteCategory(categoryId)
            result.onSuccess {
                _snackbarEvents.tryEmit("Category removed")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to delete category")
            }
        }
    }

    fun saveBanner(banner: Banner, isNew: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveBanner(banner, isNew)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit(if (isNew) "Banner added" else "Banner updated")
                onDone()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save banner")
            }
        }
    }

    fun deleteBanner(bannerId: String) {
        viewModelScope.launch {
            val result = repository.deleteBanner(bannerId)
            result.onSuccess {
                _snackbarEvents.tryEmit("Banner removed")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to delete banner")
            }
        }
    }

    fun saveAnnouncement(ann: Announcement, isNew: Boolean, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveAnnouncement(ann, isNew)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.tryEmit(if (isNew) "Announcement posted" else "Announcement updated")
                onDone()
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to save announcement")
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            val result = repository.deleteAnnouncement(announcementId)
            result.onSuccess {
                _snackbarEvents.tryEmit("Announcement removed")
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Failed to delete announcement")
            }
        }
    }
}
