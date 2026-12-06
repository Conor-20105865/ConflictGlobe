package com.example.conflictglobe

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

class AddEditConflictPresenter(
    private val view: AddEditConflictView
) {

    fun saveConflict(context: Context, conflict: Conflict) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            view.showError("User is not authenticated")
            return
        }

        try {
            conflict.validate()

            FirestoreConflictStore.save(
                conflict,
                onSuccess = {
                    if (FirebaseAuth.getInstance().currentUser?.uid != uid) {
                        return@save
                    }

                    ConflictImageStore.save(
                        context,
                        conflict.id,
                        conflict.imageUri
                    )

                    view.onConflictSaved()
                },
                onError = { message ->
                    view.showError(message)
                }
            )

        } catch (e: IllegalArgumentException) {
            view.showError(
                e.message ?: "Please check the entered values."
            )
        }
    }
}
