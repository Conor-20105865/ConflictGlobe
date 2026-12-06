package com.example.conflictglobe

class AddEditConflictPresenter(
    private val view: AddEditConflictView
) {

    fun saveConflict(conflict: Conflict) {
        try {
            conflict.validate()

            FirestoreConflictStore.save(
                conflict,
                onSuccess = {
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
