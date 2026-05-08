package com.example.budgetpro_fyp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class CategoryFragment : Fragment(R.layout.fragment_category) {

    private lateinit var rvExpenseCategories: RecyclerView
    private lateinit var rvIncomeCategories: RecyclerView
    private lateinit var btnAddExpenseCategory: Button
    private lateinit var btnAddIncomeCategory: Button

    private lateinit var expenseAdapter: CategoryAdapter
    private lateinit var incomeAdapter: CategoryAdapter

    private lateinit var categoryViewModel: CategoryViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvExpenseCategories = view.findViewById(R.id.rvExpenseCategories)
        rvIncomeCategories = view.findViewById(R.id.rvIncomeCategories)
        btnAddExpenseCategory = view.findViewById(R.id.btnAddExpenseCategory)
        btnAddIncomeCategory = view.findViewById(R.id.btnAddIncomeCategory)

        val database = BudgetProDatabase.getDatabase(requireContext())
        val repository = CategoryRepository(database.categoryDao())

        categoryViewModel = ViewModelProvider(
            this,
            CategoryViewModelFactory(repository)
        ).get(CategoryViewModel::class.java)

        setupLists()
        setupButtons()
        observeCategories()
    }

    private fun setupLists() {
        expenseAdapter = CategoryAdapter(
            categories = emptyList(),
            onEditClick = { category ->
                showEditCategoryDialog(category)
            },
            onDeleteClick = { category ->
                categoryViewModel.deleteCategory(category)
            }
        )

        incomeAdapter = CategoryAdapter(
            categories = emptyList(),
            onEditClick = { category ->
                showEditCategoryDialog(category)
            },
            onDeleteClick = { category ->
                categoryViewModel.deleteCategory(category)
            }
        )

        rvExpenseCategories.layoutManager = LinearLayoutManager(requireContext())
        rvIncomeCategories.layoutManager = LinearLayoutManager(requireContext())

        rvExpenseCategories.adapter = expenseAdapter
        rvIncomeCategories.adapter = incomeAdapter
    }


    private fun setupButtons() {
        btnAddExpenseCategory.setOnClickListener {
            showAddCategoryDialog("Expense")
        }

        btnAddIncomeCategory.setOnClickListener {
            showAddCategoryDialog("Income")
        }
    }

    private fun observeCategories() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                categoryViewModel.categories.collect { categories ->
                    expenseAdapter.updateData(categories.filter { it.type == "Expense" })
                    incomeAdapter.updateData(categories.filter { it.type == "Income" })
                }
            }
        }
    }

    private fun showAddCategoryDialog(type: String) {
        // create dialog later
    }

    private fun showEditCategoryDialog(category: Category) {
        // edit dialog later
    }
}
