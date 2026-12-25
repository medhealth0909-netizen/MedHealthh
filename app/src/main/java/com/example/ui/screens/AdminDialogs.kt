package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.Category
import com.example.data.HealthBlog
import com.example.data.Medicine
import com.example.ui.components.EditorialImage
import com.example.ui.strings.MedHealthStrings

@Composable
fun MedicineEditorDialog(
    initial: Medicine?,
    categories: List<Category>,
    language: AppLanguage,
    strings: MedHealthStrings,
    onDismiss: () -> Unit,
    onSave: (Medicine) -> Unit,
) {
    val defaultCat = categories.firstOrNull { it.id == initial?.categoryId } ?: categories.firstOrNull()
    var nameEn by remember { mutableStateOf(initial?.nameEn ?: "") }
    var nameHi by remember { mutableStateOf(initial?.nameHi ?: "") }
    var selectedCatId by remember { mutableStateOf(defaultCat?.id ?: "med_cat_pain") }
    var usesEn by remember { mutableStateOf(initial?.usesEn ?: "") }
    var usesHi by remember { mutableStateOf(initial?.usesHi ?: "") }
    var sideEffectsEn by remember { mutableStateOf(initial?.sideEffectsEn ?: "") }
    var sideEffectsHi by remember { mutableStateOf(initial?.sideEffectsHi ?: "") }
    var precautionsEn by remember { mutableStateOf(initial?.precautionsEn ?: "") }
    var precautionsHi by remember { mutableStateOf(initial?.precautionsHi ?: "") }
    var safeUseEn by remember { mutableStateOf(initial?.safeUseEn ?: "") }
    var safeUseHi by remember { mutableStateOf(initial?.safeUseHi ?: "") }
    var isPublished by remember { mutableStateOf((initial?.status ?: "published") == "published") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addMedicine else strings.editMedicine) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text(strings.fieldNameEn) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nameHi, { nameHi = it }, label = { Text(strings.fieldNameHi) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text(strings.fieldCategory, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.name(language)) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }

                OutlinedTextField(usesEn, { usesEn = it }, label = { Text(strings.fieldUsesEn) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(usesHi, { usesHi = it }, label = { Text(strings.fieldUsesHi) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(sideEffectsEn, { sideEffectsEn = it }, label = { Text(strings.fieldSideEffectsEn) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(sideEffectsHi, { sideEffectsHi = it }, label = { Text(strings.fieldSideEffectsHi) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(precautionsEn, { precautionsEn = it }, label = { Text(strings.fieldPrecautionsEn) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(precautionsHi, { precautionsHi = it }, label = { Text(strings.fieldPrecautionsHi) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(safeUseEn, { safeUseEn = it }, label = { Text(strings.fieldSafeUseEn) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(safeUseHi, { safeUseHi = it }, label = { Text(strings.fieldSafeUseHi) }, modifier = Modifier.fillMaxWidth(), minLines = 2)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(if (isPublished) strings.statusPublished else strings.statusDraft, style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }

                if (showError) {
                    Text(strings.validationRequired, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosenCat = categories.firstOrNull { it.id == selectedCatId }
                    if (nameEn.isBlank() || usesEn.isBlank() || sideEffectsEn.isBlank() || precautionsEn.isBlank() || safeUseEn.isBlank()) {
                        showError = true
                    } else {
                        showError = false
                        onSave(
                            Medicine(
                                id = initial?.id ?: "",
                                nameEn = nameEn.trim(),
                                nameHi = nameHi.trim().ifBlank { nameEn.trim() },
                                categoryId = chosenCat?.id ?: selectedCatId,
                                categoryEn = chosenCat?.nameEn ?: "General",
                                categoryHi = chosenCat?.nameHi ?: "सामान्य",
                                usesEn = usesEn.trim(),
                                usesHi = usesHi.trim().ifBlank { usesEn.trim() },
                                sideEffectsEn = sideEffectsEn.trim(),
                                sideEffectsHi = sideEffectsHi.trim().ifBlank { sideEffectsEn.trim() },
                                precautionsEn = precautionsEn.trim(),
                                precautionsHi = precautionsHi.trim().ifBlank { precautionsEn.trim() },
                                safeUseEn = safeUseEn.trim(),
                                safeUseHi = safeUseHi.trim().ifBlank { safeUseEn.trim() },
                                status = if (isPublished) "published" else "draft",
                                createdAt = initial?.createdAt,
                            )
                        )
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
fun BlogEditorDialog(
    initial: HealthBlog?,
    categories: List<Category>,
    language: AppLanguage,
    strings: MedHealthStrings,
    onDismiss: () -> Unit,
    onSave: (HealthBlog) -> Unit,
) {
    val defaultCat = categories.firstOrNull { it.id == initial?.categoryId } ?: categories.firstOrNull()
    var titleEn by remember { mutableStateOf(initial?.titleEn ?: "") }
    var titleHi by remember { mutableStateOf(initial?.titleHi ?: "") }
    var summaryEn by remember { mutableStateOf(initial?.summaryEn ?: "") }
    var summaryHi by remember { mutableStateOf(initial?.summaryHi ?: "") }
    var contentEn by remember { mutableStateOf(initial?.contentEn ?: "") }
    var contentHi by remember { mutableStateOf(initial?.contentHi ?: "") }
    var authorName by remember { mutableStateOf(initial?.authorName ?: "MedHealth Clinical Team") }
    var readTime by remember { mutableStateOf((initial?.readTimeMinutes ?: 5L).toString()) }
    var selectedCatId by remember { mutableStateOf(defaultCat?.id ?: "cat_fat_loss") }
    var imageKey by remember { mutableStateOf(initial?.imageKey ?: "metabolism") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var isPublished by remember { mutableStateOf((initial?.status ?: "published") == "published") }
    var showError by remember { mutableStateOf(false) }

    // Play-Policy Compliant Zero-Permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                pickedPhotoUri = uri
                imageKey = uri.toString()
            }
        },
    )

    val presetImages = listOf("metabolism" to "Nutrition", "fitness" to "Fitness", "sleep" to "Sleep", "wellness" to "Wellness")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addBlog else strings.editBlog) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Cover Image Preview & Zero-Permission Picker
                Text(strings.coverImagePreset, style = MaterialTheme.typography.labelLarge)
                if (pickedPhotoUri != null) {
                    AsyncImage(
                        model = pickedPhotoUri,
                        contentDescription = "Selected cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                    )
                } else {
                    EditorialImage(
                        imageKey = imageKey,
                        contentDescription = "Cover preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.selectCoverImage)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    presetImages.forEach { (key, label) ->
                        FilterChip(
                            selected = imageKey == key,
                            onClick = {
                                pickedPhotoUri = null
                                imageKey = key
                            },
                            label = { Text(label) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }

                OutlinedTextField(titleEn, { titleEn = it }, label = { Text(strings.fieldTitleEn) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleHi, { titleHi = it }, label = { Text(strings.fieldTitleHi) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text(strings.fieldCategory, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.name(language)) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }

                OutlinedTextField(summaryEn, { summaryEn = it }, label = { Text(strings.fieldSummaryEn) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(summaryHi, { summaryHi = it }, label = { Text(strings.fieldSummaryHi) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(contentEn, { contentEn = it }, label = { Text(strings.fieldContentEn) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                OutlinedTextField(contentHi, { contentHi = it }, label = { Text(strings.fieldContentHi) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                OutlinedTextField(authorName, { authorName = it }, label = { Text(strings.fieldAuthor) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(readTime, { readTime = it.filter(Char::isDigit) }, label = { Text(strings.fieldReadTime) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(strings.featuredToggle, style = MaterialTheme.typography.titleSmall)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(if (isPublished) strings.statusPublished else strings.statusDraft, style = MaterialTheme.typography.titleSmall)
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }

                if (showError) {
                    Text(strings.validationRequired, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosenCat = categories.firstOrNull { it.id == selectedCatId }
                    val minutes = readTime.toLongOrNull()?.coerceIn(1L, 120L) ?: 5L
                    if (titleEn.trim().length < 3 || summaryEn.trim().length < 5 || contentEn.trim().length < 10) {
                        showError = true
                    } else {
                        showError = false
                        onSave(
                            HealthBlog(
                                id = initial?.id ?: "",
                                titleEn = titleEn.trim(),
                                titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                                summaryEn = summaryEn.trim(),
                                summaryHi = summaryHi.trim().ifBlank { summaryEn.trim() },
                                contentEn = contentEn.trim(),
                                contentHi = contentHi.trim().ifBlank { contentEn.trim() },
                                categoryId = chosenCat?.id ?: selectedCatId,
                                categoryEn = chosenCat?.nameEn ?: "Wellness",
                                categoryHi = chosenCat?.nameHi ?: "स्वास्थ्य",
                                authorName = authorName.trim().ifBlank { "MedHealth Clinical Team" },
                                imageKey = imageKey.ifBlank { "wellness" }.take(500),
                                readTimeMinutes = minutes,
                                featured = featured,
                                status = if (isPublished) "published" else "draft",
                                createdAt = initial?.createdAt,
                            )
                        )
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
fun CategoryEditorDialog(
    initial: Category?,
    strings: MedHealthStrings,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit,
) {
    var nameEn by remember { mutableStateOf(initial?.nameEn ?: "") }
    var nameHi by remember { mutableStateOf(initial?.nameHi ?: "") }
    var scope by remember { mutableStateOf(initial?.scope ?: "blog") }
    var iconKey by remember { mutableStateOf(initial?.iconKey ?: "favorite") }
    var showError by remember { mutableStateOf(false) }

    val icons = listOf("local_fire_department", "restaurant", "directions_run", "monitor_weight", "bolt", "spa", "bedtime", "medication", "healing", "air")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addCategory else strings.editCategory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text(strings.fieldNameEn) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nameHi, { nameHi = it }, label = { Text(strings.fieldNameHi) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text(strings.fieldScope, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = scope == "blog",
                        onClick = { scope = "blog" },
                        label = { Text("Blog") },
                        modifier = Modifier.height(48.dp),
                    )
                    FilterChip(
                        selected = scope == "medicine",
                        onClick = { scope = "medicine" },
                        label = { Text("Medicine") },
                        modifier = Modifier.height(48.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    icons.forEach { key ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            label = { Text(key.substringBefore("_")) },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
                if (showError) {
                    Text(strings.validationRequired, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameEn.trim().length < 2) {
                        showError = true
                    } else {
                        showError = false
                        onSave(
                            Category(
                                id = initial?.id ?: "",
                                nameEn = nameEn.trim(),
                                nameHi = nameHi.trim().ifBlank { nameEn.trim() },
                                scope = scope,
                                iconKey = iconKey,
                                displayOrder = initial?.displayOrder ?: 10L,
                                status = "published",
                                createdAt = initial?.createdAt,
                            )
                        )
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}
