package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

private const val BOOTSTRAP_ADMIN_EMAIL = "medhealth0909@gmail.com"

class MedHealthRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- User Profile & Admin Role ---

    suspend fun syncUserProfile(user: FirebaseUser, preferredLanguage: AppLanguage): Result<Unit> {
        val docRef = db.collection("users").document(user.uid)
        return try {
            val snap = docRef.get().await()
            val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: "MedHealth User").take(100)
            val safeEmail = (user.email ?: "user@medhealth.app").take(200)
            if (!snap.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", user.uid)
                    put("displayName", safeName)
                    put("email", safeEmail)
                    user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }?.let {
                        put("photoUrl", it)
                    }
                    put("language", preferredLanguage.code)
                    put("role", "user") // Never self-assign admin; rules verify bootstrap email or /admins/{uid}
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "language" to preferredLanguage.code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }?.let {
                    updates["photoUrl"] = it
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                logIfStillSignedIn(error, userId, OperationType.GET, "users/$userId")
                throw error
            }

    fun observeIsAdmin(userId: String, email: String?, emailVerified: Boolean): Flow<Boolean> {
        val isBootstrap = emailVerified && email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
        return db.collection("admins").document(userId)
            .snapshots()
            .map { snapshot -> isBootstrap || snapshot.exists() }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(isBootstrap)
            }
    }

    suspend fun updateUserLanguage(userId: String, language: AppLanguage): Result<Unit> {
        val docRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            docRef.update(
                mapOf(
                    "language" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(userId: String, newName: String): Result<Unit> {
        val docRef = db.collection("users").document(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val trimmed = newName.trim().take(100)
            require(trimmed.isNotEmpty()) { "Display name cannot be empty." }
            docRef.update(
                mapOf(
                    "displayName" to trimmed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Public Catalog Reads (aligned strictly with firestore.rules status == 'published') ---

    fun observePublishedMedicines(uid: String): Flow<List<Medicine>> =
        db.collection("medicines")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Medicine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.nameEn.lowercase() }
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "medicines")
                throw error
            }

    fun observePublishedBlogs(uid: String): Flow<List<HealthBlog>> =
        db.collection("blogs")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(HealthBlog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareByDescending<HealthBlog> { it.featured }.thenByDescending { it.createdAt?.seconds ?: 0L })
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "blogs")
                throw error
            }

    fun observePublishedCategories(uid: String): Flow<List<Category>> =
        db.collection("categories")
            .whereEqualTo("status", "published")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayOrder }
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "categories")
                throw error
            }

    // --- User Bookmarks ---

    fun observeBookmarks(userId: String): Flow<List<BookmarkItem>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BookmarkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logIfStillSignedIn(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun toggleBookmark(userId: String, blog: HealthBlog, save: Boolean): Result<Unit> {
        val safeBlogId = sanitizeId(blog.id)
        val docRef = db.collection("users").document(userId).collection("bookmarks").document(safeBlogId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            if (save) {
                val payload = mapOf(
                    "blogId" to safeBlogId,
                    "titleEn" to blog.titleEn.ifBlank { "Health Article" }.take(200),
                    "titleHi" to blog.titleHi.ifBlank { blog.titleEn.ifBlank { "स्वास्थ्य लेख" } }.take(200),
                    "categoryEn" to blog.categoryEn.ifBlank { "Wellness" }.take(100),
                    "categoryHi" to blog.categoryHi.ifBlank { blog.categoryEn.ifBlank { "स्वास्थ्य" } }.take(100),
                    "imageKey" to blog.imageKey.ifBlank { "wellness" }.take(500),
                    "readTimeMinutes" to blog.readTimeMinutes.coerceIn(1L, 120L),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (save) OperationType.CREATE else OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- Admin Streams ---

    fun observeAllMedicinesAdmin(uid: String): Flow<List<Medicine>> =
        db.collection("medicines")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Medicine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.nameEn.lowercase() }
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "medicines")
                throw error
            }

    fun observeAllBlogsAdmin(uid: String): Flow<List<HealthBlog>> =
        db.collection("blogs")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(HealthBlog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "blogs")
                throw error
            }

    fun observeAllCategoriesAdmin(uid: String): Flow<List<Category>> =
        db.collection("categories")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<Category> { it.scope }.thenBy { it.displayOrder })
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "categories")
                throw error
            }

    fun observeAllUsersAdmin(uid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayName.lowercase() }
            }
            .catch { error ->
                logIfStillSignedIn(error, uid, OperationType.LIST, "users")
                throw error
            }

    // --- Admin Mutations ---

    suspend fun upsertMedicine(medicine: Medicine): Result<Unit> {
        val isNew = medicine.id.isBlank()
        val docRef = if (isNew) db.collection("medicines").document() else db.collection("medicines").document(sanitizeId(medicine.id))
        return try {
            requireUserId()
            val status = if (medicine.status == "draft") "draft" else "published"
            if (isNew) {
                val payload = mapOf(
                    "nameEn" to medicine.nameEn.trim().take(120),
                    "nameHi" to medicine.nameHi.trim().ifBlank { medicine.nameEn.trim() }.take(120),
                    "categoryId" to sanitizeId(medicine.categoryId),
                    "categoryEn" to medicine.categoryEn.trim().take(80),
                    "categoryHi" to medicine.categoryHi.trim().ifBlank { medicine.categoryEn.trim() }.take(80),
                    "usesEn" to medicine.usesEn.trim().take(1200),
                    "usesHi" to medicine.usesHi.trim().ifBlank { medicine.usesEn.trim() }.take(1200),
                    "sideEffectsEn" to medicine.sideEffectsEn.trim().take(1000),
                    "sideEffectsHi" to medicine.sideEffectsHi.trim().ifBlank { medicine.sideEffectsEn.trim() }.take(1000),
                    "precautionsEn" to medicine.precautionsEn.trim().take(1200),
                    "precautionsHi" to medicine.precautionsHi.trim().ifBlank { medicine.precautionsEn.trim() }.take(1200),
                    "safeUseEn" to medicine.safeUseEn.trim().take(1200),
                    "safeUseHi" to medicine.safeUseHi.trim().ifBlank { medicine.safeUseEn.trim() }.take(1200),
                    "status" to status,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else {
                val existingSnap = docRef.get().await()
                if (!existingSnap.exists()) {
                    return upsertMedicine(medicine.copy(id = ""))
                }
                val updates = mapOf(
                    "nameEn" to medicine.nameEn.trim().take(120),
                    "nameHi" to medicine.nameHi.trim().ifBlank { medicine.nameEn.trim() }.take(120),
                    "categoryId" to sanitizeId(medicine.categoryId),
                    "categoryEn" to medicine.categoryEn.trim().take(80),
                    "categoryHi" to medicine.categoryHi.trim().ifBlank { medicine.categoryEn.trim() }.take(80),
                    "usesEn" to medicine.usesEn.trim().take(1200),
                    "usesHi" to medicine.usesHi.trim().ifBlank { medicine.usesEn.trim() }.take(1200),
                    "sideEffectsEn" to medicine.sideEffectsEn.trim().take(1000),
                    "sideEffectsHi" to medicine.sideEffectsHi.trim().ifBlank { medicine.sideEffectsEn.trim() }.take(1000),
                    "precautionsEn" to medicine.precautionsEn.trim().take(1200),
                    "precautionsHi" to medicine.precautionsHi.trim().ifBlank { medicine.precautionsEn.trim() }.take(1200),
                    "safeUseEn" to medicine.safeUseEn.trim().take(1200),
                    "safeUseHi" to medicine.safeUseHi.trim().ifBlank { medicine.safeUseEn.trim() }.take(1200),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMedicine(medicineId: String): Result<Unit> {
        val docRef = db.collection("medicines").document(sanitizeId(medicineId))
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun upsertBlog(blog: HealthBlog): Result<Unit> {
        val isNew = blog.id.isBlank()
        val docRef = if (isNew) db.collection("blogs").document() else db.collection("blogs").document(sanitizeId(blog.id))
        return try {
            requireUserId()
            val status = if (blog.status == "draft") "draft" else "published"
            val fields = mapOf(
                "titleEn" to blog.titleEn.trim().take(160),
                "titleHi" to blog.titleHi.trim().ifBlank { blog.titleEn.trim() }.take(160),
                "summaryEn" to blog.summaryEn.trim().take(400),
                "summaryHi" to blog.summaryHi.trim().ifBlank { blog.summaryEn.trim() }.take(400),
                "contentEn" to blog.contentEn.trim().take(10000),
                "contentHi" to blog.contentHi.trim().ifBlank { blog.contentEn.trim() }.take(10000),
                "categoryId" to sanitizeId(blog.categoryId),
                "categoryEn" to blog.categoryEn.trim().take(80),
                "categoryHi" to blog.categoryHi.trim().ifBlank { blog.categoryEn.trim() }.take(80),
                "authorName" to blog.authorName.trim().ifBlank { "MedHealth Clinical Team" }.take(80),
                "imageKey" to blog.imageKey.trim().ifBlank { "wellness" }.take(500),
                "readTimeMinutes" to blog.readTimeMinutes.coerceIn(1L, 120L),
                "featured" to blog.featured,
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isNew) {
                docRef.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    docRef.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
                } else {
                    docRef.update(fields).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteBlog(blogId: String): Result<Unit> {
        val docRef = db.collection("blogs").document(sanitizeId(blogId))
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun upsertCategory(category: Category): Result<Unit> {
        val isNew = category.id.isBlank()
        val docRef = if (isNew) db.collection("categories").document() else db.collection("categories").document(sanitizeId(category.id))
        return try {
            requireUserId()
            val scope = if (category.scope == "medicine") "medicine" else "blog"
            val status = if (category.status == "archived") "archived" else "published"
            val fields = mapOf(
                "nameEn" to category.nameEn.trim().take(80),
                "nameHi" to category.nameHi.trim().ifBlank { category.nameEn.trim() }.take(80),
                "scope" to scope,
                "iconKey" to category.iconKey.ifBlank { "favorite" }.take(40),
                "displayOrder" to category.displayOrder.coerceIn(0L, 500L),
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (isNew) {
                docRef.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    docRef.set(fields + ("createdAt" to FieldValue.serverTimestamp())).await()
                } else {
                    docRef.update(fields).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val docRef = db.collection("categories").document(sanitizeId(categoryId))
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun setUserAdminRole(target: UserProfile, makeAdmin: Boolean): Result<Unit> {
        val targetUid = sanitizeId(target.userId.ifBlank { target.id })
        val userRef = db.collection("users").document(targetUid)
        val adminRef = db.collection("admins").document(targetUid)
        return try {
            val actorUid = requireUserId()
            val batch = db.batch()
            if (makeAdmin) {
                batch.set(
                    adminRef,
                    mapOf(
                        "userId" to targetUid,
                        "email" to target.email.ifBlank { "admin@medhealth.app" }.take(200),
                        "grantedBy" to actorUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                batch.delete(adminRef)
            }
            batch.update(
                userRef,
                mapOf(
                    "role" to if (makeAdmin) "admin" else "user",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedStarterCatalogToCloud(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            StarterContent.categories.forEach { cat ->
                val ref = db.collection("categories").document(cat.id)
                batch.set(
                    ref,
                    mapOf(
                        "nameEn" to cat.nameEn,
                        "nameHi" to cat.nameHi,
                        "scope" to cat.scope,
                        "iconKey" to cat.iconKey,
                        "displayOrder" to cat.displayOrder,
                        "status" to "published",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            StarterContent.medicines.forEach { med ->
                val ref = db.collection("medicines").document(med.id)
                batch.set(
                    ref,
                    mapOf(
                        "nameEn" to med.nameEn,
                        "nameHi" to med.nameHi,
                        "categoryId" to med.categoryId,
                        "categoryEn" to med.categoryEn,
                        "categoryHi" to med.categoryHi,
                        "usesEn" to med.usesEn,
                        "usesHi" to med.usesHi,
                        "sideEffectsEn" to med.sideEffectsEn,
                        "sideEffectsHi" to med.sideEffectsHi,
                        "precautionsEn" to med.precautionsEn,
                        "precautionsHi" to med.precautionsHi,
                        "safeUseEn" to med.safeUseEn,
                        "safeUseHi" to med.safeUseHi,
                        "status" to "published",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            StarterContent.blogs.forEach { blog ->
                val ref = db.collection("blogs").document(blog.id)
                batch.set(
                    ref,
                    mapOf(
                        "titleEn" to blog.titleEn,
                        "titleHi" to blog.titleHi,
                        "summaryEn" to blog.summaryEn,
                        "summaryHi" to blog.summaryHi,
                        "contentEn" to blog.contentEn,
                        "contentHi" to blog.contentHi,
                        "categoryId" to blog.categoryId,
                        "categoryEn" to blog.categoryEn,
                        "categoryHi" to blog.categoryHi,
                        "authorName" to blog.authorName,
                        "imageKey" to blog.imageKey,
                        "readTimeMinutes" to blog.readTimeMinutes,
                        "featured" to blog.featured,
                        "status" to "published",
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
            handleFirestoreError(e, OperationType.WRITE, "seed_starter_catalog")
            Result.failure(e)
        }
    }

    private fun logIfStillSignedIn(error: Throwable, uid: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.ifBlank { "item_default" }.take(120)
    }
}
