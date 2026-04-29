package cn.bugstack.ai.domain.agent.service.armory.matter.skills.impl;

import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.service.armory.matter.skills.ToolSkillsCreateService;
import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DefaultToolSkillsCreateService implements ToolSkillsCreateService {
    @Override
    public ToolCallback[] buildToolCallback(AiAgentConfigTableVO.Module.ChatModel.ToolSkills toolSkills) {

        String path = toolSkills.getPath();
        String type = toolSkills.getType();

        // 1. 创建一个 SkillsTool
        SkillsTool.Builder builder = SkillsTool.builder();

        // 2. 根据类型添加技能路径
        if ("directory".equals(type)) {
            builder.addSkillsDirectory(path);
        } else if ("resource".equals(type)) {
            builder.addSkillsResource(new ClassPathResource(path));
        }

        // 3. 构建
        ToolCallback skillsTool = builder.build();
        log.info("Tool skills Create {} 路径：{}",type,path);
        // 4. 重点：包装成【长度为1的数组】返回！
        return new ToolCallback[] { skillsTool };

    }

    @Override
    public ToolCallback buildToolCallbacks(List<AiAgentConfigTableVO.Module.ChatModel.ToolSkills> toolSkillsList) {
        if (toolSkillsList == null || toolSkillsList.isEmpty()) return null;

        // 1. 全局只创建一个 Builder，意味着全局只生成一个名为 "Skill" 的工具
        SkillsTool.Builder builder = SkillsTool.builder();

        // 2. 循环所有的配置，把所有的路径都加进这同一个 Builder 里
        for (AiAgentConfigTableVO.Module.ChatModel.ToolSkills toolSkills : toolSkillsList) {
            String path = toolSkills.getPath();
            String type = toolSkills.getType();

            if ("directory".equals(type)) {
                builder.addSkillsDirectory(path);
            } else if ("resource".equals(type)) {
                builder.addSkillsResource(new ClassPathResource(path));
            }
            log.info("Tool skills 待装配项 - 类型: {} 路径：{}", type, path);
        }

        // 3. 最终只构建出一个 ToolCallback 对象，里面包含了所有路径下的技能
        ToolCallback skillsTool = builder.build();
        log.info("所有 Tool skills 已成功合并到一个工具中");

        return skillsTool;
    }
}
