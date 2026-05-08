package com.example.budgetpro_fyp

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(R.layout.activity_main) {

    private lateinit var navController: NavController
    private var currentDestinationId: Int = R.id.homeFragment

    private val topLevelDestinations = setOf(
        R.id.homeFragment,
        R.id.categoryFragment,
        R.id.reportFragment,
        R.id.calenderFragment
    )

    private val appBarConfig = AppBarConfiguration(topLevelDestinations)

    private val options = NavOptions.Builder()
        .setLaunchSingleTop(true)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            ?: throw IllegalStateException("NavHostFragment not found")

        navController = navHostFragment.navController

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fab_add)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        setSupportActionBar(toolbar)
        bottomNav.setupWithNavController(navController)
        setupActionBarWithNavController(navController, appBarConfig)

        bottomNav.labelVisibilityMode = BottomNavigationView.LABEL_VISIBILITY_SELECTED

        navController.addOnDestinationChangedListener { _, destination, _ ->
            Log.d("NAV", "Now at: ${destination.label}")

            currentDestinationId = destination.id
            invalidateOptionsMenu()

            if (destination.id in topLevelDestinations) {
                bottomNav.visibility = View.VISIBLE
                fabAdd.visibility = View.VISIBLE
            } else {
                bottomNav.visibility = View.GONE
                fabAdd.visibility = View.GONE
            }
        }

        //checkAppLockOnStart()

        navController.addOnDestinationChangedListener { _, destination, _ ->
            Log.d("NAV_DEBUG", "Destination id=${destination.id}, label=${destination.label}")
        }

        fabAdd.setOnClickListener {
            showTransactionTypeDialog()
        }
    }

    private fun checkAppLockOnStart() {
        val prefs = getSharedPreferences("app_lock_preferences", MODE_PRIVATE)
        val isAppLockEnabled = prefs.getBoolean("enable_app_lock", false)
        val pinCode = prefs.getString("pin_code", null)

        if (isAppLockEnabled && !pinCode.isNullOrBlank()) {
            navController.navigate(
                R.id.appLockLoginFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.homeFragment, true)
                    .build()
            )
        }
    }

    private fun showTransactionTypeDialog() {
        val transactionTypes = arrayOf("Income", "Expense")

        AlertDialog.Builder(this)
            .setTitle("Choose Transaction Type")
            .setItems(transactionTypes) { _, which ->
                val selectedType = transactionTypes[which]

                val bundle = Bundle().apply {
                    putString("transactionType", selectedType)
                }

                navController.navigate(R.id.transactionFragment, bundle)
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.overflow_menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.settingFragment)?.isVisible =
            currentDestinationId in topLevelDestinations

        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.homeFragment -> {
                navController.navigate(R.id.homeFragment, null, options)
                true
            }

            R.id.settingFragment -> {
                navController.navigate(R.id.settingFragment, null, options)
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
