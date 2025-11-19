package com.example.rupeewise

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class AddIncomeActivity : AppCompatActivity() {

    private lateinit var titleInput: TextInputEditText
    private lateinit var amountInput: TextInputEditText
    private lateinit var categoryInput: MaterialAutoCompleteTextView
    private lateinit var dateButton: Button
    private lateinit var saveButton: Button
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_income)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add Income"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }


        titleInput = findViewById(R.id.incomeTitleInput)
        amountInput = findViewById(R.id.incomeAmountInput)
        categoryInput = findViewById(R.id.incomeCategoryInput)
        dateButton = findViewById(R.id.selectIncomeDateButton)
        saveButton = findViewById(R.id.saveIncomeButton)

        val categories = listOf("Salary", "Bonus", "Gift", "Interest", "Business", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        categoryInput.setAdapter(adapter)

        dateButton.setOnClickListener { showDatePicker() }
        saveButton.setOnClickListener {
            hideKeyboard()
            saveIncome()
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

    private fun saveIncome() {
        val title = titleInput.text.toString().trim()
        val amountText = amountInput.text.toString().trim()
        val category = categoryInput.text.toString().trim()

        if (title.isEmpty() || amountText.isEmpty() || category.isEmpty() || selectedDate.isEmpty()) {
            showSuccessDialog("Missing Info", "Please fill all fields before saving.")
            return
        }

        val amount = amountText.toDouble()
        val currentUser = FirebaseAuth.getInstance().currentUser
        val uid = currentUser?.uid

        if (uid != null) {
            val userRef = FirebaseDatabase.getInstance().getReference("users").child(uid)

            // ✅ 1. Update totalIncome
            userRef.child("totalIncome").get().addOnSuccessListener { snapshot ->
                val currentIncome = snapshot.getValue(Double::class.java) ?: 0.0
                userRef.child("totalIncome").setValue(currentIncome + amount)
            }

            // ✅ 2. Add individual income record
            val transactionRef = userRef.child("transactions").push()
            val transactionData = mapOf(
                "title" to title,
                "amount" to amount,
                "category" to category,
                "date" to selectedDate,
                "type" to "income"
            )
            transactionRef.setValue(transactionData)
        }

        showSuccessDialog("Income Saved!", "Your income has been successfully recorded.")
    }

    private fun showSuccessDialog(title: String, message: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_success, null)
        val dialog = Dialog(this)
        dialog.setContentView(dialogView)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogView.findViewById<TextView>(R.id.dialogTitle).text = title
        dialogView.findViewById<TextView>(R.id.dialogMessage).text = message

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
