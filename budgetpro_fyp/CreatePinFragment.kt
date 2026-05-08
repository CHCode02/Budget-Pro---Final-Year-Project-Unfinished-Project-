package com.example.budgetpro_fyp

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar

class CreatePinFragment : Fragment() {

    private lateinit var pinBoxes: List<EditText>
    private lateinit var confirmPinBoxes: List<EditText>
    private lateinit var spinnerSecurityQuestion: Spinner
    private lateinit var etSecurityAnswer: EditText
    private lateinit var btnSavePin: Button
    private lateinit var btnCancelPin: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.create_pin_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pinBoxes = listOf(
            view.findViewById(R.id.etPin1),
            view.findViewById(R.id.etPin2),
            view.findViewById(R.id.etPin3),
            view.findViewById(R.id.etPin4),
            view.findViewById(R.id.etPin5),
            view.findViewById(R.id.etPin6)
        )

        confirmPinBoxes = listOf(
            view.findViewById(R.id.etConfirmPin1),
            view.findViewById(R.id.etConfirmPin2),
            view.findViewById(R.id.etConfirmPin3),
            view.findViewById(R.id.etConfirmPin4),
            view.findViewById(R.id.etConfirmPin5),
            view.findViewById(R.id.etConfirmPin6)
        )

        spinnerSecurityQuestion = view.findViewById(R.id.spinnerSecurityQuestion)
        etSecurityAnswer = view.findViewById(R.id.etSecurityAnswer)
        btnSavePin = view.findViewById(R.id.btnSavePin)
        btnCancelPin = view.findViewById(R.id.btnCancelPin)

        setupSecurityQuestionSpinner()
        setupPinBoxFocus(pinBoxes)
        setupPinBoxFocus(confirmPinBoxes)
        setupButtons()
    }

    private fun setupSecurityQuestionSpinner() {
        val questionTexts = securityQuestions.map { it.questionText }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            questionTexts
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSecurityQuestion.adapter = adapter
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
        btnSavePin.setOnClickListener {
            savePin()
        }

        btnCancelPin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun savePin() {
        val pin = pinBoxes.joinToString("") { it.text.toString() }
        val confirmPin = confirmPinBoxes.joinToString("") { it.text.toString() }
        val answer = etSecurityAnswer.text.toString().trim()

        if (pin.length != 6) {
            Toast.makeText(requireContext(), "Please enter 6-digit code", Toast.LENGTH_SHORT).show()
            return
        }

        if (confirmPin.length != 6) {
            Toast.makeText(requireContext(), "Please confirm 6-digit code", Toast.LENGTH_SHORT).show()
            return
        }

        if (pin != confirmPin) {
            Toast.makeText(requireContext(), "Code does not match", Toast.LENGTH_SHORT).show()
            return
        }

        if (answer.isEmpty()) {
            etSecurityAnswer.error = "Security answer is required"
            return
        }

        val selectedIndex = spinnerSecurityQuestion.selectedItemPosition
        val selectedQuestion = securityQuestions[selectedIndex]

        requireContext()
            .getSharedPreferences("app_lock_preferences", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("enable_app_lock", true)
            .putString("pin_code", pin)
            .putString("security_question_code", selectedQuestion.questionCode)
            .putString("security_answer", answer)
            .apply()

        Toast.makeText(requireContext(), "App Lock enabled", Toast.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }
}
