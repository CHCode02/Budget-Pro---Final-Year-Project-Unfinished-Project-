package com.example.budgetpro_fyp

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var pieChartTotalTrans: PieChart
    private lateinit var pieChartTotalPayMethod: PieChart
    private lateinit var btnChooseTransactionDate: AppCompatButton
    private lateinit var rvTransactionTable: RecyclerView
    private lateinit var homeTransactionAdapter: HomeTransactionAdapter
    private lateinit var viewModel: TransactionViewModel

    private var allTransactions: List<Transaction> = emptyList()
    private var selectedDate: String = ""

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pieChartTotalTrans = view.findViewById(R.id.pieChartTotalTransaction)
        pieChartTotalPayMethod = view.findViewById(R.id.pieChartPaymentMethod)
        btnChooseTransactionDate = view.findViewById(R.id.btnChooseTransactionDate)
        rvTransactionTable = view.findViewById(R.id.rvTransactionTable)

        selectedDate = getTodayDate()

        homeTransactionAdapter = HomeTransactionAdapter(emptyList())
        rvTransactionTable.layoutManager = LinearLayoutManager(requireContext())
        rvTransactionTable.adapter = homeTransactionAdapter

        val database = BudgetProDatabase.getDatabase(requireContext())
        val repository = TransactionRepository(database.transactionDao())

        viewModel = ViewModelProvider(
            this,
            TransactionViewModelFactory(repository)
        ).get(TransactionViewModel::class.java)

        viewModel.transactionsData.observe(viewLifecycleOwner) { data: List<Transaction> ->
            allTransactions = data
            updateHomeForDate(selectedDate)
        }

        btnChooseTransactionDate.setOnClickListener {
            showDatePicker()
        }

        attachMarker(pieChartTotalTrans)
        attachMarker(pieChartTotalPayMethod)
    }

    private fun updateHomeForDate(date: String) {
        val filteredTransactions = allTransactions.filter { transaction: Transaction ->
            transaction.date == date
        }

        updateTransactionChart(filteredTransactions)
        updatePaymentMethodChart(filteredTransactions)
        updateTable(filteredTransactions)

        btnChooseTransactionDate.text = date
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year: Int, month: Int, dayOfMonth: Int ->
                val pickedDate = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }

                selectedDate = dateFormat.format(pickedDate.time)
                updateHomeForDate(selectedDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun getTodayDate(): String {
        return dateFormat.format(Calendar.getInstance().time)
    }

    private fun updateTransactionChart(data: List<Transaction>) {
        val incomeCount = data.count { it.typeOfTran == "Income" }
        val expenseCount = data.count { it.typeOfTran == "Expense" }

        val entries = listOf(
            PieEntry(incomeCount.toFloat(), "Income"),
            PieEntry(expenseCount.toFloat(), "Expense")
        )

        val dataSet = PieDataSet(entries, "Transaction Type")
        styleDataSet(dataSet)

        pieChartTotalTrans.data = PieData(dataSet)
        stylePieChart(pieChartTotalTrans)
        pieChartTotalTrans.centerText = "Total Transaction: ${data.size}"

        val marker = TransactionMarkerView(requireContext())
        marker.chartView = pieChartTotalTrans
        pieChartTotalTrans.marker = marker

        pieChartTotalTrans.invalidate()
    }

    private fun updatePaymentMethodChart(data: List<Transaction>) {
        val entries = data
            .groupBy { transaction -> transaction.method }
            .map { entry -> PieEntry(entry.value.size.toFloat(), entry.key) }

        val dataSet = PieDataSet(entries, "Payment Method")
        styleDataSet(dataSet)

        pieChartTotalPayMethod.data = PieData(dataSet)
        stylePieChart(pieChartTotalPayMethod)

        pieChartTotalPayMethod.setCenterTextSize(18f)
        pieChartTotalPayMethod.setCenterTextColor(Color.BLACK)
        pieChartTotalPayMethod.isDrawHoleEnabled = false

        val marker = TransactionMarkerView(requireContext())
        marker.chartView = pieChartTotalPayMethod
        pieChartTotalPayMethod.marker = marker

        pieChartTotalPayMethod.invalidate()
    }

    private fun updateTable(data: List<Transaction>) {
        homeTransactionAdapter.updateData(data)
    }

    private fun styleDataSet(dataSet: PieDataSet) {
        dataSet.setColors(
            Color.BLUE,
            Color.RED,
            Color.GREEN,
            Color.YELLOW,
            Color.CYAN,
            Color.MAGENTA,
            Color.DKGRAY
        )

        dataSet.xValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        dataSet.yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        dataSet.valueLinePart1Length = 0.2f
        dataSet.valueLinePart2Length = 0.3f
        dataSet.valueLineColor = Color.BLACK
        dataSet.valueLineWidth = 2f
        dataSet.valueLinePart1OffsetPercentage = 70f
        dataSet.valueTextSize = 14f
    }

    private fun stylePieChart(chart: PieChart) {
        chart.isHighlightPerTapEnabled = true
        chart.setUsePercentValues(true)
        chart.description.isEnabled = false
        chart.setExtraOffsets(20f, 20f, 20f, 20f)
        chart.setDrawEntryLabels(true)
        chart.setEntryLabelColor(Color.BLACK)
        chart.setEntryLabelTextSize(12f)
    }

    private fun attachMarker(chart: PieChart) {
        val marker = TransactionMarkerView(requireContext())
        marker.chartView = chart
        chart.marker = marker
    }
}
