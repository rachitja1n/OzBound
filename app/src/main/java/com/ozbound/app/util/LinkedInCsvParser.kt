package com.ozbound.app.util

data class LinkedInConnection(
    val name: String,
    val company: String,
    val position: String
)

object LinkedInCsvParser {
    fun parse(csvContent: String): List<LinkedInConnection> {
        val lines = csvContent.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return emptyList()

        val headers = splitCsvLine(lines.first()).map { it.trim().lowercase() }
        val nameIndex = headers.indexOfFirst { it == "name" }
        val firstNameIndex = headers.indexOfFirst { it == "first name" }
        val lastNameIndex = headers.indexOfFirst { it == "last name" }
        val companyIndex = headers.indexOfFirst { it == "company" }
        val positionIndex = headers.indexOfFirst { it == "position" || it == "occupation" }

        if ((nameIndex == -1 && (firstNameIndex == -1 || lastNameIndex == -1)) ||
            companyIndex == -1 ||
            positionIndex == -1
        ) return emptyList()

        return lines.drop(1).mapNotNull { line ->
            val cols = splitCsvLine(line)
            val requiredMaxIndex = listOf(nameIndex, firstNameIndex, lastNameIndex, companyIndex, positionIndex)
                .filter { it >= 0 }
                .maxOrNull() ?: return@mapNotNull null
            if (cols.size <= requiredMaxIndex) return@mapNotNull null

            val name = if (nameIndex >= 0) {
                cols[nameIndex].trim()
            } else {
                "${cols[firstNameIndex].trim()} ${cols[lastNameIndex].trim()}".trim()
            }

            LinkedInConnection(
                name = name,
                company = cols[companyIndex].trim(),
                position = cols[positionIndex].trim()
            )
        }
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        line.forEach { char ->
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result += current.toString()
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        result += current.toString()
        return result
    }
}
