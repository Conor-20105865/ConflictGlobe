package com.example.conflictglobe

class ConflictListPresenter(
    private val view: ConflictListView
) {

    fun filterConflicts(
        conflicts: List<Conflict>,
        query: String,
        selectedStatus: String,
        allStatuses: String
    ) {
        val q = query.trim()

        val filtered = conflicts.filter { item ->

            val matchesQuery =
                q.isBlank() ||
                item.name.contains(q, ignoreCase = true) ||
                item.region.contains(q, ignoreCase = true)

            val matchesStatus =
                selectedStatus == allStatuses ||
                item.status == selectedStatus

            matchesQuery && matchesStatus
        }

        view.showConflicts(filtered)
    }
}
