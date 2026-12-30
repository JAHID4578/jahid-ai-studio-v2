package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class UserAccessStatus(
    val active: Boolean = true,
    val blocked: Boolean = false,
    val blockReason: String = "",
    val isAdmin: Boolean = false,
) {
    val allowed: Boolean get() = isAdmin || (active && !blocked)
}

/**
 * Real-time Cloud Firestore repository bound explicitly to the named database
 * configured in res/values/firebase_applet_config.xml.
 */
class StudioFirestoreRepository(context: Context) {

    private val databaseId: String = context.getString(R.string.firestore_database_id)
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore")

    fun observePublishedPrompts(): Flow<List<FirestorePromptDoc>> {
        requireUserId()
        return firestore.collection("prompts")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(FirestorePromptDoc::class.java)
                    .sortedWith(
                        compareBy<FirestorePromptDoc> { it.sortOrder }
                            .thenByDescending { it.updatedAt?.toDate()?.time ?: Long.MAX_VALUE }
                    )
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.LIST, "prompts")
                emit(emptyList())
            }
    }

    fun observeEnabledCategories(): Flow<List<FirestoreCategoryDoc>> {
        requireUserId()
        return firestore.collection("categories")
            .whereEqualTo("enabled", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(FirestoreCategoryDoc::class.java)
                    .sortedWith(compareBy({ it.sortOrder }, { it.label.lowercase() }))
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.LIST, "categories")
                emit(emptyList())
            }
    }

    fun observeEnabledSocialLinks(): Flow<List<FirestoreSocialLinkDoc>> {
        requireUserId()
        return firestore.collection("socialLinks")
            .whereEqualTo("enabled", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(FirestoreSocialLinkDoc::class.java)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.LIST, "socialLinks")
                emit(emptyList())
            }
    }

    fun observeDeveloperProfile(): Flow<FirestoreDeveloperProfileDoc?> {
        requireUserId()
        return firestore.collection("developerProfile")
            .document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(FirestoreDeveloperProfileDoc::class.java) else null
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.GET, "developerProfile/main")
                emit(null)
            }
    }

    fun observeAppSettings(): Flow<FirestoreAppSettingsDoc?> {
        requireUserId()
        return firestore.collection("appSettings")
            .document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(FirestoreAppSettingsDoc::class.java) else null
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.GET, "appSettings/main")
                emit(null)
            }
    }

    fun observeAdConfig(): Flow<FirestoreAdConfigDoc?> {
        requireUserId()
        return firestore.collection("adConfig")
            .document("main")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) snapshot.toObject(FirestoreAdConfigDoc::class.java) else null
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.GET, "adConfig/main")
                emit(null)
            }
    }

    fun observeActiveBanners(): Flow<List<FirestoreBannerDoc>> {
        requireUserId()
        return firestore.collection("banners")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(FirestoreBannerDoc::class.java)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.LIST, "banners")
                emit(emptyList())
            }
    }

    fun observeActiveAnnouncements(): Flow<List<FirestoreAnnouncementDoc>> {
        requireUserId()
        return firestore.collection("announcements")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(FirestoreAnnouncementDoc::class.java)
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: Long.MAX_VALUE }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.LIST, "announcements")
                emit(emptyList())
            }
    }

    /**
     * Real-time listener on the signed-in user's own profile doc so blocking or
     * deactivation from the Admin Dashboard takes effect immediately.
     */
    fun observeCurrentUserStatus(uid: String): Flow<UserAccessStatus> {
        return firestore.collection("users")
            .document(uid)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) {
                    UserAccessStatus(active = true, blocked = false)
                } else {
                    val role = snap.getString("role") ?: "user"
                    UserAccessStatus(
                        active = snap.getBoolean("active") != false,
                        blocked = snap.getBoolean("blocked") == true,
                        blockReason = snap.getString("blockReason").orEmpty(),
                        isAdmin = role == "admin",
                    )
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                logFirestoreError(error, OperationType.GET, "users/$uid")
                emit(UserAccessStatus(active = true, blocked = false))
            }
    }

    suspend fun upsertUserProfile(user: FirebaseUser): Result<Unit> {
        val docPath = "users/${user.uid}"
        return try {
            val docRef = firestore.collection("users").document(user.uid)
            val snapshot = docRef.get().await()
            val safeName = user.displayName.orEmpty().take(120)
            val rawPhoto = user.photoUrl?.toString().orEmpty()
            val safePhoto = if (rawPhoto.startsWith("https://") || rawPhoto.startsWith("http://")) {
                rawPhoto.take(1000)
            } else {
                ""
            }
            val safeEmail = user.email.orEmpty().take(254)
            if (safeEmail.isBlank()) {
                return Result.success(Unit)
            }

            if (!snapshot.exists()) {
                val payload = mapOf(
                    "uid" to user.uid,
                    "email" to safeEmail,
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "role" to "user",
                    "active" to true,
                    "blocked" to false,
                    "blockReason" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            } else if (
                snapshot.getBoolean("active") != false &&
                snapshot.getBoolean("blocked") != true
            ) {
                // Only update owner-permitted keys per firestore.rules when account is active
                val updates = mapOf(
                    "displayName" to safeName,
                    "photoUrl" to safePhoto,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
