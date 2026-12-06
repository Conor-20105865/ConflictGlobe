package com.example.conflictglobe

class ConflictDetailPresenter(
    private val view: ConflictDetailView
) {

    fun loadConflict(
        id: Long,
        conflicts: List<Conflict>
    ) {
        val conflict = conflicts.find {
            it.id == id
        }

        if (conflict != null) {
            view.showConflict(conflict)
        } else {
            view.onConflictNotFound()
        }
    }

    fun deleteConflict(
        id: Long,
        conflicts: MutableList<Conflict>,
        persist: () -> Unit
    ) {
        conflicts.removeAll {
            it.id == id
        }

        persist()
        view.onConflictDeleted()
    }
}
