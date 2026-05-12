package com.example.kutira_kushala.data.repo

import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.FirebaseStorageException
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.tasks.await

class StorageRepository(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
) {
    suspend fun uploadBytes(path: String, bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val ref = storage.reference.child(path)
        val meta = StorageMetadata.Builder().setContentType("image/jpeg").build()
        try {
            ref.putBytes(bytes, meta).await()
            return ref.downloadUrl.await().toString()
        } catch (e: FirebaseStorageException) {
            throw IllegalStateException(storageMessage(e), e)
        }
    }

    private fun storageMessage(e: FirebaseStorageException): String =
        when (e.code) {
            FirebaseStorageException.ERROR_OBJECT_NOT_FOUND ->
                "Storage path missing or bucket misconfigured. Confirm Firebase Storage is enabled."
            FirebaseStorageException.ERROR_BUCKET_NOT_FOUND ->
                "Storage bucket not found. Update google-services.json with your Firebase Storage bucket."
            FirebaseStorageException.ERROR_PROJECT_NOT_FOUND ->
                "Firebase project not found. Check google-services.json package / project setup."
            FirebaseStorageException.ERROR_QUOTA_EXCEEDED ->
                "Storage quota exceeded in Firebase console."
            FirebaseStorageException.ERROR_UNAUTHENTICATED ->
                "Sign in required for uploads."
            FirebaseStorageException.ERROR_UNAUTHORIZED ->
                "Permission denied by Storage rules. Allow authenticated writes under businesses/{uid}/…"
            FirebaseStorageException.ERROR_RETRY_LIMIT_EXCEEDED ->
                "Upload timed out — check network and try again."
            else -> e.message?.takeIf { it.isNotBlank() }
                ?: "Upload failed (Firebase Storage code ${e.code})."
        }
}
