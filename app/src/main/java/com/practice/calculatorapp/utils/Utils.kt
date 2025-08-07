package com.practice.calculatorapp.utils

import java.util.Locale


fun handleButtonClick(
    buttonText: String,
    onUpdateExpression: (String) -> Unit,
    onUpdateResult: (String) -> Unit,
    onShowResult: (Boolean) -> Unit,
    currentExpression: String
) {
    var expression = currentExpression

    when (buttonText) {
        "AC" -> {
            onUpdateExpression("0")
            onUpdateResult("")
            onShowResult(false)
        }

        "DEL" -> {
            if (expression.length > 1) {
                expression = expression.dropLast(1)
                onUpdateExpression(expression)
            } else {
                onUpdateExpression("0")
            }
            onShowResult(false)
        }

        "=" -> {
            val result = calculatedResult(expression)
            onUpdateResult(result)
            onShowResult(true)
        }

        "%" -> {
            try {
                // Calculate percentage of the last number
                val lastNumberRegex = Regex("""\d+(\.\d+)?$""")
                val match = lastNumberRegex.find(expression)
                if (match != null) {
                    val number = match.value.toDouble()
                    val percent = number / 100
                    expression = expression.dropLast(match.value.length) + percent.toString()
                    onUpdateExpression(expression)
                }
            } catch (e: Exception) {
                onUpdateExpression("Error")
            }
            onShowResult(false)
        }

        else -> {
            val operatorSet = setOf("+", "-", "*", "/", "%")
            val displayText = if (expression == "0") "" else expression

            val updatedExpression = when (buttonText) {
                "x" -> "*" // Convert for internal logic
                else -> buttonText
            }

            if (updatedExpression in operatorSet) {
                // Prevent starting with an operator
                if (displayText.isEmpty()) return

                // Replace last operator if already present
                if (displayText.last().toString() in operatorSet) {
                    val newExpr = displayText.dropLast(1) + updatedExpression
                    onUpdateExpression(newExpr)
                } else {
                    onUpdateExpression(displayText + updatedExpression)
                }
            } else {
                // Append number or dot normally
                val newExpr =
                    if (displayText == "0") updatedExpression else displayText + updatedExpression
                onUpdateExpression(newExpr)
            }

            onShowResult(false)
        }
    }
}


fun calculatedResult(expression: String): String {
    return try {
        val tokens = tokenize(expression)
        val postfix = infixToPostfix(tokens)
        val result = evaluatePostfix(postfix)
        if (result % 1 == 0.0) result.toInt().toString() else String.format(
            Locale.US, "%.2f", result
        )
    } catch (e: Exception) {
        "Error"
    }
}

// Step 1: Tokenize input string
fun tokenize(expr: String): List<String> {
    val regex = Regex("""\d+(\.\d+)?|[+*/%-]""")
    return regex.findAll(expr.replace(" ", "")).map { it.value }.toList()
}

// Step 2: Convert infix to postfix (Shunting Yard Algorithm)
fun infixToPostfix(tokens: List<String>): List<String> {
    val output = mutableListOf<String>()
    val stack = mutableListOf<String>()
    val precedence = mapOf("+" to 1, "-" to 1, "*" to 2, "/" to 2, "%" to 2)

    for (token in tokens) {
        if (token.matches(Regex("""\d+(\.\d+)?"""))) {
            output.add(token)
        } else {
            while (stack.isNotEmpty() && precedence[token]!! <= precedence[stack.last()]!!) {
                output.add(stack.removeAt(stack.size - 1))
            }
            stack.add(token)
        }
    }
    while (stack.isNotEmpty()) {
        output.add(stack.removeAt(stack.size - 1))
    }
    return output
}

// Step 3: Evaluate postfix expression
fun evaluatePostfix(tokens: List<String>): Double {
    val stack = mutableListOf<Double>()
    for (token in tokens) {
        if (token.matches(Regex("""\d+(\.\d+)?"""))) {
            stack.add(token.toDouble())
        } else {
            val b = stack.removeAt(stack.size - 1)
            val a = stack.removeAt(stack.size - 1)
            val result = when (token) {
                "+" -> a + b
                "-" -> a - b
                "*" -> a * b
                "/" -> a / b
                "%" -> a % b
                else -> throw IllegalArgumentException("Unknown operator: $token")
            }
            stack.add(result)
        }
    }
    return stack.first()
}
