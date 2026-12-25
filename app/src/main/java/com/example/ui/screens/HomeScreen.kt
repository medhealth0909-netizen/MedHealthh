package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.Category
import com.example.data.HealthBlog
import com.example.data.Medicine
import com.example.ui.components.BlogCard
import com.example.ui.components.EditorialImage
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MedHealthLogoHeader
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.MedicineCard
import com.example.ui.components.SearchBarField
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryIconFor
import com.example.ui.strings.MedHealthStrings

@Composable
fun HomeScreen(
    userName: String,
    language: AppLanguage,
    strings: MedHealthStrings,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLanguageToggle: () -> Unit,
    medicines: List<Medicine>,
    blogs: List<HealthBlog>,
    blogCategories: List<Category>,
    bookmarkedIds: Set<String>,
    onMedicineClick: (Medicine) -> Unit,
    onBlogClick: (HealthBlog) -> Unit,
    onBookmarkToggle: (HealthBlog) -> Unit,
    onOpenMedicinesTab: () -> Unit,
    onOpenBlogsTab: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstName = remember(userName) {
        userName.trim().substringBefore(" ").ifBlank { "Friend" }
    }
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_wellness) else null
    val query = searchQuery.trim().lowercase()

    val matchingMeds = remember(medicines, query) {
        if (query.isEmpty()) emptyList()
        else medicines.filter {
            it.nameEn.lowercase().contains(query) ||
                it.nameHi.lowercase().contains(query) ||
                it.categoryEn.lowercase().contains(query) ||
                it.categoryHi.lowercase().contains(query) ||
                it.usesEn.lowercase().contains(query) ||
                it.usesHi.lowercase().contains(query)
        }
    }
    val matchingBlogs = remember(blogs, query) {
        if (query.isEmpty()) emptyList()
        else blogs.filter {
            it.titleEn.lowercase().contains(query) ||
                it.titleHi.lowercase().contains(query) ||
                it.categoryEn.lowercase().contains(query) ||
                it.categoryHi.lowercase().contains(query) ||
                it.summaryEn.lowercase().contains(query) ||
                it.summaryHi.lowercase().contains(query)
        }
    }

    val featuredBlogs = remember(blogs) {
        blogs.filter { it.featured }.ifEmpty { blogs.take(3) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Brand Logo + Language Switch Header
        item {
            MedHealthLogoHeader(
                strings = strings,
                language = language,
                onLanguageToggle = onLanguageToggle,
            )
        }

        // Greeting + Search Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (language == AppLanguage.HI) "नमस्ते, $firstName 👋" else "Hello, $firstName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SearchBarField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = strings.searchPlaceholder,
                    testTag = "home_search_input",
                )
            }
        }

        if (query.isNotEmpty()) {
            // Live unified search results across medicines & health blogs
            item {
                Text(
                    text = "${strings.searchResultsFor} \"$searchQuery\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (matchingMeds.isEmpty() && matchingBlogs.isEmpty()) {
                item {
                    EmptyStateView(
                        title = strings.noResultsTitle,
                        body = strings.noResultsBody,
                    )
                }
            } else {
                if (matchingMeds.isNotEmpty()) {
                    item {
                        SectionHeader(title = strings.sectionMedicineInfo)
                    }
                    items(matchingMeds, key = { "search_med_${it.id}" }) { med ->
                        MedicineCard(
                            medicine = med,
                            language = language,
                            onClick = { onMedicineClick(med) },
                        )
                    }
                }
                if (matchingBlogs.isNotEmpty()) {
                    item {
                        SectionHeader(title = strings.sectionHealthBlogs)
                    }
                    items(matchingBlogs, key = { "search_blog_${it.id}" }) { blog ->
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
            }
        } else {
            // Hero Wellness Banner Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(186.dp)) {
                        AsyncImage(
                            model = R.drawable.img_hero_wellness,
                            contentDescription = "MedHealth wellness hero banner",
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.1f),
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .padding(18.dp)
                                .align(Alignment.CenterStart),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = strings.heroBannerTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.heroBannerSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenMedicinesTab,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.height(48.dp).testTag("hero_explore_meds_btn"),
                                ) {
                                    Icon(Icons.Filled.Medication, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.heroExploreMeds, style = MaterialTheme.typography.labelMedium)
                                }
                                FilledTonalButton(
                                    onClick = { onOpenBlogsTab("all") },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.height(48.dp).testTag("hero_read_blogs_btn"),
                                ) {
                                    Icon(Icons.Filled.MenuBook, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.heroReadBlogs, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // Fitness & Nutrition Categories Quick Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = strings.sectionCategories,
                        actionLabel = strings.viewAll,
                        onActionClick = { onOpenBlogsTab("all") },
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(blogCategories, key = { it.id }) { cat ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                modifier = Modifier
                                    .width(128.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenBlogsTab(cat.id) }
                                    .testTag("home_cat_${cat.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    horizontalAlignment = Alignment.Start,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = categoryIconFor(cat.iconKey),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Text(
                                        text = cat.name(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Featured Health Articles Horizontal Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = strings.sectionFeaturedArticles,
                        actionLabel = strings.viewAll,
                        onActionClick = { onOpenBlogsTab("all") },
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(featuredBlogs, key = { "feat_${it.id}" }) { blog ->
                            FeaturedBlogTile(
                                blog = blog,
                                language = language,
                                strings = strings,
                                isBookmarked = bookmarkedIds.contains(blog.id),
                                onBookmarkToggle = { onBookmarkToggle(blog) },
                                onClick = { onBlogClick(blog) },
                            )
                        }
                    }
                }
            }

            // Medicine Information Preview Section
            item {
                SectionHeader(
                    title = strings.sectionMedicineInfo,
                    actionLabel = strings.viewAll,
                    onActionClick = onOpenMedicinesTab,
                )
            }
            items(medicines.take(3), key = { "home_med_${it.id}" }) { med ->
                MedicineCard(
                    medicine = med,
                    language = language,
                    onClick = { onMedicineClick(med) },
                )
            }

            // Latest Health Blogs Section
            item {
                SectionHeader(
                    title = strings.sectionHealthBlogs,
                    actionLabel = strings.viewAll,
                    onActionClick = { onOpenBlogsTab("all") },
                )
            }
            items(blogs.take(3), key = { "home_blog_${it.id}" }) { blog ->
                BlogCard(
                    blog = blog,
                    language = language,
                    strings = strings,
                    isBookmarked = bookmarkedIds.contains(blog.id),
                    onBookmarkToggle = { onBookmarkToggle(blog) },
                    onClick = { onBlogClick(blog) },
                )
            }

            // Medical Disclaimer Footer
            item {
                MedicalDisclaimerBanner(
                    title = strings.medicalDisclaimerTitle,
                    body = strings.medicalDisclaimerBody,
                )
            }
        }
    }
}

@Composable
private fun FeaturedBlogTile(
    blog: HealthBlog,
    language: AppLanguage,
    strings: MedHealthStrings,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .width(268.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("featured_blog_${blog.id}"),
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                EditorialImage(
                    imageKey = blog.imageKey,
                    contentDescription = blog.title(language),
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp).align(Alignment.TopStart),
                ) {
                    Text(
                        text = blog.category(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = blog.title(language),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onBookmarkToggle) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "${blog.readTimeMinutes} ${strings.minRead}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
