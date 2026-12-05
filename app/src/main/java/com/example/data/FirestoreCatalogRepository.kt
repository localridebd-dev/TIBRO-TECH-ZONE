package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

private const val BOOTSTRAPPED_ADMIN_EMAIL = "ariyanrakibtibro@gmail.com"
private const val CATALOG_STATE_DOC = "catalog_state"

class FirestoreCatalogRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun requireAdminUid(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Please sign in with an authorized Google Admin account.")
        return user.uid
    }

    suspend fun checkAdminAccess(user: FirebaseUser?): Boolean {
        if (user == null) return false
        val email = user.email?.trim()?.lowercase()
        if (email == BOOTSTRAPPED_ADMIN_EMAIL && user.isEmailVerified) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    fun observeApps(): Flow<List<MarketplaceApp>> = flow {
        val path = "apps"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            FirestoreAppDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toMarketplaceApp()
                    }.sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCategories(): Flow<List<ManagedCategory>> = flow {
        val path = "categories"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            FirestoreCategoryDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toManagedCategory()
                    }.sortedWith(compareBy<ManagedCategory> { it.sortOrder }.thenBy { it.name.lowercase() })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCatalogSeeded(): Flow<Boolean> = flow {
        val path = "metadata/$CATALOG_STATE_DOC"
        emitAll(
            db.collection("metadata").document(CATALOG_STATE_DOC)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        false
                    } else {
                        snapshot.toObject(
                            FirestoreCatalogStateDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.seeded ?: false
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDemoCatalogSeededIfNeeded(): Result<Unit> {
        val path = "metadata/$CATALOG_STATE_DOC"
        return try {
            val uid = requireAdminUid()
            val stateRef = db.collection("metadata").document(CATALOG_STATE_DOC)
            val stateSnap = stateRef.get().await()
            val alreadySeeded = stateSnap.exists() && (stateSnap.getBoolean("seeded") == true)
            if (!alreadySeeded) {
                seedDemoEntitiesInternal(uid = uid, overwriteExisting = false)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreDemoCatalog(): Result<Unit> {
        val path = "metadata/$CATALOG_STATE_DOC"
        return try {
            val uid = requireAdminUid()
            seedDemoEntitiesInternal(uid = uid, overwriteExisting = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedDemoEntitiesInternal(uid: String, overwriteExisting: Boolean) {
        val existingApps = db.collection("apps").get().await().documents.map { it.id }.toSet()
        val existingCats = db.collection("categories").get().await().documents.map { it.id }.toSet()

        val batch = db.batch()
        defaultManagedCategories().forEach { category ->
            val catId = sanitizeFirestoreId(category.id, "cat")
            if (overwriteExisting || catId !in existingCats) {
                val catRef = db.collection("categories").document(catId)
                batch.set(catRef, category.toFirestoreCreateMap(uid))
            }
        }
        AppCatalogData.apps.forEach { demoApp ->
            val appId = sanitizeFirestoreId(demoApp.id, "app")
            if (overwriteExisting || appId !in existingApps) {
                val appRef = db.collection("apps").document(appId)
                batch.set(appRef, demoApp.toFirestoreCreateMap(uid))
            }
        }
        val stateRef = db.collection("metadata").document(CATALOG_STATE_DOC)
        batch.set(
            stateRef,
            mapOf(
                "seeded" to true,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun upsertApp(app: MarketplaceApp, isNew: Boolean): Result<String> {
        val cleanId = sanitizeFirestoreId(app.id.ifBlank { app.name }, "app")
        var docPath = "apps/$cleanId"
        return try {
            val uid = requireAdminUid()
            require(app.name.trim().length in 1..80) { "App name must be 1 to 80 characters." }
            require(app.developer.trim().length in 1..80) { "Developer name must be 1 to 80 characters." }
            require(app.packageName.trim().length in 1..150) { "Package ID must be 1 to 150 characters." }
            require(app.categoryName.trim().length in 1..60) { "Category must be 1 to 60 characters." }
            require(app.shortDescription.trim().length in 1..240) { "Short description must be 1 to 240 characters." }
            require(app.fullDescription.trim().length in 1..3000) { "Description must be 1 to 3000 characters." }
            require(app.version.trim().length in 1..40) { "Version must be 1 to 40 characters." }
            require(app.fileSize.trim().length in 1..30) { "File size must be 1 to 30 characters." }
            require(app.updatedDate.trim().length in 1..40) { "Update date must be 1 to 40 characters." }
            require(app.rating in 0.0..5.0) { "Rating must be between 0.0 and 5.0." }
            require(isValidHttpUrl(app.logoUrl)) { "Logo URL must start with https:// or http://." }
            require(isValidHttpUrl(app.apkDownloadUrl)) { "APK Download Link must start with https:// or http://." }

            ensureDemoCatalogSeededIfNeeded().getOrThrow()

            val docRef = db.collection("apps").document(cleanId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (isNew || !existing.exists()) {
                docRef.set(app.copy(id = cleanId).toFirestoreCreateMap(uid)).await()
            } else {
                docRef.update(app.copy(id = cleanId).toFirestoreUpdateMap()).await()
            }
            Result.success(cleanId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteApp(appId: String): Result<Unit> {
        val cleanId = sanitizeFirestoreId(appId, "app")
        val docPath = "apps/$cleanId"
        return try {
            requireAdminUid()
            ensureDemoCatalogSeededIfNeeded().getOrThrow()
            db.collection("apps").document(cleanId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllDemoApps(): Result<Int> {
        val path = "apps"
        return try {
            val uid = requireAdminUid()
            val stateRef = db.collection("metadata").document(CATALOG_STATE_DOC)
            val stateSnap = stateRef.get().await()
            if (!stateSnap.exists()) {
                // Only write categories & seeded=true without creating demo apps just to delete them
                val existingCats = db.collection("categories").get().await().documents.map { it.id }.toSet()
                val seedCatsBatch = db.batch()
                defaultManagedCategories().forEach { category ->
                    val catId = sanitizeFirestoreId(category.id, "cat")
                    if (catId !in existingCats) {
                        seedCatsBatch.set(
                            db.collection("categories").document(catId),
                            category.toFirestoreCreateMap(uid)
                        )
                    }
                }
                seedCatsBatch.set(
                    stateRef,
                    mapOf(
                        "seeded" to true,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                seedCatsBatch.commit().await()
            }

            val demoDocs = db.collection("apps").whereEqualTo("demoEntry", true).get().await().documents
            if (demoDocs.isEmpty()) {
                return Result.success(0)
            }
            demoDocs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }
            Result.success(demoDocs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCategory(category: ManagedCategory, isNew: Boolean): Result<String> {
        val cleanId = sanitizeFirestoreId(category.id.ifBlank { category.name }, "cat")
        var docPath = "categories/$cleanId"
        return try {
            val uid = requireAdminUid()
            require(category.name.trim().length in 1..60) { "Category name must be 1 to 60 characters." }
            require(category.tagline.trim().length in 1..160) { "Tagline must be 1 to 160 characters." }
            require(category.accentColorHex.matches(Regex("^#[0-9a-fA-F]{3,8}$"))) {
                "Accent color must be a valid hex code (e.g. #22FF66)."
            }

            ensureDemoCatalogSeededIfNeeded().getOrThrow()

            val docRef = db.collection("categories").document(cleanId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (isNew || !existing.exists()) {
                docRef.set(category.copy(id = cleanId).toFirestoreCreateMap(uid)).await()
            } else {
                docRef.update(category.copy(id = cleanId).toFirestoreUpdateMap()).await()
            }
            Result.success(cleanId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val cleanId = sanitizeFirestoreId(categoryId, "cat")
        val docPath = "categories/$cleanId"
        return try {
            requireAdminUid()
            ensureDemoCatalogSeededIfNeeded().getOrThrow()
            db.collection("categories").document(cleanId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
