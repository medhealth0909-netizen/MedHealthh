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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.Category
import com.example.data.Medicine
import com.example.ui.components.CategoryChipRow
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.components.MedicineCard
import com.example.ui.components.SearchBarField
import com.example.ui.strings.MedHealthStrings
import com.example.ui.theme.DisclaimerBg
import com.example.ui.theme.DisclaimerIcon

@Composable
fun MedicinesScreen(
    language: AppLanguage,
    strings: MedHealthStrings,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryId: String,
    onCategorySelect: (String) -> Unit,
    categories: List<Category>,
    medicines: List<Medicine>,
    isUsingCloud: Boolean,
    onMedicineClick: (Medicine) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filtered = remember(medicines, searchQuery, selectedCategoryId) {
        val q = searchQuery.trim().lowercase()
        medicines.filter { med ->
            val catMatch = selectedCategoryId == "all" || med.categoryId == selectedCategoryId
            val textMatch = q.isEmpty() ||
                med.nameEn.lowercase().contains(q) ||
                med.nameHi.lowercase().contains(q) ||
                med.categoryEn.lowercase().contains(q) ||
                med.categoryHi.lowercase().contains(q) ||
                med.usesEn.lowercase().contains(q) ||
                med.usesHi.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.sectionMedicineInfo,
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

        // Prominent non-prescription medical disclaimer
        item {
            MedicalDisclaimerBanner(
                title = strings.medicalDisclaimerTitle,
                body = strings.medicalDisclaimerBody,
            )
        }

        item {
            SearchBarField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = strings.searchMedicinesPlaceholder,
                testTag = "medicines_search_input",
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
                    title = strings.noResultsTitle,
                    body = strings.noResultsBody,
                )
            }
        } else {
            items(filtered, key = { it.id }) { medicine ->
                MedicineCard(
                    medicine = medicine,
                    language = language,
                    onClick = { onMedicineClick(medicine) },
                )
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
fun MedicineDetailScreen(
    medicine: Medicine,
    language: AppLanguage,
    strings: MedHealthStrings,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top App Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("medicine_detail_back_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.back,
                    )
                }
                Text(
                    text = strings.sectionMedicineInfo,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Medication,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = medicine.name(language),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Text(
                                text = medicine.category(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Always show medical disclaimer
            MedicalDisclaimerBanner(
                title = strings.medicalDisclaimerTitle,
                body = strings.medicalDisclaimerBody,
            )

            InfoSectionCard(
                title = strings.generalUses,
                body = medicine.uses(language),
                icon = Icons.Filled.Info,
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surface,
            )

            InfoSectionCard(
                title = strings.commonSideEffects,
                body = medicine.sideEffects(language),
                icon = Icons.Filled.Warning,
                accentColor = DisclaimerIcon,
                containerColor = DisclaimerBg.copy(alpha = 0.55f),
            )

            InfoSectionCard(
                title = strings.precautionsWarnings,
                body = medicine.precautions(language),
                icon = Icons.Filled.Shield,
                accentColor = MaterialTheme.colorScheme.secondary,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            )

            InfoSectionCard(
                title = strings.safeMedicineUse,
                body = medicine.safeUse(language),
                icon = Icons.Filled.CheckCircle,
                accentColor = MaterialTheme.colorScheme.tertiary,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoSectionCard(
    title: String,
    body: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
