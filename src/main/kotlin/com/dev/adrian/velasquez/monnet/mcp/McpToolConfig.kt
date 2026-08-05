package com.dev.adrian.velasquez.monnet.mcp

import org.springframework.ai.tool.ToolCallbackProvider
import org.springframework.ai.tool.method.MethodToolCallbackProvider
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Registers [NetworkTrafficMcpTools] as MCP tools. The MCP server
 * auto-configuration (spring-ai-starter-mcp-server-webmvc) picks up any
 * ToolCallbackProvider bean and exposes its tools to connected MCP clients,
 * e.g. a Koog agent using McpToolRegistryProvider.defaultSseTransport(...).
 */
@Configuration
class McpToolConfig {

    @Bean
    fun networkTrafficToolCallbackProvider(tools: NetworkTrafficMcpTools): ToolCallbackProvider =
        MethodToolCallbackProvider.builder()
            .toolObjects(tools)
            .build()
}
