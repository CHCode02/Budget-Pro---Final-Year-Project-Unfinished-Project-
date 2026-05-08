package com.example.budgetpro_fyp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TransactionFragment : Fragment(R.layout.fragment_transaction) {

    private lateinit var rgTransactionType: RadioGroup
    private lateinit var rbIncome: RadioButton
    private lateinit var rbExpense: RadioButton
    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerPaymentMethod: Spinner
    private lateinit var etAmount: EditText
    private lateinit var tvSelectedDate: TextView
    private lateinit var etDescription: EditText
    private lateinit var btnSaveTransaction: Button
    private lateinit var btnClearTransaction: Button
    private lateinit var btnCancelTransaction: Button

    private lateinit var transactionViewModel: TransactionViewModel
    private lateinit var categoryViewModel: CategoryViewModel

    private var allCategories: List<Category> = emptyList()
    private var currentCategories: List<Category> = emptyList()
    private var selectedDate: String = ""

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private var initialTransactionType: String = "Expense"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindViews(view)


        initialTransactionType = arguments?.getString("transactionType") ?: "Expense"


        setupViewModels()
        setupPaymentMethodSpinner()
        setupTransactionType()
        setupDatePicker()
        setupButtons()
        observeCategories()

        selectedDate = dateFormat.format(Calendar.getInstance().time)
        tvSelectedDate.text = selectedDate
    }

    private fun bindViews(view: View) {
        rgTransactionType = view.findViewById(R.id.rgTransactionType)
        rbIncome = view.findViewById(R.id.rbIncome)
        rbExpense = view.findViewById(R.id.rbExpense)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        spinnerPaymentMethod = view.findViewById(R.id.spinnerPaymentMethod)
        etAmount = view.findViewById(R.id.etAmount)
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate)
        etDescription = view.findViewById(R.id.etDescription)
        btnSaveTransaction = view.findViewById(R.id.btnSaveTransaction)
        btnClearTransaction = view.findViewById(R.id.btnClearTransaction)
        btnCancelTransaction = view.findViewById(R.id.btnCancelTransaction)
    }

    private fun setupViewModels() {
        val database = BudgetProDatabase.getDatabase(requireContext())

        transactionViewModel = ViewModelProvider(
            this,
            TransactionViewModelFactory(
                TransactionRepository(database.transactionDao())
            )
        ).get(TransactionViewModel::class.java)

        categoryViewModel = ViewModelProvider(
            this,
            CategoryViewModelFactory(
                CategoryRepository(database.categoryDao())
            )
        ).get(CategoryViewModel::class.java)
    }

    private fun setupPaymentMethodSpinner() {
        val methods = listOf("Cash", "Card", "Bank", "DuitNow")

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            methods
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPaymentMethod.adapter = adapter
    }

    private fun setupTransactionType() {
        if (initialTransactionType == "Income") {
            rbIncome.isChecked = true
        } else {
            rbExpense.isChecked = true
        }

        rgTransactionType.setOnCheckedChangeListener { _, checkedId ->
            val type = if (checkedId == R.id.rbIncome) "Income" else "Expense"
            updateCategorySpinner(type)
        }
    }


    private fun observeCategories() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                categoryViewModel.categories.collect { categories ->
                    allCategories = categories

                    val selectedType = if (rbIncome.isChecked) "Income" else "Expense"
                    updateCategorySpinner(selectedType)
                }
            }
        }
    }

    private fun updateCategorySpinner(type: String) {
        currentCategories = allCategories.filter { it.type == type }

        val categoryNames = if (currentCategories.isEmpty()) {
            listOf("No category available")
        } else {
            currentCategories.map { it.name }
        }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categoryNames
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        tvSelectedDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, year: Int, month: Int, dayOfMonth: Int ->
                    val pickedDate = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth)
                    }

                    selectedDate = dateFormat.format(pickedDate.time)
                    tvSelectedDate.text = selectedDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupButtons() {
        btnSaveTransaction.setOnClickListener {
            saveTransaction()
        }

        btnClearTransaction.setOnClickListener {
            clearForm()
        }

        btnCancelTransaction.setOnClickListener {
            clearForm()
        }
    }

    private fun saveTransaction() {
        if (currentCategories.isEmpty()) {
            Toast.makeText(requireContext(), "Please create a category first", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = etAmount.text.toString().toDoubleOrNull()

        if (amount == null || amount <= 0) {
            Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedCategory = currentCategories[spinnerCategory.selectedItemPosition]
        val transactionType = if (rbIncome.isChecked) "Income" else "Expense"
        val paymentMethod = spinnerPaymentMethod.selectedItem.toString()
        val description = etDescription.text.toString().trim()

        transactionViewModel.addTransaction(
            temp_date = selectedDate,
            temp_typeOfTran = transactionType,
            temp_category = selectedCategory.categoryId,
            temp_amount = amount,
            temp_method = paymentMethod,
            temp_description = description
        )

        Toast.makeText(requireContext(), "Transaction saved", Toast.LENGTH_SHORT).show()
        clearForm()
    }

    private fun clearForm() {
        rbExpense.isChecked = true
        etAmount.text.clear()
        etDescription.text.clear()

        selectedDate = dateFormat.format(Calendar.getInstance().time)
        tvSelectedDate.text = selectedDate

        updateCategorySpinner("Expense")
        spinnerPaymentMethod.setSelection(0)
    }


}
