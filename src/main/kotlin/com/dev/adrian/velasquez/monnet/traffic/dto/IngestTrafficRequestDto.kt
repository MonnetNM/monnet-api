package com.dev.adrian.velasquez.monnet.traffic.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotEmpty

/**
 * Batch network traffic upload by wiretapper
 */
data class IngestTrafficRequestDto(
    @field:NotEmpty
    @field:Valid
    val records: List<NetworkTrafficRecordDto>,
)
