package org.sdau.aicodehelper;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import org.sdau.aicodehelper.dto.UserDto;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AiCodeHelperService {
    //SystemMessage UserMessage AssistantMessage
    @SystemMessage("你是一个编程助手")
    String step01Chat1(String msg);

    @SystemMessage(fromResource = "system-prompt.txt")
    String step01Chat2(String msg);

    @SystemMessage(fromResource = "system-prompt.txt")
    String step02MultiUserChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    //注意，调用此方法时，Factory工厂中的.chatMemoryStore(myChatMemoryStore) 代码已开启，测试step02的话需要注释掉
    @SystemMessage(fromResource = "system-prompt.txt")
    String step03PersistentMemoryChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    //通过精心设计的提示词让大模型按照指定的json格式输出内容
    @SystemMessage(fromResource = "system-prompt.txt")
    String step04PromptEngineeringChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    @SystemMessage(fromResource = "system-prompt.txt")
    UserDto step05StructuredOutputChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    /*
    Java16+新增的关键字
    是一个不可变数据类的简单写法，能够自动生成constructor getters setters hashcode toString
    */
    record LearningReport(String name, List<String> suggestionsList) {};
    @SystemMessage(fromResource = "system-prompt.txt")
    LearningReport step06StructuredOutputForRecord(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    @SystemMessage(fromResource = "system-prompt.txt")
    Flux<String> step07StreamChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    @SystemMessage(fromResource = "system-prompt.txt")
    String step08RagChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);

    @SystemMessage(fromResource = "system-prompt.txt")
    String step09ToolChat(@MemoryId Integer memoryId, @UserMessage String systemMessage);
}
