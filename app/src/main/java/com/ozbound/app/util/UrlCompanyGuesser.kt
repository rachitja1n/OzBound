package com.ozbound.app.util

import java.net.URI

object UrlCompanyGuesser {
    fun guessCompany(url: String): String {
        return runCatching {
            val host = URI(url).host.orEmpty().removePrefix("www.")
            val parts = host.split(".")
            when {
                parts.isEmpty() -> ""
                parts.first().equals("linkedin", ignoreCase = true) -> "LinkedIn"
                parts.first().equals("seek", ignoreCase = true) -> "SEEK"
                parts.first().equals("jora", ignoreCase = true) -> "Jora"
                else -> parts.first().replaceFirstChar { it.uppercase() }
            }
        }.getOrDefault("")
    }
}
