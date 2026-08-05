package com.dev.adrian.velasquez.monnet.config

import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

private val log = KotlinLogging.logger {}

/**
 * Minimal shared-secret guard for the wiretapper ingestion endpoint.
 *
 * Set `monnet.ingest.api-key` (env `MONNET_INGEST_API_KEY`) before exposing
 * this service beyond localhost; the wiretapper must then send the same
 * value in the `X-API-Key` header on every request under /api/v1/traffic.
 */
@Component
class TrafficIngestApiKeyFilter(
    @Value("\${monnet.ingest.api-key:}") private val expectedApiKey: String,
) : OncePerRequestFilter() {

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        if (!request.requestURI.startsWith("/api/v1/traffic")) {
            filterChain.doFilter(request, response)
            return
        }

        if (expectedApiKey.isBlank()) {
            log.warn { "monnet.ingest.api-key is not set; the traffic ingestion endpoint is unauthenticated." }
            filterChain.doFilter(request, response)
            return
        }

        if (request.getHeader("X-API-Key") != expectedApiKey) {
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.contentType = "application/json"
            response.writer.write("""{"error":"missing or invalid X-API-Key header"}""")
            return
        }

        filterChain.doFilter(request, response)
    }
}
