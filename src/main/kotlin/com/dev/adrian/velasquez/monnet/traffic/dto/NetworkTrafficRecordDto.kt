package com.dev.adrian.velasquez.monnet.traffic.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant

/**
 * Single traffic record (package) upload by wiretapper
 */
data class NetworkTrafficRecordDto (
    @field:NotNull
    val capturedAt: Instant,

    @field:NotBlank
    @field:Size(max = 16)
    val protocol: String,

    @field:NotBlank
    @field:Size(max = 45)
    val sourceIp: String,

    val sourcePort: Int? = null,

    @field:NotBlank
    @field:Size(max = 45)
    val destinationIp: String,

    val destinationPort: Int? = null,

    @field:NotNull
    @field:Min(0)
    val byteCount: Long,

    val packetCount: Long? = null,

    @field:Size(max = 255)
    val agentHostname: String? = null,
)