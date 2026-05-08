package com.example.budgetpro_fyp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment

class FeedbackFragment : Fragment(R.layout.fragment_feedback) {

    private lateinit var etFeedbackMessage: EditText
    private lateinit var btnSubmitFeedback: AppCompatButton

    private val receiverEmail = "rubychenhong@gmail.com"
    private val emailSubject = "User Feedback about Budget Pro"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etFeedbackMessage = view.findViewById(R.id.etFeedbackMessage)
        btnSubmitFeedback = view.findViewById(R.id.btnSubmitFeedback)

        btnSubmitFeedback.setOnClickListener {
            submitFeedback()
        }
    }

    private fun submitFeedback() {
        val feedbackMessage = etFeedbackMessage.text.toString().trim()

        if (feedbackMessage.isEmpty()) {
            etFeedbackMessage.error = "Please enter your feedback"
            return
        }

        openGmailOrBrowser(feedbackMessage)
    }

    private fun openGmailOrBrowser(feedbackMessage: String) {
        val gmailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$receiverEmail")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(receiverEmail))
            putExtra(Intent.EXTRA_SUBJECT, emailSubject)
            putExtra(Intent.EXTRA_TEXT, feedbackMessage)
            setPackage("com.google.android.gm")
        }

        try {
            startActivity(gmailIntent)
        } catch (_: ActivityNotFoundException) {
            openGmailInBrowser(feedbackMessage)
        }
    }

    private fun openGmailInBrowser(feedbackMessage: String) {
        val gmailUrl = Uri.parse(
            "https://mail.google.com/mail/?view=cm" +
                    "&to=${Uri.encode(receiverEmail)}" +
                    "&su=${Uri.encode(emailSubject)}" +
                    "&body=${Uri.encode(feedbackMessage)}"
        )

        val browserIntent = Intent(Intent.ACTION_VIEW, gmailUrl)

        try {
            startActivity(browserIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                "No app found to send feedback",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}