package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CheckEmailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_check_email)

        val email = intent.getStringExtra("EMAIL")
        val emailText: TextView = findViewById(R.id.email_text)
        emailText.text = email ?: "your email"

        val backButton: ImageView = findViewById(R.id.back_button)
        backButton.setOnClickListener {
            finish()
        }

        val tryAnotherEmailButton: Button = findViewById(R.id.try_another_email_button)
        tryAnotherEmailButton.setOnClickListener {
            finish()
        }

        val backToLoginButton: Button = findViewById(R.id.back_to_login_button)
        backToLoginButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
