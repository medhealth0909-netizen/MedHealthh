package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String) {
    EN("en"),
    HI("hi");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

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
    val email: String = "",
    val photoUrl: String = "",
    val language: String = AppLanguage.EN.code,
    val role: String = "user",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val blogId: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val categoryEn: String = "",
    val categoryHi: String = "",
    val imageKey: String = "wellness",
    val readTimeMinutes: Long = 5L,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.HI) titleHi.ifBlank { titleEn } else titleEn
    fun category(lang: AppLanguage): String = if (lang == AppLanguage.HI) categoryHi.ifBlank { categoryEn } else categoryEn
}

@Keep
@IgnoreExtraProperties
data class Medicine(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val categoryId: String = "",
    val categoryEn: String = "",
    val categoryHi: String = "",
    val usesEn: String = "",
    val usesHi: String = "",
    val sideEffectsEn: String = "",
    val sideEffectsHi: String = "",
    val precautionsEn: String = "",
    val precautionsHi: String = "",
    val safeUseEn: String = "",
    val safeUseHi: String = "",
    val status: String = "published",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.HI) nameHi.ifBlank { nameEn } else nameEn
    fun category(lang: AppLanguage): String = if (lang == AppLanguage.HI) categoryHi.ifBlank { categoryEn } else categoryEn
    fun uses(lang: AppLanguage): String = if (lang == AppLanguage.HI) usesHi.ifBlank { usesEn } else usesEn
    fun sideEffects(lang: AppLanguage): String = if (lang == AppLanguage.HI) sideEffectsHi.ifBlank { sideEffectsEn } else sideEffectsEn
    fun precautions(lang: AppLanguage): String = if (lang == AppLanguage.HI) precautionsHi.ifBlank { precautionsEn } else precautionsEn
    fun safeUse(lang: AppLanguage): String = if (lang == AppLanguage.HI) safeUseHi.ifBlank { safeUseEn } else safeUseEn
}

@Keep
@IgnoreExtraProperties
data class HealthBlog(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleHi: String = "",
    val summaryEn: String = "",
    val summaryHi: String = "",
    val contentEn: String = "",
    val contentHi: String = "",
    val categoryId: String = "",
    val categoryEn: String = "",
    val categoryHi: String = "",
    val authorName: String = "MedHealth Clinical Team",
    val imageKey: String = "wellness",
    val readTimeMinutes: Long = 5L,
    val featured: Boolean = false,
    val status: String = "published",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.HI) titleHi.ifBlank { titleEn } else titleEn
    fun summary(lang: AppLanguage): String = if (lang == AppLanguage.HI) summaryHi.ifBlank { summaryEn } else summaryEn
    fun content(lang: AppLanguage): String = if (lang == AppLanguage.HI) contentHi.ifBlank { contentEn } else contentEn
    fun category(lang: AppLanguage): String = if (lang == AppLanguage.HI) categoryHi.ifBlank { categoryEn } else categoryEn
}

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameHi: String = "",
    val scope: String = "blog", // "blog" or "medicine"
    val iconKey: String = "favorite",
    val displayOrder: Long = 1L,
    val status: String = "published",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.HI) nameHi.ifBlank { nameEn } else nameEn
}

@Keep
@IgnoreExtraProperties
data class AdminGrant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)
