package com.example.conflictglobe

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirestoreConflictStore {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun userCollection() =
        auth.currentUser?.uid?.let { uid ->
            db.collection("users")
                .document(uid)
                .collection("conflicts")
        }

    fun save(
        conflict: Conflict,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = userCollection()

        if (collection == null) {
            onError("User is not authenticated")
            return
        }

        val data = hashMapOf(
            "id" to conflict.id,
            "name" to conflict.name,
            "region" to conflict.region,
            "startDate" to conflict.startDate,
            "status" to conflict.status,
            "severity" to conflict.severity,
            "latitude" to conflict.latitude,
            "longitude" to conflict.longitude,
            "description" to conflict.description
        )

        collection.document(conflict.id.toString())
            .set(data)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onError("Failed to save conflict")
            }
    }

    fun delete(
        id: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = userCollection()

        if (collection == null) {
            onError("User is not authenticated")
            return
        }

        collection.document(id.toString())
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onError("Failed to delete conflict")
            }
    }

    fun load(
        context: Context,
        onSuccess: (List<Conflict>) -> Unit,
        onError: (String) -> Unit
    ) {
        val collection = userCollection()

        if (collection == null) {
            onError("User is not authenticated")
            return
        }

        collection.get()
            .addOnSuccessListener { result ->

                val conflicts = result.documents.mapNotNull { doc ->
                    val id = doc.getLong("id")
                        ?: return@mapNotNull null

                    Conflict(
                        id = id,
                        name = doc.getString("name") ?: "",
                        region = doc.getString("region") ?: "",
                        startDate = doc.getString("startDate") ?: "",
                        status = doc.getString("status") ?: "",
                        severity = doc.getString("severity") ?: "",
                        latitude = doc.getDouble("latitude"),
                        longitude = doc.getDouble("longitude"),
                        description = doc.getString("description") ?: "",
                        imageUri = ConflictImageStore.load(context, id)
                    )
                }

                onSuccess(conflicts)
            }
            .addOnFailureListener {
                onError("Failed to load conflicts")
            }
    }
}
