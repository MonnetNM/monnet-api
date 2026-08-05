package com.dev.adrian.velasquez.monnet.security.service

import io.github.oshai.kotlinlogging.KotlinLogging
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.Date
import javax.crypto.SecretKey

private val log = KotlinLogging.logger {}

/**
 * Issues and validates JWTs for the one trusted machine client allowed to
 * call the MCP endpoints (the Koog agent) — this is client-credentials-style
 * issuance, not a general user login system; there's no user store.
 *
 * JWT_SECRET / JWT_CLIENT_ID / JWT_CLIENT_SECRET are meant to be set via env
 * vars everywhere except local dev. Leave any of them unset and this class
 * generates a random value for this process only and logs it once — the same
 * pattern Spring Security itself uses for its default dev user/password.
 */
@Component
class JwtService(
    @Value("\${monnet.jwt.secret:}") configuredSecret: String,
    @Value("\${monnet.jwt.client-id:}") configuredClientId: String,
    @Value("\${monnet.jwt.client-secret:}") configuredClientSecret: String,
    @Value("\${monnet.jwt.issuer:monnet-api}") private val issuer: String,
    @Value("\${monnet.jwt.expiration:PT1H}") private val expiration: Duration,
) {
    private val key: SecretKey =
        if (configuredSecret.isBlank()) {
            log.warn {
                "JWT_SECRET is not set; generated a random signing key for this process only. " +
                    "Tokens won't survive a restart and other instances can't validate them, set JWT_SECRET before deploying."
            }
            Jwts.SIG.HS256.key().build()
        } else {
            Keys.hmacShaKeyFor(configuredSecret.toByteArray())
        }

    private val clientId: String = configuredClientId.ifBlank { randomToken(8) }
    private val clientSecret: String = configuredClientSecret.ifBlank { randomToken(24) }

    init {
        if (configuredClientId.isBlank() || configuredClientSecret.isBlank()) {
            log.warn {
                "JWT_CLIENT_ID/JWT_CLIENT_SECRET not fully set; generated credentials for this process only " +
                    "— client_id=$clientId client_secret=$clientSecret. Set both env vars before deploying."
            }
        }
    }

    val expirationSeconds: Long get() = expiration.seconds

    /** Returns a signed JWT if the credentials match the configured (or generated) client, null otherwise. */
    fun issueTokenForClient(candidateClientId: String, candidateClientSecret: String): String? {
        if (!constantTimeEquals(candidateClientId, clientId) || !constantTimeEquals(candidateClientSecret, clientSecret)) {
            return null
        }
        val now = Instant.now()
        return Jwts.builder()
            .subject(candidateClientId)
            .issuer(issuer)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(expiration)))
            .signWith(key)
            .compact()
    }

    /** Returns the token's subject if it carries a valid, unexpired signature; null otherwise. */
    fun validateAndGetSubject(token: String): String? =
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload.subject
        } catch (e: JwtException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }

    private fun constantTimeEquals(a: String, b: String): Boolean =
        MessageDigest.isEqual(a.toByteArray(), b.toByteArray())

    private fun randomToken(bytes: Int): String {
        val buffer = ByteArray(bytes)
        SecureRandom().nextBytes(buffer)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buffer)
    }
}
