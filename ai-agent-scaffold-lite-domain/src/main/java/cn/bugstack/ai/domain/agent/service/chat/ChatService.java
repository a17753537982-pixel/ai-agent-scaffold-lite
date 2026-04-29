package cn.bugstack.ai.domain.agent.service.chat;

import cn.bugstack.ai.domain.agent.model.entity.ChatCommandEntity;
import cn.bugstack.ai.domain.agent.model.valobj.AiAgentConfigTableVO;
import cn.bugstack.ai.domain.agent.model.valobj.AiAgentRegisterVO;
import cn.bugstack.ai.domain.agent.model.valobj.properties.AiAgentAutoConfigProperties;
import cn.bugstack.ai.domain.agent.service.IChatService;
import cn.bugstack.ai.domain.agent.service.armory.factory.DefaultArmoryFactory;
import cn.bugstack.ai.types.enums.ResponseCode;
import cn.bugstack.ai.types.exception.AppException;
import com.google.adk.events.Event;
import com.google.adk.runner.InMemoryRunner;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import io.reactivex.rxjava3.core.Flowable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Slf4j
public class ChatService implements IChatService {

    @Resource
    private DefaultArmoryFactory defaultArmoryFactory;

    @Resource
    private AiAgentAutoConfigProperties aiAgentAutoConfigProperties;

    private final Map<String, String> userSessions = new ConcurrentHashMap<>();

    @Override
    public List<AiAgentConfigTableVO.Agent> queryAiAgentConfigList() {
        List<AiAgentConfigTableVO.Agent> lists=new ArrayList<>();

        Map<String, AiAgentConfigTableVO> tables = aiAgentAutoConfigProperties.getTables();
        for(AiAgentConfigTableVO vo :tables.values())
        {
            if(vo.getAgent() !=null)
            {
                lists.add(vo.getAgent());
            }

        }
        return lists;
    }

    @Override
    public String createSession(String agentId, String userId) {

        AiAgentRegisterVO aiAgentRegisterVO = defaultArmoryFactory.getAiAgentRegisterVO(agentId);
        if(aiAgentRegisterVO==null)
        {
            throw new AppException(ResponseCode.E0002.getCode(),ResponseCode.E0002.getInfo());
        }
        String appName = aiAgentRegisterVO.getAppName();

        InMemoryRunner runner = aiAgentRegisterVO.getRunner();

        // 组合 Key：确保不同智能体的同一用户拥有不同的 Session
        String cacheKey = agentId + "_" + userId;

        //创建/获取 SessionId
        return userSessions.computeIfAbsent(cacheKey,key->{
            Session session= runner.sessionService().createSession(appName,userId).blockingGet();
            return session.id();
                }
        );
    }

    @Override
    public List<String> handleMessage(String agentId, String userId, String message) {
        AiAgentRegisterVO aiAgentRegisterVO = defaultArmoryFactory.getAiAgentRegisterVO(agentId);
        if(aiAgentRegisterVO==null)
        {
            throw new AppException(ResponseCode.E0002.getCode(),ResponseCode.E0002.getInfo());
        }
        String sessionId = createSession(agentId, userId);
        return handleMessage(agentId,userId,sessionId,message);
    }

    @Override
    public List<String> handleMessage(String agentId, String userId, String sessionId, String message) {
        AiAgentRegisterVO aiAgentRegisterVO = defaultArmoryFactory.getAiAgentRegisterVO(agentId);
        if(aiAgentRegisterVO==null)
        {
            throw new AppException(ResponseCode.E0002.getCode(),ResponseCode.E0002.getInfo());
        }
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();

        //变长参数Part.fromText(message), Part.fromBytes(imageBytes) 可以增加很多
        Content userMsg = Content.fromParts(Part.fromText(message));

        //异步执行 runAsync
        Flowable<Event> events = runner.runAsync(userId, sessionId, userMsg);

        List<String> outputs=new ArrayList<>();

        //blockingForEach：这就是“守在那”。每传过来一个字，我就把它塞进袋子里
        events.blockingForEach(event->outputs.add(event.stringifyContent()));
        return outputs;
    }

    @Override
    public Flowable<Event> handleMessageStream(String agentId, String userId, String sessionId, String message) {
        AiAgentRegisterVO aiAgentRegisterVO = defaultArmoryFactory.getAiAgentRegisterVO(agentId);
        if(aiAgentRegisterVO==null)
        {
            throw new AppException(ResponseCode.E0002.getCode(),ResponseCode.E0002.getInfo());
        }
        InMemoryRunner runner = aiAgentRegisterVO.getRunner();
        Content userMsg = Content.fromParts(Part.fromText(message));//role("user")注意内部硬编码了role 注意表
        return runner.runAsync(userId, sessionId, userMsg);
    }

    @Override
    public List<String> handleMessage(ChatCommandEntity chatCommandEntity) {
        AiAgentRegisterVO aiAgentRegisterVO = defaultArmoryFactory.getAiAgentRegisterVO(chatCommandEntity.getAgentId());
        if(aiAgentRegisterVO==null)
        {
            throw new AppException(ResponseCode.E0002.getCode(),ResponseCode.E0002.getInfo());
        }
        List<Part> parts=new ArrayList<>();

        List<ChatCommandEntity.Content.Text> texts = chatCommandEntity.getTexts();
        if(null !=texts && !texts.isEmpty())
        {
            for(ChatCommandEntity.Content.Text text:texts)
            {
                parts.add(Part.fromText(text.getMessage()));
            }
        }
        List<ChatCommandEntity.Content.File> files = chatCommandEntity.getFiles();
        if(null !=files && !files.isEmpty())
        {
            for(ChatCommandEntity.Content.File file:files)
            {
                parts.add(Part.fromUri(file.getFileUri(),file.getMimeType()));
            }
        }

        List<ChatCommandEntity.Content.InlineData> inlineDatas = chatCommandEntity.getInlineDatas();
        if(null !=inlineDatas && !inlineDatas.isEmpty())
        {
            for(ChatCommandEntity.Content.InlineData inlineData:inlineDatas)
            {
                parts.add(Part.fromBytes(inlineData.getBytes(),inlineData.getMimeType()));
            }
        }

        Content content = Content.builder().role("user").parts(parts).build();

        InMemoryRunner runner = aiAgentRegisterVO.getRunner();
        //异步执行 runAsync
        Flowable<Event> events = runner.runAsync(chatCommandEntity.getUserId(),chatCommandEntity.getSessionId(),content);

        List<String> outputs=new ArrayList<>();

        //blockingForEach：这就是“守在那”。每传过来一个字，我就把它塞进袋子里
        events.blockingForEach(event->outputs.add(event.stringifyContent()));

        return outputs;

    }

    @Override
    public void clear() {
        userSessions.clear();
    }
}
