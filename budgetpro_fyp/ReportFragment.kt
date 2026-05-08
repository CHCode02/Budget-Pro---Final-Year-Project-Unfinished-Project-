package com.example.budgetpro_fyp

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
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

class ReportFragment : Fragment(R.layout.fragment_report) {

    private lateinit var spinnerReportType: Spinner
    private lateinit var spinnerPaymentMode: Spinner
    private lateinit var tvReportDatePicker: TextView
    private lateinit var pieChartReportTransaction: PieChart
    private lateinit var pieChartReportPaymentType: PieChart
    private lateinit var rvReportDetails: RecyclerView
    private lateinit var reportDetailsAdapter: ReportDetailsAdapter
    private lateinit var transactionViewModel: TransactionViewModel

    private var allTransactions: List<Transaction> = emptyList()
    private var selectedMonth: String = ""
    private var selectedMonthLabel: String = ""

    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    private val monthLabelFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        spinnerReportType = view.findViewById(R.id.spinnerReportType)
        spinnerPaymentMode = view.findViewById(R.id.spinnerPaymentMode)
        tvReportDatePicker = view.findViewById(R.id.tvReportDatePicker)
        pieChartReportTransaction = view.findViewById(R.id.pieChartReportTransaction)
        pieChartReportPaymentType = view.findViewById(R.id.pieChartReportPaymentType)
        rvReportDetails = view.findViewById(R.id.rvReportDetails)

        val now = Calendar.getInstance()
        selectedMonth = monthFormat.format(now.time)
        selectedMonthLabel = monthLabelFormat.format(now.time)
        tvReportDatePicker.text = selectedMonthLabel

        setupViewModel()
        setupSpinners()
        setupRecyclerView()
        setupMonthPicker()
        observeTransactions()
    }

    private fun setupViewModel() {
        val database = BudgetProDatabase.getDatabase(requireContext())
        val repository = TransactionRepository(database.transactionDao())

        transactionViewModel = ViewModelProvider(
            this,
            TransactionViewModelFactory(repository)
        ).get(TransactionViewModel::class.java)
    }

    private fun setupSpinners() {
        val reportTypes = listOf("All", "Income", "Expense")
        val paymentModes = listOf("All", "Cash", "Card", "Bank", "DuitNow")

        spinnerReportType.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            reportTypes
        )

        spinnerPaymentMode.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            paymentModes
        )

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                updateReport()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        spinnerReportType.onItemSelectedListener = listener
        spinnerPaymentMode.onItemSelectedListener = listener
    }

    private fun setupRecyclerView() {
        reportDetailsAdapter = ReportDetailsAdapter(emptyList())
        rvReportDetails.layoutManager = LinearLayoutManager(requireContext())
        rvReportDetails.adapter = reportDetailsAdapter
    }

    private fun setupMonthPicker() {
        tvReportDatePicker.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, year: Int, month: Int, _ ->
                    val pickedMonth = Calendar.getInstance().apply {
                        set(year, month, 1)
                    }

                    selectedMonth = monthFormat.format(pickedMonth.time)
                    selectedMonthLabel = monthLabelFormat.format(pickedMonth.time)
                    tvReportDatePicker.text = selectedMonthLabel

                    updateReport()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun observeTransactions() {
        transactionViewModel.transactionsData.observe(viewLifecycleOwner) { transactions ->
            allTransactions = transactions
            updateReport()
        }
    }

    private fun updateReport() {
        if (!::reportDetailsAdapter.isInitialized) return

        val selectedType = spinnerReportType.selectedItem?.toString() ?: "All"
        val selectedPayment = spinnerPaymentMode.selectedItem?.toString() ?: "All"

        val filtered = allTransactions.filter { transaction ->
            val sameMonth = transaction.date.startsWith(selectedMonth)
            val matchesType = selectedType == "All" || transaction.typeOfTran == selectedType
            val matchesPayment = selectedPayment == "All" || transaction.method == selectedPayment

            sameMonth && matchesType && matchesPayment
        }

        updateTransactionChart(filtered)
        updatePaymentChart(filtered)
        reportDetailsAdapter.updateData(filtered)
    }

    private fun updateTransactionChart(data: List<Transaction>) {
        val incomeCount = data.count { it.typeOfTran == "Income" }
        val expenseCount = data.count { it.typeOfTran == "Expense" }

        val entries = listOf(
            PieEntry(incomeCount.toFloat(), "Income"),
            PieEntry(expenseCount.toFloat(), "Expense")
        )

        val dataSet = PieDataSet(entries, "Transaction")
        styleDataSet(dataSet)

        pieChartReportTransaction.data = PieData(dataSet)
        stylePieChart(pieChartReportTransaction)
        pieChartReportTransaction.centerText = "Total: ${data.size}"
        pieChartReportTransaction.invalidate()
    }

    private fun updatePaymentChart(data: List<Transaction>) {
        val entries = data
            .groupBy { it.method }
            .map { PieEntry(it.value.size.toFloat(), it.key) }

        val dataSet = PieDataSet(entries, "Payment")
        styleDataSet(dataSet)

        pieChartReportPaymentType.data = PieData(dataSet)
        stylePieChart(pieChartReportPaymentType)
        pieChartReportPaymentType.invalidate()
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

        dataSet.valueTextSize = 12f
        dataSet.xValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        dataSet.yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        dataSet.valueLinePart1Length = 0.2f
        dataSet.valueLinePart2Length = 0.3f
        dataSet.valueLineColor = Color.BLACK
        dataSet.valueLineWidth = 1.5f
    }

    private fun stylePieChart(chart: PieChart) {
        chart.setUsePercentValues(true)
        chart.description.isEnabled = false
        chart.setDrawEntryLabels(true)
        chart.setEntryLabelColor(Color.BLACK)
        chart.setEntryLabelTextSize(11f)
        chart.isHighlightPerTapEnabled = true
        chart.setExtraOffsets(16f, 16f, 16f, 16f)
    }
}
