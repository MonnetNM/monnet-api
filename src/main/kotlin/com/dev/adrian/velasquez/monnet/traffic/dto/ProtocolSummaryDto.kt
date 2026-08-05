package com.dev.adrian.velasquez.monnet.traffic.dto

data class ProtocolSummaryDto(
    val protocol: String,
    val connectionCount: Long,
    val totalBytes: Long,
)
