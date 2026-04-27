package cn.bugstack.ai.domain.agent.service.armory.matter.mcp.client.impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.matter.mcp.client.ToolMcpCreateService;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
public class SSEToolMacpCreateService implements ToolMcpCreateService {
    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.SSEServerParameters sseConfig = toolMcp.getSse();
        String originalBaseUri = sseConfig.getBaseUri();
        String baseUri;
        String sseEndpoint;

        int queryParamStartIndex = originalBaseUri.indexOf("sse");
        if(queryParamStartIndex !=-1)
        {
            baseUri=originalBaseUri.substring(0,queryParamStartIndex-1);
            sseEndpoint=originalBaseUri.substring(queryParamStartIndex-1);
        }else
        {
            baseUri=originalBaseUri;
            sseEndpoint=sseConfig.getSseEndpoint();
        }
        sseEndpoint= StringUtils.isBlank(sseEndpoint) ? "/sse":sseEndpoint;
        //基于 HTTP 的网线
        HttpClientSseClientTransport sseClientTransport = HttpClientSseClientTransport.builder(baseUri)
                .sseEndpoint(sseEndpoint)
                .build();

        //McpClient.sync(...)：创建一个同步客户端.requestTimeout(...)：保命设置。告诉 Agent
        McpSyncClient mcpSyncClient = McpClient.sync(sseClientTransport).requestTimeout(Duration.ofMinutes(sseConfig.getRequestTimeout())).build();

        //.initialize() (握手)
        var init_sse=mcpSyncClient.initialize();
        log.info("Tool SSe MCP Initialized {}",init_sse);
        return SyncMcpToolCallbackProvider.builder()
                .mcpClients(mcpSyncClient).build()
                .getToolCallbacks();
    }
}
