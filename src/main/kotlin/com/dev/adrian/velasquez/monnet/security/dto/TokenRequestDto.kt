package com.dev.adrian.velasquez.monnet.security.dto

import jakarta.validation.constraints.NotBlank

data class TokenRequestDto(
    @field:NotBlank val clientId: String,
    @field:NotBlank val clientSecret: String,
)
