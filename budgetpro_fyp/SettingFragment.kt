package com.example.budgetpro_fyp

import android.os.Bundle
import androidx.navigation.fragment.findNavController
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat

class SettingsFragment : PreferenceFragmentCompat() {

    override fun onCreatePreferences(
        savedInstanceState: Bundle?,
        rootKey: String?
    ) {
        setPreferencesFromResource(R.xml.settings_preferences, rootKey)

        findPreference<Preference>("app_lock")?.setOnPreferenceClickListener {
            findNavController().navigate(R.id.appLockFragment)
            true
        }

        findPreference<Preference>("feedback")?.setOnPreferenceClickListener {
            findNavController().navigate(R.id.feedbackFragment)
            true
        }

        findPreference<Preference>("resources")?.setOnPreferenceClickListener {
            findNavController().navigate(R.id.resourceFragment)
            true
        }
    }
}
