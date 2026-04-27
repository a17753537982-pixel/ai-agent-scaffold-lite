package cn.bugstack.ai.domain.agent.service.armory.matter.mcp.client.impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.matter.mcp.client.ToolMcpCreateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


@Service
@Slf4j
public class LocalToolMcpCreateService implements ToolMcpCreateService {

    @Resource
    protected ApplicationContext applicationContext;

    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolMcp toolMcp) {
        AiAgentConfigTableVO.Module.ChatModel.ToolMcp.LocalParameters localConfig = toolMcp.getLocal();

        //什么样子的bean？肯定是一个ToolCallbackProvider才能提供给ai使用
        ToolCallbackProvider localToolCallbackProvider = (ToolCallbackProvider)applicationContext.getBean(localConfig.getName());
        log.info("Local方法装配 {}", localConfig.getName());
        return localToolCallbackProvider.getToolCallbacks();
    }
}
