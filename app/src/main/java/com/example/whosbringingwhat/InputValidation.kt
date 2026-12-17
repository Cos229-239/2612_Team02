package com.example.whosbringingwhat

internal fun parseItemQuantity(input: String): Int? {
    val amount = input.trim().toIntOrNull()
    return amount?.takeIf { it >= 1 }
}

internal fun normalizeInviteCode(input: String): String? {
    val code = input.trim()
    if (code.length != 6 || code.any {
            it !in 'A'..'Z' && it !in 'a'..'z' && it !in '0'..'9'
        }) {
        return null
    }
    return code.uppercase()
}
