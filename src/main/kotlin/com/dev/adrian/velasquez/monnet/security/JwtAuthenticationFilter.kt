package com.dev.adrian.velasquez.monnet.security

import com.dev.adrian.velasquez.monnet.security.service.JwtService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.filter.OncePerRequestFilter

/**
 * Populates the SecurityContext from an `Authorization: Bearer <jwt>` header
 * when present and valid. Leaves the context empty otherwise — it's
 * [SecurityConfig] that decides which paths actually require an authenticated
 * principal, this filter only ever opportunistically authenticates.
 *
 * Wired explicitly into the filter chain by [SecurityConfig] rather than
 * being a `@Component` — it must run as part of Spring Security's chain, not
 * as a second, independently-ordered servlet filter.
 */
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
) : OncePerRequestFilter() {

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val header = request.getHeader("Authorization")
        if (header != null && header.startsWith("Bearer ")) {
            val token = header.removePrefix("Bearer ").trim()
            val subject = jwtService.validateAndGetSubject(token)
            if (subject != null && SecurityContextHolder.getContext().authentication == null) {
                SecurityContextHolder.getContext().authentication =
                    UsernamePasswordAuthenticationToken(subject, null, emptyList())
            }
        }
        filterChain.doFilter(request, response)
    }
}
