package com.example.nutrisnapapp



/**
 * Extracts a display name from an email address.
 * Example: "john.doe@example.com" -> "John Doe"
 * @param email The user's email address.
 * @return A formatted display name.
 */
fun getDisplayNameFromEmail(email: String?): String {
    if (email.isNullOrBlank() || !email.contains('@')) {
        return "User"
    }
    val namePart = email.substringBefore('@')
    return namePart
        .replace(Regex("[._]"), " ") // Replace dots or underscores with spaces
        .split(" ")
        .joinToString(" ") { it.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } }
}