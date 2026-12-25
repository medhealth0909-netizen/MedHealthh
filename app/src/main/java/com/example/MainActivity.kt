package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutWithCleanup
import com.example.data.AppLanguage
import com.example.data.HealthBlog
import com.example.data.LanguagePreferences
import com.example.data.MedHealthRepository
import com.example.data.Medicine
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.BlogDetailScreen
import com.example.ui.screens.BlogsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MedicineDetailScreen
import com.example.ui.screens.MedicinesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.strings.stringsFor
import com.example.ui.theme.MedHealthTheme
import com.example.viewmodel.MedHealthViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedHealthRoot()
        }
    }
}

private data class NavTabItem(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@Composable
fun MedHealthRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languagePreferences = remember(context) { LanguagePreferences(context.applicationContext) }
    val savedLanguage by languagePreferences.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.EN)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    MedHealthTheme(isHindi = savedLanguage == AppLanguage.HI) {
        if (user == null) {
            AuthScreen(
                language = savedLanguage,
                onLanguageChange = { newLang ->
                    scope.launch { languagePreferences.setLanguage(newLang) }
                },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        } else {
            key(user.uid) {
                MedHealthAuthenticatedApp(
                    currentUser = user,
                    languagePreferences = languagePreferences,
                )
            }
        }
    }
}

