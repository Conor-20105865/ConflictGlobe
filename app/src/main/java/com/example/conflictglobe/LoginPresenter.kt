package com.example.conflictglobe

import com.google.firebase.auth.FirebaseAuth

class LoginPresenter(
    private val view: LoginView
) {

    private val auth = FirebaseAuth.getInstance()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            view.showError("Enter your email and password")
            return
        }

        view.showLoading(true)

        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->

                view.showLoading(false)

                if (task.isSuccessful) {
                    view.onAuthenticationSuccess()
                } else {
                    view.showError("Login failed. Check your credentials.")
                }
            }
    }

    fun register(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            view.showError("Enter your email and password")
            return
        }

        if (password.length < 6) {
            view.showError("Password must contain at least 6 characters")
            return
        }

        view.showLoading(true)

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->

                view.showLoading(false)

                if (task.isSuccessful) {
                    view.onAuthenticationSuccess()
                } else {
                    view.showError("Registration failed. Check your details.")
                }
            }
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}
