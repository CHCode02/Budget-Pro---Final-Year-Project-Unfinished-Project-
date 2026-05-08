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
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import android.widget.Toast

class ChangeSecurityAnswerFragment : Fragment() {

    private lateinit var currentPinBoxes: List<EditText>
    private lateinit var spinnerSecurityQuestion: Spinner
    private lateinit var etSecurityAnswer: EditText
    private lateinit var btnSaveSecurityAnswer: Button
    private lateinit var btnCancelSecurityAnswer: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.change_security_answer_fragment, container, false)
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

        spinnerSecurityQuestion = view.findViewById(R.id.spinnerSecurityQuestion)
        etSecurityAnswer = view.findViewById(R.id.etSecurityAnswer)
        btnSaveSecurityAnswer = view.findViewById(R.id.btnSaveSecurityAnswer)
        btnCancelSecurityAnswer = view.findViewById(R.id.btnCancelSecurityAnswer)

        setupPinBoxFocus(currentPinBoxes)
        setupSecurityQuestionSpinner()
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
        btnSaveSecurityAnswer.setOnClickListener {
            changeSecurityAnswer()
        }

        btnCancelSecurityAnswer.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun changeSecurityAnswer() {
        val currentPin = currentPinBoxes.joinToString("") { it.text.toString() }
        val answer = etSecurityAnswer.text.toString().trim()

        if (currentPin.length != 6) {
            Toast.makeText(requireContext(), "Please enter current 6-digit code", Toast.LENGTH_SHORT).show()
            return
        }

        if (answer.isEmpty()) {
            etSecurityAnswer.error = "Security answer is required"
            return
        }

        val sharedPreferences = requireContext()
            .getSharedPreferences("app_lock_preferences", Context.MODE_PRIVATE)

        val savedPin = sharedPreferences.getString("pin_code", "")

        if (currentPin != savedPin) {
            Toast.makeText(requireContext(), "Current code is incorrect", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedIndex = spinnerSecurityQuestion.selectedItemPosition
        val selectedQuestion = securityQuestions[selectedIndex]

        sharedPreferences.edit()
            .putString("security_question_code", selectedQuestion.questionCode)
            .putString("security_answer", answer)
            .apply()

        Toast.makeText(
            requireContext(),
            "Security answer changed successfully",
            Toast.LENGTH_SHORT
        ).show()

        findNavController().popBackStack()
    }
}
