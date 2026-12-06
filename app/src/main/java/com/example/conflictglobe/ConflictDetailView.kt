package com.example.conflictglobe

interface ConflictDetailView {
    fun showConflict(conflict: Conflict)
    fun onConflictNotFound()
    fun onConflictDeleted()
    fun showError(message: String)
}
