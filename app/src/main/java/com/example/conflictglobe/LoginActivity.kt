package com.example.conflictglobe

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class LoginActivity : AppCompatActivity(), LoginView {

    private lateinit var presenter: LoginPresenter
    private lateinit var loginButton: Button
    private lateinit var registerButton: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        presenter = LoginPresenter(this)

        val email = findViewById<EditText>(R.id.emailInput)
        val password = findViewById<EditText>(R.id.passwordInput)

        loginButton = findViewById(R.id.loginButton)
        registerButton = findViewById(R.id.registerButton)
        progressBar = findViewById(R.id.authProgress)

        if (presenter.isLoggedIn()) {
            onAuthenticationSuccess()
            return
        }

        loginButton.setOnClickListener {
            presenter.login(
                email.text.toString(),
                password.text.toString()
            )
        }

        registerButton.setOnClickListener {
            presenter.register(
                email.text.toString(),
                password.text.toString()
            )
        }
    }

    override fun showLoading(isLoading: Boolean) {
        if (isFinishing || isDestroyed) return

        progressBar.visibility =
            if (isLoading) View.VISIBLE else View.GONE

        loginButton.isEnabled = !isLoading
        registerButton.isEnabled = !isLoading
    }

    override fun showError(message: String) {
        if (isFinishing || isDestroyed) return

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onAuthenticationSuccess() {
        if (isFinishing || isDestroyed) return

        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
