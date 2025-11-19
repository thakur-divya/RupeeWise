package com.example.rupeewise

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var titleInput: TextInputEditText
    private lateinit var amountInput: TextInputEditText
    private lateinit var categoryInput: MaterialAutoCompleteTextView
    private lateinit var dateButton: Button
    private lateinit var saveButton: Button
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add Expense"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }


        titleInput = findViewById(R.id.expenseTitleInput)
        amountInput = findViewById(R.id.expenseAmountInput)
        categoryInput = findViewById(R.id.expenseCategoryInput)
        dateButton = findViewById(R.id.selectDateButton)
        saveButton = findViewById(R.id.saveExpenseButton)

        val categories = listOf("Food", "Transport", "Shopping", "Entertainment", "Bills", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        categoryInput.setAdapter(adapter)

        dateButton.setOnClickListener { showDatePicker() }
        saveButton.setOnClickListener {
            hideKeyboard()
            saveExpense()
        }
    }

    private fun showDatePicker() {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(this, { _, y, m, d ->
            selectedDate = "$d/${m + 1}/$y"
            dateButton.text = selectedDate
        }, year, month, day)
        dpd.show()
    }

    private fun saveExpense() {
        val title = titleInput.text.toString().trim()
        val amountText = amountInput.text.toString().trim()
        val category = categoryInput.text.toString().trim()

        if (title.isEmpty() || amountText.isEmpty() || category.isEmpty() || selectedDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDouble()
        val currentUser = FirebaseAuth.getInstance().currentUser
        val uid = currentUser?.uid

        try {
            // ✅ Save locally (optional backup)
            val sharedPref = getSharedPreferences("expenses_prefs", MODE_PRIVATE)
            val gson = Gson()
            val existingJson = sharedPref.getString("expense_list", "[]")
            val type = object : TypeToken<MutableList<Expense>>() {}.type
            val expenseList: MutableList<Expense> = gson.fromJson(existingJson, type)
            expenseList.add(Expense(title, amount, category, selectedDate))
            sharedPref.edit().putString("expense_list", gson.toJson(expenseList)).apply()

            if (uid != null) {
                val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)

                // ✅ 1. Update totalExpense
                userRef.child("totalExpense").get().addOnSuccessListener { snapshot ->
                    val currentExpense = snapshot.getValue(Double::class.java) ?: 0.0
                    userRef.child("totalExpense").setValue(currentExpense + amount)
                }

                // ✅ 2. Add individual expense record to transactions
                val transactionRef = userRef.child("transactions").push()
                val transactionData = mapOf(
                    "title" to title,
                    "amount" to amount,
                    "category" to category,
                    "date" to selectedDate,
                    "type" to "expense"
                )
                transactionRef.setValue(transactionData)
            }

            showSuccessDialog(title, amountText, category, selectedDate)

        } catch (e: Exception) {
            Toast.makeText(this, "Error saving expense: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showSuccessDialog(title: String, amount: String, category: String, date: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_success, null)
        val dialog = android.app.Dialog(this)
        dialog.setContentView(dialogView)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.dialogTitle).text = "Expense Saved!"
        dialogView.findViewById<TextView>(R.id.dialogMessage).text =
            "Title: $title\nAmount: ₹$amount\nCategory: $category\nDate: $date"

        dialogView.findViewById<Button>(R.id.okButton).setOnClickListener {
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }

    private fun hideKeyboard() {
        val view = currentFocus
        if (view != null) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}
