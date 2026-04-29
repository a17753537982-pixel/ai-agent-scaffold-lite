package cn.bugstack.ai.domain.agent.service.armory.matter.skills;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;

public interface ToolSkillsCreateService {
    ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolSkills toolSkills);

    ToolCallback buildToolCallbacks(List<AiAgentConfigTableVO.Module.ChatModel.ToolSkills> toolSkillsList);
}
