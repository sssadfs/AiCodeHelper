package org.sdau.aicodehelper;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;
import jakarta.annotation.Resource;
import org.sdau.aicodehelper.mcp.McpConfig;
import org.sdau.aicodehelper.memory.MyChatMemoryStore;
import org.sdau.aicodehelper.tools.FileSystemTools;
import org.sdau.aicodehelper.tools.UsefulTools;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeHelperFactory {
    @Resource
    private ChatModel qwenChatModel;
    // qwenChatModel 名字一定要和使用的模型一直

    //自定义对话记忆存储，将对话永久保存到MySQL中
    @Resource
    private MyChatMemoryStore myChatMemoryStore;

    @Resource
    private StreamingChatModel streamingChatModel;

    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private FileSystemTools fileSystemTools;

    @Resource
    private ToolProvider webSearchToolProvider;

    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        return AiServices.builder(AiCodeHelperService.class)
                .chatModel(qwenChatModel)
                //流式对话模（在配置模型添加流式模型需要的key），同时pom.xml要引入响应式依赖
                .streamingChatModel(streamingChatModel)
                //多用户会话记忆
                .chatMemoryProvider(memoryId ->
                        MessageWindowChatMemory.builder()
                                .id(memoryId)   //隔离每个用户的记忆空间
                                .maxMessages(10)    //每个用户最多保留近10条的对话记录
                                .chatMemoryStore(myChatMemoryStore) //数据库持久化记忆
                                .build()
                )
//                .contentRetriever(contentRetriever)
                .tools(fileSystemTools, new UsefulTools())
                .toolProvider(webSearchToolProvider)
                .build();
    }
}
