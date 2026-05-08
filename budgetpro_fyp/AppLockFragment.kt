package com.example.budgetpro_fyp

import android.os.Bundle
import androidx.navigation.fragment.findNavController
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import android.app.AlertDialog


class AppLockFragment : PreferenceFragmentCompat() {

    private lateinit var enableAppLockPref: SwitchPreferenceCompat
    private lateinit var changePassCodePref: Preference
    private lateinit var changeSecurityAnswerPref: Preference

    override fun onCreatePreferences(
        savedInstanceState: Bundle?,
        rootKey: String?
    ) {
        setPreferencesFromResource(R.xml.app_lock_preferences, rootKey)

        enableAppLockPref = findPreference("enable_app_lock")!!
        changePassCodePref = findPreference("change_pass_code")!!
        changeSecurityAnswerPref = findPreference("change_security_answer")!!

        updateSecurityPreferences(enableAppLockPref.isChecked)

        enableAppLockPref.setOnPreferenceChangeListener { _, newValue ->
            val isEnabled = newValue as Boolean

            if (isEnabled) {
                findNavController().navigate(R.id.createPinFragment)
                true
            } else {
                showDisableAppLockDialog()
                false
            }
        }

        changePassCodePref.setOnPreferenceClickListener {
            findNavController().navigate(R.id.changePinFragment)
            true
        }

        changeSecurityAnswerPref.setOnPreferenceClickListener {
            findNavController().navigate(R.id.changeSecurityAnswerFragment)
            true
        }
    }

    private fun updateSecurityPreferences(isEnabled: Boolean) {
        changePassCodePref.isEnabled = isEnabled
        changeSecurityAnswerPref.isEnabled = isEnabled

        changePassCodePref.summary = if (isEnabled) {
            "Update your 6-digit passcode"
        } else {
            "Enable App Lock first"
        }

        changeSecurityAnswerPref.summary = if (isEnabled) {
            "Update your recovery security answer"
        } else {
            "Enable App Lock first"
        }
    }

    private fun showDisableAppLockDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Disable App Lock?")
            .setMessage("This will remove your passcode and security answer.")
            .setPositiveButton("Disable") { _, _ ->
                clearAppLockData()
                enableAppLockPref.isChecked = false
                updateSecurityPreferences(false)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                enableAppLockPref.isChecked = true
            }
            .show()
    }

    private fun clearAppLockData() {
        requireContext()
            .getSharedPreferences("app_lock_preferences", android.content.Context.MODE_PRIVATE)
            .edit()
            .remove("pin_code")
            .remove("security_question_code")
            .remove("security_answer")
            .putBoolean("enable_app_lock", false)
            .apply()
    }
}