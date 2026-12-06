package com.example.conflictglobe

class AddEditConflictPresenter(
    private val view: AddEditConflictView
) {

    fun saveConflict(
        conflict: Conflict,
        conflicts: MutableList<Conflict>,
        persist: () -> Unit
    ) {
        try {
            conflict.validate()

            val index = conflicts.indexOfFirst {
                it.id == conflict.id
            }

            if (index >= 0) {
                conflicts[index] = conflict
            } else {
                conflicts.add(conflict)
            }

            persist()

            view.onConflictSaved()

        } catch (e: IllegalArgumentException) {
            view.showError(
                e.message ?: "Please check the entered values."
            )
        }
    }
}
