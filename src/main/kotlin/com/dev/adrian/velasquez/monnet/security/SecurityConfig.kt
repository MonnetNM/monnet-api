package com.dev.adrian.velasquez.monnet.security

import com.dev.adrian.velasquez.monnet.security.service.JwtService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

/**
 * Stateless JWT auth for the MCP endpoints only. The Koog agent calls
 * POST /api/v1/auth/token once (see [com.dev.adrian.velasquez.monnet.security.controller.AuthTokenController])
 * to get a Bearer token, then presents it on every /sse and /mcp/message
 * call. The wiretapper's ingestion endpoint under /api/v1/traffic is
 * deliberately left out of this, it keeps its own, separate X-API-Key
 * check ([com.dev.adrian.velasquez.monnet.config.TrafficIngestApiKeyFilter]);
 * two machine clients, two independent credentials.
 */
@Configuration
class SecurityConfig(
    private val jwtService: JwtService,
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/sse", "/mcp/message").authenticated()
                it.anyRequest().permitAll()
            }
            .addFilterBefore(JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}