@Composable
private fun MedHealthAuthenticatedApp(
    currentUser: FirebaseUser,
    languagePreferences: LanguagePreferences,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: MedHealthViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MedHealthViewModel(
                    repository = MedHealthRepository(db),
                    languagePreferences = languagePreferences,
                    currentUserId = currentUser.uid,
                    currentUser = currentUser,
                )
            }
        },
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val strings = stringsFor(language)

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isUsingCloud by viewModel.isUsingCloudCatalog.collectAsStateWithLifecycle()

    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val blogs by viewModel.blogs.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()

    val adminMedicines by viewModel.adminMedicines.collectAsStateWithLifecycle()
    val adminBlogs by viewModel.adminBlogs.collectAsStateWithLifecycle()
    val adminCategories by viewModel.adminCategories.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()

    val homeSearch by viewModel.homeSearchQuery.collectAsStateWithLifecycle()
    val medSearch by viewModel.medicineSearchQuery.collectAsStateWithLifecycle()
    val selectedMedCat by viewModel.selectedMedicineCategory.collectAsStateWithLifecycle()
    val blogSearch by viewModel.blogSearchQuery.collectAsStateWithLifecycle()
    val selectedBlogCat by viewModel.selectedBlogCategory.collectAsStateWithLifecycle()
    val showSavedOnly by viewModel.showSavedOnly.collectAsStateWithLifecycle()

    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedMedicine by remember { mutableStateOf<Medicine?>(null) }
    var selectedBlog by remember { mutableStateOf<HealthBlog?>(null) }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }

    val medCategories = remember(categories) { categories.filter { it.scope == "medicine" } }
    val blogCategories = remember(categories) { categories.filter { it.scope == "blog" } }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navItems = remember(strings) {
        listOf(
            NavTabItem(0, strings.tabHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTabItem(1, strings.tabMedicines, Icons.Filled.Medication, Icons.Outlined.Medication, "nav_medicines"),
            NavTabItem(2, strings.tabBlogs, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_blogs"),
            NavTabItem(3, strings.tabProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    val isSecondaryScreenOpen = selectedMedicine != null || selectedBlog != null || showAdminPanel

    MedHealthTheme(isHindi = language == AppLanguage.HI) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 840.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isSecondaryScreenOpen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navItems.forEach { item ->
                                val selected = activeTab == item.index
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = item.index },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(item.tag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .windowInsetsPadding(WindowInsets.statusBars),
                ) {
                    if (useNavRail && !isSecondaryScreenOpen) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            navItems.forEach { item ->
                                val selected = activeTab == item.index
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = item.index },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.tag),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when {
                            showAdminPanel && isAdmin -> {
                                AdminPanelScreen(
                                    language = language,
                                    strings = strings,
                                    currentAdminUid = currentUser.uid,
                                    isBusy = isBusy,
                                    medicines = adminMedicines,
                                    blogs = adminBlogs,
                                    categories = adminCategories,
                                    users = adminUsers,
                                    onBack = { showAdminPanel = false },
                                    onSeedCatalog = { viewModel.seedStarterCatalog() },
                                    onSaveMedicine = { med, done -> viewModel.saveMedicine(med, done) },
                                    onDeleteMedicine = { id -> viewModel.deleteMedicine(id) },
                                    onSaveBlog = { blog, done -> viewModel.saveBlog(blog, done) },
                                    onDeleteBlog = { id -> viewModel.deleteBlog(id) },
                                    onSaveCategory = { cat, done -> viewModel.saveCategory(cat, done) },
                                    onDeleteCategory = { id -> viewModel.deleteCategory(id) },
                                    onToggleUserAdmin = { user, make -> viewModel.toggleUserAdmin(user, make) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                                )
                            }

                            selectedMedicine != null -> {
                                MedicineDetailScreen(
                                    medicine = selectedMedicine!!,
                                    language = language,
                                    strings = strings,
                                    onBack = { selectedMedicine = null },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                                )
                            }

                            selectedBlog != null -> {
                                val blog = selectedBlog!!
                                BlogDetailScreen(
                                    blog = blog,
                                    language = language,
                                    strings = strings,
                                    isBookmarked = bookmarkedIds.contains(blog.id),
                                    onBookmarkToggle = { viewModel.toggleBookmark(blog) },
                                    onBack = { selectedBlog = null },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                                )
                            }

                            else -> {
                                AnimatedContent(
                                    targetState = activeTab,
                                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                                    label = "tab_content",
                                ) { tab ->
                                    when (tab) {
                                        0 -> HomeScreen(
                                            userName = userProfile?.displayName ?: currentUser.displayName ?: "Friend",
                                            language = language,
                                            strings = strings,
                                            searchQuery = homeSearch,
                                            onSearchQueryChange = viewModel::setHomeSearchQuery,
                                            onLanguageToggle = {
                                                viewModel.setLanguage(if (language == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN)
                                            },
                                            medicines = medicines,
                                            blogs = blogs,
                                            blogCategories = blogCategories,
                                            bookmarkedIds = bookmarkedIds,
                                            onMedicineClick = { selectedMedicine = it },
                                            onBlogClick = { selectedBlog = it },
                                            onBookmarkToggle = viewModel::toggleBookmark,
                                            onOpenMedicinesTab = { activeTab = 1 },
                                            onOpenBlogsTab = { catId ->
                                                viewModel.setSelectedBlogCategory(catId)
                                                viewModel.setShowSavedOnly(false)
                                                activeTab = 2
                                            },
                                        )

                                        1 -> MedicinesScreen(
                                            language = language,
                                            strings = strings,
                                            searchQuery = medSearch,
                                            onSearchQueryChange = viewModel::setMedicineSearchQuery,
                                            selectedCategoryId = selectedMedCat,
                                            onCategorySelect = viewModel::setSelectedMedicineCategory,
                                            categories = medCategories,
                                            medicines = medicines,
                                            isUsingCloud = isUsingCloud,
                                            onMedicineClick = { selectedMedicine = it },
                                        )

                                        2 -> BlogsScreen(
                                            language = language,
                                            strings = strings,
                                            searchQuery = blogSearch,
                                            onSearchQueryChange = viewModel::setBlogSearchQuery,
                                            selectedCategoryId = selectedBlogCat,
                                            onCategorySelect = viewModel::setSelectedBlogCategory,
                                            showSavedOnly = showSavedOnly,
                                            onShowSavedOnlyChange = viewModel::setShowSavedOnly,
                                            categories = blogCategories,
                                            blogs = blogs,
                                            bookmarkedIds = bookmarkedIds,
                                            isUsingCloud = isUsingCloud,
                                            onBlogClick = { selectedBlog = it },
                                            onBookmarkToggle = viewModel::toggleBookmark,
                                        )

                                        3 -> ProfileScreen(
                                            displayName = userProfile?.displayName ?: currentUser.displayName ?: "MedHealth User",
                                            email = userProfile?.email ?: currentUser.email ?: "",
                                            photoUrl = userProfile?.photoUrl?.takeIf { it.isNotBlank() } ?: currentUser.photoUrl?.toString(),
                                            isAdmin = isAdmin,
                                            language = language,
                                            strings = strings,
                                            bookmarks = bookmarks,
                                            allBlogs = blogs,
                                            onLanguageSelect = viewModel::setLanguage,
                                            onUpdateDisplayName = viewModel::updateDisplayName,
                                            onOpenSavedBlog = { selectedBlog = it },
                                            onRemoveBookmark = { bm ->
                                                val stub = blogs.firstOrNull { it.id == bm.blogId }
                                                    ?: HealthBlog(id = bm.blogId, titleEn = bm.titleEn, titleHi = bm.titleHi)
                                                viewModel.toggleBookmark(stub)
                                            },
                                            onOpenAdminPanel = { showAdminPanel = true },
                                            onSignOut = {
                                                signOutWithCleanup(credentialManager, scope)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
