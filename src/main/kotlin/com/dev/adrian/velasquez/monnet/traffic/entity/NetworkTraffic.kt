package com.dev.adrian.velasquez.monnet.traffic.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/**
 * One captured flow / packet-aggregate reported by the Go wiretapper.
 * Rows are written by [com.dev.adrian.velasquez.monnet.traffic.controller.NetworkTrafficIngestController]
 * and read back by the MCP tools in [com.dev.adrian.velasquez.monnet.mcp.NetworkTrafficMcpTools].
 */
@Entity
@Table(name = "network_traffic")
class NetworkTraffic(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "captured_at", nullable = false)
    val capturedAt: Instant,

    @Column(name = "protocol", nullable = false, length = 16)
    val protocol: String,

    @Column(name = "source_ip", nullable = false, length = 45)
    val sourceIp: String,

    @Column(name = "source_port")
    val sourcePort: Int? = null,

    @Column(name = "destination_ip", nullable = false, length = 45)
    val destinationIp: String,

    @Column(name = "destination_port")
    val destinationPort: Int? = null,

    @Column(name = "byte_count", nullable = false)
    val byteCount: Long,

    @Column(name = "packet_count")
    val packetCount: Long? = null,

    @Column(name = "agent_hostname", length = 255)
    val agentHostname: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now(),
)
