package com.dev.adrian.velasquez.monnet.security.dto

data class TokenResponseDto(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
)
