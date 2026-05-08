package com.example.budgetpro_fyp

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

class AppLockLoginFragment : Fragment(R.layout.fragment_app_lock) {

    private lateinit var etAppLockPin: EditText
    private lateinit var tvAppLockError: TextView
    private lateinit var btnUnlockApp: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etAppLockPin = view.findViewById(R.id.etAppLockPin)
        tvAppLockError = view.findViewById(R.id.tvAppLockError)
        btnUnlockApp = view.findViewById(R.id.btnUnlockApp)

        btnUnlockApp.setOnClickListener {
            verifyPin()
        }
    }

    private fun verifyPin() {
        val enteredPin = etAppLockPin.text.toString()

        if (enteredPin.length != 6) {
            showError("Enter 6-digit PIN")
            return
        }

        val prefs = requireContext().getSharedPreferences(
            "app_lock_preferences",
            Context.MODE_PRIVATE
        )

        val savedPin = prefs.getString("pin_code", null)

        if (enteredPin == savedPin) {
            findNavController().navigate(
                R.id.homeFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.appLockLoginFragment, true)
                    .build()
            )
        } else {
            showError("Incorrect PIN")
        }
    }

    private fun showError(message: String) {
        tvAppLockError.text = message
        tvAppLockError.visibility = View.VISIBLE
    }
}
