package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.Category
import com.example.data.HealthBlog
import com.example.data.Medicine
import com.example.data.StarterContent
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.categoryIconFor
import com.example.ui.strings.MedHealthStrings

@Composable
fun AdminPanelScreen(
    language: AppLanguage,
    strings: MedHealthStrings,
    currentAdminUid: String,
    isBusy: Boolean,
    medicines: List<Medicine>,
    blogs: List<HealthBlog>,
    categories: List<Category>,
    users: List<UserProfile>,
    onBack: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveMedicine: (Medicine, () -> Unit) -> Unit,
    onDeleteMedicine: (String) -> Unit,
    onSaveBlog: (HealthBlog, () -> Unit) -> Unit,
    onDeleteBlog: (String) -> Unit,
    onSaveCategory: (Category, () -> Unit) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onToggleUserAdmin: (UserProfile, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingMedicine by remember { mutableStateOf<Medicine?>(null) }
    var showMedicineDialog by remember { mutableStateOf(false) }

    var editingBlog by remember { mutableStateOf<HealthBlog?>(null) }
    var showBlogDialog by remember { mutableStateOf(false) }

    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    var pendingDeleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val medCategories = remember(categories) {
        val cloud = categories.filter { it.scope == "medicine" }
        cloud.ifEmpty { StarterContent.categories.filter { it.scope == "medicine" } }
    }
    val blogCategories = remember(categories) {
        val cloud = categories.filter { it.scope == "blog" }
        cloud.ifEmpty { StarterContent.categories.filter { it.scope == "blog" } }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                        }
                        Icon(
                            Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.adminTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (isBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    PrimaryTabRow(selectedTabIndex = selectedTab) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(strings.adminMedicinesTab, maxLines = 1) })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(strings.adminBlogsTab, maxLines = 1) })
                        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(strings.adminCategoriesTab, maxLines = 1) })
                        Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text(strings.adminUsersTab, maxLines = 1) })
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab in 0..2) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> {
                                editingMedicine = null
                                showMedicineDialog = true
                            }
                            1 -> {
                                editingBlog = null
                                showBlogDialog = true
                            }
                            2 -> {
                                editingCategory = null
                                showCategoryDialog = true
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("admin_add_fab"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add item")
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // KPI Summary Strip + Starter Catalog Sync Button
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KpiTile(strings.totalMeds, medicines.size.toString(), Modifier.weight(1f))
                        KpiTile(strings.totalBlogs, blogs.size.toString(), Modifier.weight(1f))
                        KpiTile(strings.totalCategories, categories.size.toString(), Modifier.weight(1f))
                        KpiTile(strings.totalUsers, users.size.toString(), Modifier.weight(1f))
                    }
                    if (medicines.isEmpty() || blogs.isEmpty() || categories.isEmpty()) {
                        Button(
                            onClick = onSeedCatalog,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_seed_catalog_btn"),
                        ) {
                            Icon(Icons.Filled.CloudUpload, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.seedCatalogButton)
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (medicines.isEmpty()) {
                        item { EmptyStateView(strings.totalMeds, strings.seedCatalogButton) }
                    } else {
                        items(medicines, key = { it.id }) { med ->
                            AdminRowCard(
                                title = med.name(language),
                                subtitle = "${med.category(language)} • ${if (med.status == "published") strings.statusPublished else strings.statusDraft}",
                                onEdit = {
                                    editingMedicine = med
                                    showMedicineDialog = true
                                },
                                onDelete = {
                                    pendingDeleteAction = { onDeleteMedicine(med.id) }
                                },
                            )
                        }
                    }
                }

                1 -> {
                    if (blogs.isEmpty()) {
                        item { EmptyStateView(strings.totalBlogs, strings.seedCatalogButton) }
                    } else {
                        items(blogs, key = { it.id }) { blog ->
                            AdminRowCard(
                                title = blog.title(language),
                                subtitle = "${blog.category(language)} • ${if (blog.status == "published") strings.statusPublished else strings.statusDraft}${if (blog.featured) " • ★" else ""}",
                                onEdit = {
                                    editingBlog = blog
                                    showBlogDialog = true
                                },
                                onDelete = {
                                    pendingDeleteAction = { onDeleteBlog(blog.id) }
                                },
                            )
                        }
                    }
                }

                2 -> {
                    if (categories.isEmpty()) {
                        item { EmptyStateView(strings.totalCategories, strings.seedCatalogButton) }
                    } else {
                        items(categories, key = { it.id }) { cat ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(categoryIconFor(cat.iconKey), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name(language), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(cat.scope.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    IconButton(onClick = {
                                        editingCategory = cat
                                        showCategoryDialog = true
                                    }) {
                                        Icon(Icons.Filled.Edit, strings.edit, tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        pendingDeleteAction = { onDeleteCategory(cat.id) }
                                    }) {
                                        Icon(Icons.Filled.Delete, strings.delete, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    if (users.isEmpty()) {
                        item { EmptyStateView(strings.totalUsers, strings.loading, Icons.Filled.Person) }
                    } else {
                        items(users, key = { it.userId.ifBlank { it.id } }) { user ->
                            val isSelf = user.userId == currentAdminUid || user.id == currentAdminUid
                            val isUserAdmin = user.role == "admin"
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            user.displayName.take(1).uppercase().ifBlank { "U" },
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.displayName.ifBlank { "User" }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = if (isUserAdmin) strings.roleAdmin else strings.roleUser,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isUserAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    if (!isSelf && !user.email.equals("medhealth0909@gmail.com", ignoreCase = true)) {
                                        OutlinedButton(
                                            onClick = { onToggleUserAdmin(user, !isUserAdmin) },
                                            enabled = !isBusy,
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text(
                                                if (isUserAdmin) strings.removeAdmin else strings.makeAdmin,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showMedicineDialog) {
        MedicineEditorDialog(
            initial = editingMedicine,
            categories = medCategories,
            language = language,
            strings = strings,
            onDismiss = { showMedicineDialog = false },
            onSave = { med ->
                onSaveMedicine(med) { showMedicineDialog = false }
            },
        )
    }

    if (showBlogDialog) {
        BlogEditorDialog(
            initial = editingBlog,
            categories = blogCategories,
            language = language,
            strings = strings,
            onDismiss = { showBlogDialog = false },
            onSave = { blog ->
                onSaveBlog(blog) { showBlogDialog = false }
            },
        )
    }

    if (showCategoryDialog) {
        CategoryEditorDialog(
            initial = editingCategory,
            strings = strings,
            onDismiss = { showCategoryDialog = false },
            onSave = { cat ->
                onSaveCategory(cat) { showCategoryDialog = false }
            },
        )
    }

    pendingDeleteAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAction = null },
            title = { Text(strings.confirmDeleteTitle) },
            text = { Text(strings.confirmDeleteBody) },
            confirmButton = {
                Button(
                    onClick = {
                        action()
                        pendingDeleteAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAction = null }) { Text(strings.cancel) }
            },
        )
    }
}

@Composable
private fun KpiTile(label: String, count: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(count, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AdminRowCard(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
