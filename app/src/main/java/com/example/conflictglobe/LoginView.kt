package com.example.conflictglobe

interface LoginView {
    fun showLoading(isLoading: Boolean)
    fun showError(message: String)
    fun onAuthenticationSuccess()
}
