package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val backButton: ImageView = findViewById(R.id.back_button)
        backButton.setOnClickListener {
            finish()
        }

        val sendResetLinkButton: Button = findViewById(R.id.send_reset_link_button)
        sendResetLinkButton.setOnClickListener {
            val emailEditText: EditText = findViewById(R.id.email_edit_text)
            val email = emailEditText.text.toString()

            if (email.isNotEmpty()) {
                // Navigate to CheckEmailActivity
                val intent = Intent(this, CheckEmailActivity::class.java)
                intent.putExtra("EMAIL", email)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
            }
        }

        val backToLogin: TextView = findViewById(R.id.back_to_login)
        backToLogin.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
}
