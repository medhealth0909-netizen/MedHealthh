package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.BookmarkItem
import com.example.data.Category
import com.example.data.HealthBlog
import com.example.data.LanguagePreferences
import com.example.data.MedHealthRepository
import com.example.data.Medicine
import com.example.data.StarterContent
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MedHealthViewModel(
    private val repository: MedHealthRepository,
    private val languagePreferences: LanguagePreferences,
    private val currentUserId: String,
    private val currentUser: FirebaseUser,
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Search & filter state
    private val _homeSearchQuery = MutableStateFlow("")
    val homeSearchQuery: StateFlow<String> = _homeSearchQuery.asStateFlow()

    private val _medicineSearchQuery = MutableStateFlow("")
    val medicineSearchQuery: StateFlow<String> = _medicineSearchQuery.asStateFlow()

    private val _selectedMedicineCategory = MutableStateFlow("all")
    val selectedMedicineCategory: StateFlow<String> = _selectedMedicineCategory.asStateFlow()

    private val _blogSearchQuery = MutableStateFlow("")
    val blogSearchQuery: StateFlow<String> = _blogSearchQuery.asStateFlow()

    private val _selectedBlogCategory = MutableStateFlow("all")
    val selectedBlogCategory: StateFlow<String> = _selectedBlogCategory.asStateFlow()

    private val _showSavedOnly = MutableStateFlow(false)
    val showSavedOnly: StateFlow<Boolean> = _showSavedOnly.asStateFlow()

    // Real-time Firestore state streams with two-tier CancellationException unwrapping
    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            unwrapOrRethrow(error, "observeUserProfile")
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), null)

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(
        userId = currentUserId,
        email = currentUser.email,
        emailVerified = currentUser.isEmailVerified,
    )
        .catch { error ->
            unwrapOrRethrow(error, "observeIsAdmin")
            emit(false)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), false)

    val bookmarks: StateFlow<List<BookmarkItem>> = repository.observeBookmarks(currentUserId)
        .catch { error ->
            unwrapOrRethrow(error, "observeBookmarks")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val bookmarkedIds: StateFlow<Set<String>> = bookmarks
        .map { list -> list.map { it.blogId.ifBlank { it.id } }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptySet())

    val cloudMedicinesState: StateFlow<UiState<List<Medicine>>> = repository.observePublishedMedicines(currentUserId)
        .map<List<Medicine>, UiState<List<Medicine>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapOrRethrow(error, "observePublishedMedicines")
            emit(UiState.Error(root.message ?: "Failed to load medicines"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val cloudBlogsState: StateFlow<UiState<List<HealthBlog>>> = repository.observePublishedBlogs(currentUserId)
        .map<List<HealthBlog>, UiState<List<HealthBlog>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapOrRethrow(error, "observePublishedBlogs")
            emit(UiState.Error(root.message ?: "Failed to load blogs"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    val cloudCategoriesState: StateFlow<UiState<List<Category>>> = repository.observePublishedCategories(currentUserId)
        .map<List<Category>, UiState<List<Category>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapOrRethrow(error, "observePublishedCategories")
            emit(UiState.Error(root.message ?: "Failed to load categories"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Loading)

    // Effective catalog: live Firestore documents once populated, or curated starter clinical library before first admin seed
    val isUsingCloudCatalog: StateFlow<Boolean> = combine(cloudMedicinesState, cloudBlogsState) { meds, blogs ->
        val hasMeds = meds is UiState.Success && meds.data.isNotEmpty()
        val hasBlogs = blogs is UiState.Success && blogs.data.isNotEmpty()
        hasMeds || hasBlogs
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), false)

    val medicines: StateFlow<List<Medicine>> = cloudMedicinesState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.ifEmpty { StarterContent.medicines }
                else -> StarterContent.medicines
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StarterContent.medicines)

    val blogs: StateFlow<List<HealthBlog>> = cloudBlogsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.ifEmpty { StarterContent.blogs }
                else -> StarterContent.blogs
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StarterContent.blogs)

    val categories: StateFlow<List<Category>> = cloudCategoriesState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.ifEmpty { StarterContent.categories }
                else -> StarterContent.categories
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StarterContent.categories)

    // Admin-only live collections (only subscribe when isAdmin emits true!)
    val adminMedicines: StateFlow<List<Medicine>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllMedicinesAdmin(currentUserId) else flowOf(emptyList())
        }
        .catch { error ->
            unwrapOrRethrow(error, "observeAllMedicinesAdmin")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val adminBlogs: StateFlow<List<HealthBlog>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllBlogsAdmin(currentUserId) else flowOf(emptyList())
        }
        .catch { error ->
            unwrapOrRethrow(error, "observeAllBlogsAdmin")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val adminCategories: StateFlow<List<Category>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllCategoriesAdmin(currentUserId) else flowOf(emptyList())
        }
        .catch { error ->
            unwrapOrRethrow(error, "observeAllCategoriesAdmin")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    val adminUsers: StateFlow<List<UserProfile>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAllUsersAdmin(currentUserId) else flowOf(emptyList())
        }
        .catch { error ->
            unwrapOrRethrow(error, "observeAllUsersAdmin")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), emptyList())

    init {
        viewModelScope.launch {
            languagePreferences.languageFlow.collect { savedLang ->
                _language.value = savedLang
            }
        }
        viewModelScope.launch {
            repository.syncUserProfile(currentUser, _language.value)
        }
    }

    fun setLanguage(newLang: AppLanguage) {
        _language.value = newLang
        viewModelScope.launch {
            languagePreferences.setLanguage(newLang)
            repository.updateUserLanguage(currentUserId, newLang)
        }
    }

    fun setHomeSearchQuery(q: String) { _homeSearchQuery.value = q }
    fun setMedicineSearchQuery(q: String) { _medicineSearchQuery.value = q }
    fun setSelectedMedicineCategory(id: String) { _selectedMedicineCategory.value = id }
    fun setBlogSearchQuery(q: String) { _blogSearchQuery.value = q }
    fun setSelectedBlogCategory(id: String) { _selectedBlogCategory.value = id }
    fun setShowSavedOnly(saved: Boolean) { _showSavedOnly.value = saved }

    fun toggleBookmark(blog: HealthBlog) {
        val isSaved = bookmarkedIds.value.contains(blog.id)
        viewModelScope.launch {
            val result = repository.toggleBookmark(currentUserId, blog, save = !isSaved)
            result.onSuccess {
                val msg = if (!isSaved) {
                    if (_language.value == AppLanguage.HI) "लेख बुकमार्क में सहेजा गया" else "Article saved to bookmarks"
                } else {
                    if (_language.value == AppLanguage.HI) "बुकमार्क से हटाया गया" else "Removed from bookmarks"
                }
                _snackbarEvents.emit(msg)
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateDisplayName(currentUserId, name)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "नाम अपडेट किया गया" else "Display name updated")
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    // --- Admin Actions ---

    fun seedStarterCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.seedStarterCatalogToCloud()
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(
                    if (_language.value == AppLanguage.HI) "प्रारंभिक द्विभाषी डेटा क्लाउड में सहेजा गया।"
                    else "Starter bilingual catalog synced to cloud."
                )
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun saveMedicine(medicine: Medicine, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.upsertMedicine(medicine)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "दवा सहेजी गई" else "Medicine saved")
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun deleteMedicine(medicineId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteMedicine(medicineId)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "दवा हटाई गई" else "Medicine deleted")
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun saveBlog(blog: HealthBlog, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.upsertBlog(blog)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "ब्लॉग प्रकाशित/सहेजा गया" else "Blog saved")
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun deleteBlog(blogId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteBlog(blogId)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "ब्लॉग हटाया गया" else "Blog deleted")
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun saveCategory(category: Category, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.upsertCategory(category)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "श्रेणी सहेजी गई" else "Category saved")
                onSuccess()
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteCategory(categoryId)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(if (_language.value == AppLanguage.HI) "श्रेणी हटाई गई" else "Category deleted")
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    fun toggleUserAdmin(target: UserProfile, makeAdmin: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.setUserAdminRole(target, makeAdmin)
            _isBusy.value = false
            result.onSuccess {
                _snackbarEvents.emit(
                    if (makeAdmin) {
                        if (_language.value == AppLanguage.HI) "एडमिन अधिकार दिए गए" else "Admin access granted"
                    } else {
                        if (_language.value == AppLanguage.HI) "एडमिन अधिकार हटाए गए" else "Admin access revoked"
                    }
                )
            }.onFailure { err ->
                _snackbarEvents.emit(friendlyFirestoreMessage(err, _language.value == AppLanguage.HI))
            }
        }
    }

    private fun unwrapOrRethrow(error: Throwable, tag: String): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val root = firestoreError ?: error
        Log.w("MedHealthVM", "Error in $tag", root)
        return root
    }

    private companion object {
        const val STOP_TIMEOUT = 5000L
    }
}
