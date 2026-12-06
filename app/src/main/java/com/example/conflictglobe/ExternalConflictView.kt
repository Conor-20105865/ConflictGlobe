package com.example.conflictglobe

interface ExternalConflictView {

    fun showExternalConflicts(conflicts: List<ExternalConflict>)

    fun showExternalLoading(isLoading: Boolean)

    fun showExternalError(message: String)
}
