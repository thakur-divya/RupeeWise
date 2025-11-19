package com.example.rupeewise

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.rupeewise.databinding.ActivityDashboardBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance().getReference("users")

        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // ✅ Fetch user details from Firebase Realtime Database
        fetchUserData(user.uid)

        // ✅ Logout
        binding.logoutButton.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // ✅ Add Expense
        binding.addExpenseCard.setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java))
        }

        // ✅ Add Income
        binding.addIncomeCard.setOnClickListener {
            startActivity(Intent(this, AddIncomeActivity::class.java))
        }

        // ✅ View Reports
        binding.viewReportsCard.setOnClickListener {
            startActivity(Intent(this, ViewReportsActivity::class.java))
        }

        // ✅ Settings
        binding.settingsCard.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun fetchUserData(uid: String) {
        dbRef.child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val name = snapshot.child("name").getValue(String::class.java) ?: "User"
                    val totalIncome = snapshot.child("totalIncome").getValue(Double::class.java) ?: 0.0
                    val totalExpense = snapshot.child("totalExpense").getValue(Double::class.java) ?: 0.0
                    val balance = totalIncome - totalExpense

                    binding.welcomeText.text = "Welcome, $name 👋"
                    animateBalance(balance)

                    Log.d("DashboardData", "Income: $totalIncome, Expense: $totalExpense, Balance: $balance")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("DashboardData", "Failed to read data: ${error.message}")
            }
        })
    }

    private fun animateBalance(balance: Double) {
        val currentText = binding.balanceText.text.toString().replace("[^0-9.]".toRegex(), "")
        val currentValue = if (currentText.isNotEmpty()) currentText.toFloat() else 0f

        val animator = ValueAnimator.ofFloat(currentValue, balance.toFloat())
        animator.duration = 800
        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Float
            binding.balanceText.text = "₹%.2f".format(animatedValue)
        }
        animator.start()
    }
}
