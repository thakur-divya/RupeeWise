package com.example.rupeewise

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ViewReportsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var totalTextView: TextView
    private lateinit var pieChart: PieChart
    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference
    private val combinedList = mutableListOf<CombinedTransaction>()
    private val categoryTotals = mutableMapOf<String, Double>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_reports)

        // Toolbar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "View Reports"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Firebase setup
        auth = FirebaseAuth.getInstance()
        dbRef = FirebaseDatabase.getInstance().getReference("users")

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView)
        totalTextView = findViewById(R.id.totalTextView)
        pieChart = findViewById(R.id.pieChart)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val user = auth.currentUser
        if (user != null) fetchFirebaseData(user.uid)
    }

    private fun fetchFirebaseData(uid: String) {
        val userRef = dbRef.child(uid)
        userRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                combinedList.clear()
                categoryTotals.clear()

                val totalIncome = snapshot.child("totalIncome").getValue(Double::class.java) ?: 0.0
                val totalExpense = snapshot.child("totalExpense").getValue(Double::class.java) ?: 0.0
                val balance = totalIncome - totalExpense

                totalTextView.text = "Income: ₹$totalIncome | Expense: ₹$totalExpense | Balance: ₹$balance"

                // Read all transactions
                snapshot.child("transactions").children.forEach { transaction ->
                    val type = transaction.child("type").getValue(String::class.java) ?: ""
                    val title = transaction.child("title").getValue(String::class.java) ?: ""
                    val category = transaction.child("category").getValue(String::class.java) ?: ""
                    val date = transaction.child("date").getValue(String::class.java) ?: ""
                    val amount = transaction.child("amount").getValue(Double::class.java) ?: 0.0

                    combinedList.add(CombinedTransaction(title, amount, category, date, type))

                    if (type == "expense") {
                        categoryTotals[category] = (categoryTotals[category] ?: 0.0) + amount
                    }
                }

                recyclerView.adapter = CombinedAdapter(combinedList)
                setupPieChart()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("ViewReports", "Database error: ${error.message}")
            }
        })
    }

    private fun setupPieChart() {
        val entries = ArrayList<PieEntry>()
        for ((category, total) in categoryTotals) {
            entries.add(PieEntry(total.toFloat(), category))
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        dataSet.valueTextSize = 12f
        dataSet.sliceSpace = 2f
        dataSet.valueTextColor = getColor(R.color.black)

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.setUsePercentValues(false)
        pieChart.description.isEnabled = false
        pieChart.setEntryLabelTextSize(13f)
        pieChart.setEntryLabelColor(getColor(R.color.black))
        pieChart.centerText = "Expense Breakdown"
        pieChart.setCenterTextSize(14f)
        pieChart.holeRadius = 55f
        pieChart.transparentCircleRadius = 60f
        pieChart.animateY(1200)

        // ✅ Make legend clean and below chart
        val legend = pieChart.legend
        legend.isEnabled = true
        legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.orientation = Legend.LegendOrientation.HORIZONTAL
        legend.textSize = 13f
        legend.formSize = 12f
        legend.formToTextSpace = 8f
        legend.xEntrySpace = 16f
        legend.yEntrySpace = 5f
        legend.isWordWrapEnabled = true  // ⬅ Wrap long legend names neatly

        // ✅ Add spacing so legend and text don’t overlap
        pieChart.setExtraOffsets(10f, 10f, 10f, 25f)

        pieChart.invalidate()
    }

}
