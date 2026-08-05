package com.dev.adrian.velasquez.monnet.security.controller

import com.dev.adrian.velasquez.monnet.security.service.JwtService
import com.dev.adrian.velasquez.monnet.security.dto.TokenRequestDto
import com.dev.adrian.velasquez.monnet.security.dto.TokenResponseDto
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Mints a JWT for the one trusted machine client allowed to call the MCP
 * endpoints (see [com.dev.adrian.velasquez.monnet.security.SecurityConfig]).
 * Client-credentials style — there's no user store, just a fixed client
 * id/secret pair configured via JWT_CLIENT_ID/JWT_CLIENT_SECRET.
 *
 * This endpoint itself is intentionally public (anyone can attempt it); the
 * client id/secret check inside [JwtService] is what actually gates it.
 */
@RestController
@RequestMapping("/api/v1/auth")
class AuthTokenController(
    private val jwtService: JwtService,
) {

    @PostMapping("/token")
    fun issueToken(@Valid @RequestBody request: TokenRequestDto): ResponseEntity<Any> {
        val token = jwtService.issueTokenForClient(request.clientId, request.clientSecret)
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("error" to "invalid client credentials"))
        return ResponseEntity.ok(TokenResponseDto(accessToken = token, expiresInSeconds = jwtService.expirationSeconds))
    }
}
