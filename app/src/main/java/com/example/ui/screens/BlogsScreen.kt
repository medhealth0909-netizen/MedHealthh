package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.Category
import com.example.data.HealthBlog
import com.example.ui.components.BlogCard
import com.example.ui.components.CategoryChipRow
import com.example.ui.components.EditorialImage
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SearchBarField
import com.example.ui.strings.MedHealthStrings

@Composable
fun BlogsScreen(
    language: AppLanguage,
    strings: MedHealthStrings,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryId: String,
    onCategorySelect: (String) -> Unit,
    showSavedOnly: Boolean,
    onShowSavedOnlyChange: (Boolean) -> Unit,
    categories: List<Category>,
    blogs: List<HealthBlog>,
    bookmarkedIds: Set<String>,
    isUsingCloud: Boolean,
    onBlogClick: (HealthBlog) -> Unit,
    onBookmarkToggle: (HealthBlog) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filtered = remember(blogs, searchQuery, selectedCategoryId, showSavedOnly, bookmarkedIds) {
        val q = searchQuery.trim().lowercase()
        blogs.filter { blog ->
            val savedMatch = !showSavedOnly || bookmarkedIds.contains(blog.id)
            val catMatch = selectedCategoryId == "all" || blog.categoryId == selectedCategoryId
            val textMatch = q.isEmpty() ||
                blog.titleEn.lowercase().contains(q) ||
                blog.titleHi.lowercase().contains(q) ||
                blog.summaryEn.lowercase().contains(q) ||
                blog.summaryHi.lowercase().contains(q) ||
                blog.categoryEn.lowercase().contains(q) ||
                blog.categoryHi.lowercase().contains(q)
            savedMatch && catMatch && textMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.sectionHealthBlogs,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isUsingCloud) strings.cloudSyncedNotice else strings.starterLibraryNotice,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // All vs Saved filter toggle
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showSavedOnly,
                    onClick = { onShowSavedOnlyChange(false) },
                    label = { Text(strings.allArticles) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.height(48.dp).testTag("blogs_filter_all"),
                )
                FilterChip(
                    selected = showSavedOnly,
                    onClick = { onShowSavedOnlyChange(true) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showSavedOnly) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("${strings.savedOnly} (${bookmarkedIds.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    modifier = Modifier.height(48.dp).testTag("blogs_filter_saved"),
                )
            }
        }

        item {
            SearchBarField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = strings.searchBlogsPlaceholder,
                testTag = "blogs_search_input",
            )
        }

        item {
            CategoryChipRow(
                allLabel = strings.allCategories,
                categories = categories,
                selectedCategoryId = selectedCategoryId,
                language = language,
                onSelect = onCategorySelect,
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = if (showSavedOnly) strings.savedArticlesTitle else strings.noResultsTitle,
                    body = if (showSavedOnly) strings.noSavedArticles else strings.noResultsBody,
                    icon = if (showSavedOnly) Icons.Outlined.BookmarkBorder else Icons.Filled.Eco,
                )
            }
        } else {
            items(filtered, key = { it.id }) { blog ->
                BlogCard(
                    blog = blog,
                    language = language,
                    strings = strings,
                    isBookmarked = bookmarkedIds.contains(blog.id),
                    onBookmarkToggle = { onBookmarkToggle(blog) },
                    onClick = { onBlogClick(blog) },
                )
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
fun BlogDetailScreen(
    blog: HealthBlog,
    language: AppLanguage,
    strings: MedHealthStrings,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val paragraphs = remember(blog, language) {
        blog.content(language).split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // Hero Image with Overlaid Action Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            ) {
                EditorialImage(
                    imageKey = blog.imageKey,
                    contentDescription = blog.title(language),
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0f),
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("blog_detail_back_btn")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.back,
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        ) {
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, blog.title(language))
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${blog.title(language)}\n\n${blog.summary(language)}\n\n— MedHealth (${strings.tagline})"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, strings.shareArticle))
                                },
                                modifier = Modifier.testTag("blog_detail_share_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = strings.shareArticle,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        ) {
                            IconButton(
                                onClick = onBookmarkToggle,
                                modifier = Modifier.testTag("blog_detail_bookmark_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // Editorial Content Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = blog.category(language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }

                Text(
                    text = blog.title(language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                )

                // Author & Read Time meta bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = blog.authorName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${blog.readTimeMinutes} ${strings.minRead}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Summary callout
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = blog.summary(language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }

                // Article paragraphs
                paragraphs.forEach { para ->
                    val isSubheading = para.endsWith(":") && para.length < 70
                    Text(
                        text = para,
                        style = if (isSubheading) {
                            MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        } else {
                            MaterialTheme.typography.bodyLarge
                        },
                        color = if (isSubheading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                    )
                }

                // Evidence-based wellness footer note
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = strings.evidenceBasedNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
