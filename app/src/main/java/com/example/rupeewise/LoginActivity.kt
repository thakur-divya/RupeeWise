package com.example.rupeewise
import com.google.firebase.FirebaseApp
import android.util.Log

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.rupeewise.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // ✅ Auto login if already logged in
        val currentUser = auth.currentUser
        if (currentUser != null) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        // ✅ Login button
        binding.loginButton.setOnClickListener {
            val email = binding.usernameInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show progress bar
            binding.loginButton.visibility = View.INVISIBLE
            binding.loginStatus.text = "Logging in..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    binding.loginButton.visibility = View.VISIBLE
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, DashboardActivity::class.java))
                        finish()
                    } else {
                        binding.loginStatus.text = "Login failed: ${task.exception?.message}"
                        task.exception?.printStackTrace()

                        Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        // ✅ Signup link
        binding.signupLink.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        // Firebase connection check
        try {
            val app = FirebaseApp.getInstance()
            Log.d("FirebaseCheck", "Firebase connected: ${app.options.databaseUrl}")
        } catch (e: Exception) {
            Log.e("FirebaseCheck", "Firebase NOT connected: ${e.message}")
        }

    }
}
