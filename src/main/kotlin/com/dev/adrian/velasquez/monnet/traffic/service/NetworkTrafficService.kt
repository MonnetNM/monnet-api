package com.dev.adrian.velasquez.monnet.traffic.service

import com.dev.adrian.velasquez.monnet.traffic.dto.NetworkTrafficRecordDto
import com.dev.adrian.velasquez.monnet.traffic.dto.ProtocolSummaryDto
import com.dev.adrian.velasquez.monnet.traffic.entity.NetworkTraffic
import com.dev.adrian.velasquez.monnet.traffic.repository.NetworkTrafficRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant

private val log = KotlinLogging.logger {}

private const val MAX_PAGE_SIZE = 500

@Service
class NetworkTrafficService(
    private val repository: NetworkTrafficRepository,
) {

    @Transactional
    fun ingest(records: List<NetworkTrafficRecordDto>): Int {
        val entities = records.map {
            NetworkTraffic(
                capturedAt = it.capturedAt,
                protocol = it.protocol.uppercase(),
                sourceIp = it.sourceIp,
                sourcePort = it.sourcePort,
                destinationIp = it.destinationIp,
                destinationPort = it.destinationPort,
                byteCount = it.byteCount,
                packetCount = it.packetCount,
                agentHostname = it.agentHostname,
            )
        }
        repository.saveAll(entities)
        log.debug { "Ingested ${entities.size} network traffic record(s)" }
        return entities.size
    }

    fun recent(limit: Int): List<NetworkTraffic> =
        repository.findAllByOrderByCapturedAtDesc(PageRequest.of(0, limit.coerceIn(1, MAX_PAGE_SIZE)))

    fun bySourceIp(sourceIp: String, limit: Int): List<NetworkTraffic> =
        repository.findBySourceIpOrderByCapturedAtDesc(sourceIp, PageRequest.of(0, limit.coerceIn(1, MAX_PAGE_SIZE)))

    fun since(minutes: Long, limit: Int): List<NetworkTraffic> =
        repository.findByCapturedAtAfterOrderByCapturedAtDesc(
            Instant.now().minus(Duration.ofMinutes(minutes)),
            PageRequest.of(0, limit.coerceIn(1, MAX_PAGE_SIZE)),
        )

    fun summarizeByProtocol(sinceMinutes: Long): List<ProtocolSummaryDto> =
        repository.summarizeByProtocolSince(Instant.now().minus(Duration.ofMinutes(sinceMinutes)))
            .map { ProtocolSummaryDto(it.getProtocol(), it.getConnectionCount(), it.getTotalBytes()) }
}
