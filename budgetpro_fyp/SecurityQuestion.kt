package com.example.budgetpro_fyp

data class SecurityQuestion(
    val questionCode: String,
    val questionText: String
)

val securityQuestions = listOf(
    SecurityQuestion("SQQ01", "What's your primary school name?"),
    SecurityQuestion("SQQ02", "What is your mother's maiden name?"),
    SecurityQuestion("SQQ03", "What was the name of your first pet?"),
    SecurityQuestion("SQQ04", "What city were you born in?"),
    SecurityQuestion("SQQ05", "What is your favourite food?")
)