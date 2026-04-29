package cn.bugstack.ai.test.api.tool.skills;

import com.anthropic.models.beta.skills.SkillCreateParams;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import lombok.extern.slf4j.Slf4j;
import org.springaicommunity.agent.tools.SkillsTool;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.core.io.ClassPathResource;

import java.time.Duration;
import java.util.ArrayList;

/**
 * Spring Ai Tool
 *
 * @author xiaofuge bugstack.cn @小傅哥
 * 2025/12/14 09:51
 */
@Slf4j
public class SpringAiToolTest {

    public static void main(String[] args) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://z.apiyihe.org")
                .apiKey("sk-YwRAjZURPReyhdrGyF2m0prvkhC2sr95bDj9PXeufaDq4Zr6")
                .completionsPath("v1/chat/completions")
                .embeddingsPath("v1/embeddings")
                .build();

        ToolCallback toolCallback01 = SkillsTool.builder()
                .addSkillsDirectory("/Users/luckydragon/Desktop/DDD/ai-agent-scaffold-lite/docs/dev-ops/agent/skills")
                .addSkillsResource(new ClassPathResource("agent/skills"))
                .build();

        ChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model("gpt-4.1")
                        .toolCallbacks(new ArrayList<>(){
                            {
                                add(toolCallback01);
                            }
                        })
                        .build())
                .build();

        String call = chatModel.call("你有什么技能？");

        log.info("测试结果:{}", call);
    }


}
