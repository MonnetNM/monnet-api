package com.dev.adrian.velasquez.monnet.traffic.controller

import com.dev.adrian.velasquez.monnet.traffic.service.NetworkTrafficService
import com.dev.adrian.velasquez.monnet.traffic.dto.IngestTrafficRequestDto
import com.dev.adrian.velasquez.monnet.traffic.dto.IngestTrafficResponseDto
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Ingestion endpoint for the Go wiretapper. It POSTs batches of captured
 * network flows here; they are persisted to Postgres and become visible to
 * the MCP tools in [com.dev.adrian.velasquez.monnet.mcp.NetworkTrafficMcpTools].
 *
 * Guarded by [com.dev.adrian.velasquez.monnet.config.TrafficIngestApiKeyFilter] —
 * set `monnet.ingest.api-key` before exposing this outside localhost.
 */
@RestController
@RequestMapping("/api/v1/traffic")
@Validated
class NetworkTrafficIngestController(
    private val service: NetworkTrafficService,
) {

    @PostMapping("/ingest")
    fun ingest(@Valid @RequestBody request: IngestTrafficRequestDto): ResponseEntity<IngestTrafficResponseDto> {
        val accepted = service.ingest(request.records)
        return ResponseEntity.status(HttpStatus.CREATED).body(IngestTrafficResponseDto(accepted))
    }
}
