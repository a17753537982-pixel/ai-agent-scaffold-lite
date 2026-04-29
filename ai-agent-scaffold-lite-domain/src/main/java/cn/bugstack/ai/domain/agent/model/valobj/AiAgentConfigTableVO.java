package cn.bugstack.ai.domain.agent.model.valobj;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Ai Agent 智能体配置表值对象
 *
 * @author xiaofuge bugstack.cn @小傅哥
 * 2025/11/29 10:54
 */
@Data
public class AiAgentConfigTableVO {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 智能体配置
     */
    private Agent agent;//导演

    /**
     * 智能体模块
     */
    private Module module;

    @Data
    public static class Agent {

        /**
         * 智能体ID
         */
        private String agentId;

        /**
         * 智能体名称
         */
        private String agentName;

        /**
         * 智能体描述
         */
        private String agentDesc;

    }

    @Data
    public static class Module {

        private AiApi aiApi;//网线

        private ChatModel chatModel;//引擎 模型+工具

        private List<Agent> agents;//人员-把 List<Agent> 里的每一个配置都 new 成一个具体的 LlmAgent 实例。

        private List<AgentWorkflow> agentWorkflows;//人员怎么合作

        private Runner runner;//启动 到底谁出来接客？ 插件？

        @Data
        public static class Runner {
            private String agentName;
            private List<String> pluginNameList;
        }


        @Data
        public static class AiApi {
            private String baseUrl;
            private String apiKey;
            private String completionsPath = "/v1/chat/completions";
            private String embeddingsPath = "/v1/embeddings";

        }

        @Data
        public static class ChatModel {

            private String model;
            private List<ToolMcp> toolMcpList;
            private List<ToolSkills> toolSkillsList;


            @Data
            public static class ToolMcp {

                //SSE (Server-Sent Events)，直译为“服务器发送事件” 持续不断流式传输的能力，就是 SSE
                //远程云端工具
                private SSEServerParameters sse;

                //Stdio (Standard Input/Output)，即“标准输入输出” 如果这个工具不是在远程服务器上，而就是在你本地电脑上的一个程序
                //本地脚本工具
                private StdioServerParameters stdio;

                //本地bean
                private LocalParameters local;

                @Data
                public static class SSEServerParameters {
                    private String name;
                    private String baseUri;
                    private String sseEndpoint;
                    private Integer requestTimeout = 3000;

                }

                @Data
                public static class StdioServerParameters {
                    private String name;
                    private Integer requestTimeout = 3000;
                    private ServerParameters serverParameters;

                    //command：你要敲的命令（比如 python 或 node）。
                    //args：命令后面的参数（比如 myscript.py）。
                    //env：环境变量（比如给这个脚本配置的数据库密码）。
                    @Data
                    public static class ServerParameters {
                        private String command;
                        private List<String> args;
                        private Map<String, String> env;

                    }
                }

                @Data
                public static class LocalParameters
                {
                    private String name;
                }

            }

            @Data
            public static class ToolSkills
            {
                /**
                 * 类型 包括directory（用户配置，映射进来的）、resource（放在工程之下的)）
                 */
                //resource
                private String type="directory";

                /**
                 * 路径：
                 */
                private String path;
            }
        }

        @Data
        public static class Agent {
            private String name;
            private String instruction;
            private String description;
            private String outputKey;

        }

        @Data
        public static class AgentWorkflow {
            /**
             * 类型；loop、parallel、sequential
             */
            private String type;//loop/parallel//sequential
            private String name;
            private List<String> subAgents;
            private String description;
            private Integer maxIterations = 3;

        }
    }

}
