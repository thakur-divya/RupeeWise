package com.example.rupeewise

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.rupeewise.databinding.ActivitySettingsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // ✅ Toolbar setup (Back arrow)
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.settingsToolbar)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // ✅ Display logged-in user info
        val currentUser = auth.currentUser
        if (currentUser != null) {
            binding.usernameText.text = "Logged in as: ${currentUser.email}"
        } else {
            binding.usernameText.text = "Not logged in"
        }

        // ✅ Clear All Data
        binding.clearDataButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear All Data?")
                .setMessage("This will permanently delete all your income, expenses, and saved data from this device and reset Firebase totals. Are you sure?")
                .setPositiveButton("Yes") { _, _ ->
                    clearLocalData()
                    clearFirebaseData()
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        }

        // ✅ Logout button
        binding.logoutButton.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    // 🔹 Clear local data
    private fun clearLocalData() {
        IncomeStorage.clearAll(this)
        ExpenseStorage.clearAll(this)
        getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply()
        getSharedPreferences("expenses_prefs", MODE_PRIVATE).edit().clear().apply()
        getSharedPreferences("incomes_prefs", MODE_PRIVATE).edit().clear().apply()

        binding.statusText.text = "✅ Local data cleared!"
        Toast.makeText(this, "Local data cleared successfully!", Toast.LENGTH_SHORT).show()
    }

    // 🔹 Clear Firebase totals (optional but useful)
// 🔹 Clear Firebase totals + all transaction history
    private fun clearFirebaseData() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)

            // Create a map to reset totals
            val updates = mapOf(
                "totalExpense" to 0.0,
                "totalIncome" to 0.0
            )

            // ✅ Step 1: Reset totals
            userRef.updateChildren(updates).addOnSuccessListener {
                // ✅ Step 2: Delete all transactions
                userRef.child("transactions").removeValue()
                    .addOnSuccessListener {
                        binding.statusText.text = "✅ All transactions cleared!"
                        Toast.makeText(this, "All transactions deleted from Firebase!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to delete transactions: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }.addOnFailureListener {
                Toast.makeText(this, "Failed to reset totals: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

}
