package cn.bugstack.ai.domain.agent.service.armory.node;

import cn.bugstack.ai.domain.agent.model.entity.ArmoryCommandEntity;
import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.model.valobj.AiAgentRegisterVO;
import cn.bugstack.ai.domain.agent.model.valobj.enums.AgentTypeEnum;
import cn.bugstack.ai.domain.agent.service.armory.AbstractArmorySupport;
import cn.bugstack.ai.domain.agent.service.armory.factory.DefaultArmoryFactory;
import cn.bugstack.ai.domain.agent.service.armory.node.workflow.LoopAgentNode;
import cn.bugstack.ai.domain.agent.service.armory.node.workflow.ParallelAgentNode;
import cn.bugstack.ai.domain.agent.service.armory.node.workflow.SequentialAgentNode;
import cn.bugstack.wrench.design.framework.tree.StrategyHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service("agentWorkflowNode")
public class AgentWorkflowNode extends AbstractArmorySupport {

    @Resource
    private LoopAgentNode loopAgentNode;

    @Resource
    private ParallelAgentNode parallelAgentNode;

    @Resource
    private SequentialAgentNode sequentialAgentNode;

    @Resource
    private RunnerNode runnerNode;

    @Override


   // doApply 方法的核心是判断是否配置 agentWorkflows，以及不断的取值（类似for循环），是否取到了最后一个。如果是，则设置 dynamicContext.setCurrentAgentWorkflow(null); 并路由走。
    // 否则，从 agentWorkflows 获取当前步骤的对象并设置到上下文中，以及给步骤 +1 处理。
    protected AiAgentRegisterVO doApply(ArmoryCommandEntity requestParameter, DefaultArmoryFactory.DynamicContext dynamicContext) throws Exception {
        log.info("Ai-agent装配操作-agentWorkFlow");
        AiAgentConfigTableVO aiAgentConfigTableVO = requestParameter.getAiAgentConfigTableVO();
        List<AiAgentConfigTableVO.Module.AgentWorkflow> agentWorkflows = aiAgentConfigTableVO.getModule().getAgentWorkflows();

        if(null==agentWorkflows || agentWorkflows.isEmpty())
        {
            // 设置结果值
            dynamicContext.setCurrentAgentWorkflow(null);
            //路由下一个节点
            return router(requestParameter, dynamicContext);
        }

        int currentIndex = dynamicContext.getCurrentStepIndex();

        if (currentIndex >= agentWorkflows.size()) {
            log.info("工作流节点执行完毕，索引已达边界: {}", currentIndex);
            // 如果越界了，说明这一组 workflow 跑完了
            dynamicContext.setCurrentAgentWorkflow(null);
            // 这里可以考虑重置索引，防止同一个 Context 下次流转回这里又从越界处开始
            // dynamicContext.resetCurrentStepIndex();

            // 路由到下一个主节点（脱离当前 workflow 循环）
            return router(requestParameter, dynamicContext);
        }
        // 设置当前判断流程对象
        dynamicContext.setCurrentAgentWorkflow(agentWorkflows.get(currentIndex));

        // 步骤值增加
        dynamicContext.addCurrentStepIndex();

        return router(requestParameter,dynamicContext);

    }

    //get 则负责节点流转，判断当前节点是否为null，为null则表示没有要处理的节点，直接进入 runnerNode 即可。如果不是 null 则按照不同的 node 流转到子 agent 智能体节点。
    @Override
    public StrategyHandler<ArmoryCommandEntity, DefaultArmoryFactory.DynamicContext, AiAgentRegisterVO> get(ArmoryCommandEntity requestParameter, DefaultArmoryFactory.DynamicContext dynamicContext) throws Exception {

        AiAgentConfigTableVO.Module.AgentWorkflow currentAgentWorkflow = dynamicContext.getCurrentAgentWorkflow();

        if (null == currentAgentWorkflow) {
            return runnerNode;
        }

        String type=currentAgentWorkflow.getType();
        AgentTypeEnum agentTypeEnum = AgentTypeEnum.formType(type);
        if(null==agentTypeEnum)
        {
            throw new RuntimeException("agentFlow is error");
        }

        String node= agentTypeEnum.getNode();

        return switch(node)
        {
            case "loopAgentNode"-> loopAgentNode;
            case"parallelAgentNode"->parallelAgentNode;
            case "sequentialAgentNode"->sequentialAgentNode;
            default ->defaultStrategyHandler;
        };
    }
}
