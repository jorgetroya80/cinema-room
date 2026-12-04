package org.example.cinema.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "cinema")
data class CinemaProperties(
    val rows: Int,
    val columns: Int,
    val statsPassword: String
) {
    init {
        require(statsPassword.isNotBlank()) { "cinema.stats-password must not be blank" }
    }
}

