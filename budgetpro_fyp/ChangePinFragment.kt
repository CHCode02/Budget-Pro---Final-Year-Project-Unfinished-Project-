package com.example.budgetpro_fyp

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar

class ChangePinFragment : Fragment() {

    private lateinit var currentPinBoxes: List<EditText>
    private lateinit var newPinBoxes: List<EditText>
    private lateinit var confirmPinBoxes: List<EditText>
    private lateinit var btnSaveChangePin: Button
    private lateinit var btnCancelChangePin: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.change_pin_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentPinBoxes = listOf(
            view.findViewById(R.id.etCurrentPin1),
            view.findViewById(R.id.etCurrentPin2),
            view.findViewById(R.id.etCurrentPin3),
            view.findViewById(R.id.etCurrentPin4),
            view.findViewById(R.id.etCurrentPin5),
            view.findViewById(R.id.etCurrentPin6)
        )

        newPinBoxes = listOf(
            view.findViewById(R.id.etNewPin1),
            view.findViewById(R.id.etNewPin2),
            view.findViewById(R.id.etNewPin3),
            view.findViewById(R.id.etNewPin4),
            view.findViewById(R.id.etNewPin5),
            view.findViewById(R.id.etNewPin6)
        )

        confirmPinBoxes = listOf(
            view.findViewById(R.id.etConfirmPin1),
            view.findViewById(R.id.etConfirmPin2),
            view.findViewById(R.id.etConfirmPin3),
            view.findViewById(R.id.etConfirmPin4),
            view.findViewById(R.id.etConfirmPin5),
            view.findViewById(R.id.etConfirmPin6)
        )

        btnSaveChangePin = view.findViewById(R.id.btnSaveChangePin)
        btnCancelChangePin = view.findViewById(R.id.btnCancelChangePin)

        setupPinBoxFocus(currentPinBoxes)
        setupPinBoxFocus(newPinBoxes)
        setupPinBoxFocus(confirmPinBoxes)
        setupButtons()
    }

    private fun setupPinBoxFocus(boxes: List<EditText>) {
        boxes.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    if (s?.length == 1 && index < boxes.lastIndex) {
                        boxes[index + 1].requestFocus()
                    }
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }
    }

    private fun setupButtons() {
        btnSaveChangePin.setOnClickListener {
            changePin()
        }

        btnCancelChangePin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun changePin() {
        val currentPin = currentPinBoxes.joinToString("") { it.text.toString() }
        val newPin = newPinBoxes.joinToString("") { it.text.toString() }
        val confirmNewPin = confirmPinBoxes.joinToString("") { it.text.toString() }

        if (currentPin.length != 6) {
            Snackbar.make(requireView(), "Please enter current 6-digit code", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (newPin.length != 6) {
            Snackbar.make(requireView(), "Please enter new 6-digit code", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (confirmNewPin.length != 6) {
            Snackbar.make(requireView(), "Please confirm new 6-digit code", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (newPin != confirmNewPin) {
            Snackbar.make(requireView(), "New code does not match", Snackbar.LENGTH_SHORT).show()
            return
        }

        val sharedPreferences = requireContext()
            .getSharedPreferences("app_lock_preferences", Context.MODE_PRIVATE)

        val savedPin = sharedPreferences.getString("pin_code", "")

        if (currentPin != savedPin) {
            Snackbar.make(requireView(), "Current code is incorrect", Snackbar.LENGTH_SHORT).show()
            return
        }

        sharedPreferences.edit()
            .putString("pin_code", newPin)
            .apply()

        Snackbar.make(requireView(), "Pass code changed successfully", Snackbar.LENGTH_SHORT)
            .addCallback(object : Snackbar.Callback() {
                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                    findNavController().popBackStack()
                }
            })
            .show()
    }
}
