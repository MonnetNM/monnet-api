package com.dev.adrian.velasquez.monnet.mcp

import com.dev.adrian.velasquez.monnet.traffic.entity.NetworkTraffic
import com.dev.adrian.velasquez.monnet.traffic.service.NetworkTrafficService
import com.dev.adrian.velasquez.monnet.traffic.dto.ProtocolSummaryDto
import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Component

/**
 * Tools exposed to any MCP client (e.g. a Koog agent connected via SSE:
 * GET /sse for the event stream, then POST JSON-RPC requests to the
 * session-scoped endpoint it returns, /mcp/message?sessionId=...) so it
 * can inspect the network traffic uploaded by the Go wiretapper.
 * Registered as MCP tools by [McpToolConfig].
 */
@Component
class NetworkTrafficMcpTools(
    private val service: NetworkTrafficService,
) {

    @Tool(description = "List the most recently captured network traffic flows, newest first.")
    fun recentTraffic(
        @ToolParam(description = "Maximum number of flows to return (1-500)") limit: Int,
    ): List<NetworkTraffic> = service.recent(limit)

    @Tool(description = "List recently captured network traffic flows involving a given source IP address.")
    fun trafficBySourceIp(
        @ToolParam(description = "Source IP address to filter by") sourceIp: String,
        @ToolParam(description = "Maximum number of flows to return (1-500)") limit: Int,
    ): List<NetworkTraffic> = service.bySourceIp(sourceIp, limit)

    @Tool(description = "List network traffic flows captured within the last N minutes.")
    fun trafficSince(
        @ToolParam(description = "How many minutes back to look") minutes: Long,
        @ToolParam(description = "Maximum number of flows to return (1-500)") limit: Int,
    ): List<NetworkTraffic> = service.since(minutes, limit)

    @Tool(description = "Summarize total bytes and connection counts grouped by protocol over the last N minutes.")
    fun trafficSummaryByProtocol(
        @ToolParam(description = "How many minutes back to summarize") minutes: Long,
    ): List<ProtocolSummaryDto> = service.summarizeByProtocol(minutes)
}
