package cn.bugstack.ai.domain.agent.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 对话命令实体对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class  ChatCommandEntity {

    private String agentId;
    private String userId;
    private String sessionId;

    private List<Content.Text> texts;
    private List<Content.File> files;
    private List<Content.InlineData> inlineDatas;

    @Data
    public static  class Content
    {
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Text
        {
            private String message;
        }
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class File
        {
            private String fileUri;
            private String mimeType;
        }
        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class InlineData
        {
            private byte[] bytes;
            private String mimeType;
        }
    }

    public ChatCommandEntity buildSessionCommand(String agentId, String userId)
    {
        ChatCommandEntity commandEntity=new ChatCommandEntity();
        commandEntity.setAgentId(agentId);
        commandEntity.setUserId(userId);
        return commandEntity;
    }
    public ChatCommandEntity buildChatCommand(String agentId, String userId,String message)
    {
        ChatCommandEntity commandEntity=new ChatCommandEntity();
        commandEntity.setAgentId(agentId);
        commandEntity.setUserId(userId);

        List<Content.Text> texts=new ArrayList<>();
        texts.add(new Content.Text(message));
        commandEntity.setTexts(texts);

        return commandEntity;
    }

}
