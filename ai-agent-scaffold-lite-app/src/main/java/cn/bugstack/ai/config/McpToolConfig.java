package cn.bugstack.ai.config;

import cn.bugstack.ai.domain.agent.service.armory.matter.mcp.server.MyTestMcpService;
import cn.bugstack.ai.domain.agent.service.armory.matter.mcp.server.OrderMcpService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolConfig {

    @Bean("myToolCallbackProvider") // 这个名字对应 YAML 里的 local.name
    public ToolCallbackProvider testTools(MyTestMcpService testService) {
        // 这里的 testService 是 Spring 自动从容器里注入进来的
        return MethodToolCallbackProvider.builder()
                .toolObjects(testService)
                .build();
    }

    // 你以后所有的本地工具，都可以在这里统一“挂牌营业”
    @Bean("orderToolProvider")
    public ToolCallbackProvider orderTools(OrderMcpService orderService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(orderService)
                .build();
    }
}