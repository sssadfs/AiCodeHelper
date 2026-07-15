package org.sdau.aicodehelper.memory;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import jakarta.annotation.Resource;
import org.sdau.aicodehelper.entity.ChatMemoryEntity;
import org.sdau.aicodehelper.mapper.ChatMemoryMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

//自定义存储对话到数据库中
@Component  //将当前类的对象放入容器中
public class MyChatMemoryStore implements ChatMemoryStore{

    @Resource
    private ChatMemoryMapper chatMemoryMapper;

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        Integer memoryIdInt = toIntegerId(memoryId);
        if (memoryIdInt == null) {
            return new ArrayList<>();
        }

        //查询当前用户的对话记录
        List<ChatMemoryEntity> list = chatMemoryMapper.selectList(
                new LambdaQueryWrapper<ChatMemoryEntity>()
                        .eq(ChatMemoryEntity::getMemoryId, memoryIdInt)
                        .orderByDesc(ChatMemoryEntity::getId)
                        .last("LIMIT 1")
        );
        ChatMemoryEntity chatMemoryEntity = list.isEmpty() ? null : list.get(0);
        //判断是否有对话记录
        if (chatMemoryEntity == null || chatMemoryEntity.getMessageJson() == null) {
            return new ArrayList<>();
        }
        return ChatMessageDeserializer.messagesFromJson(chatMemoryEntity.getMessageJson());
        //序列化json为消息列表
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        Integer memoryIdInt = toIntegerId(memoryId);
        if (memoryIdInt == null) {
            return;
        }

        //查询当前用户的聊天记录
        List<ChatMemoryEntity> list = chatMemoryMapper.selectList(
                new LambdaQueryWrapper<ChatMemoryEntity>()
                        .eq(ChatMemoryEntity::getMemoryId, memoryIdInt)
                        .orderByDesc(ChatMemoryEntity::getId)
                        .last("LIMIT 1")
        );
        ChatMemoryEntity chatMemoryEntity = list.isEmpty() ? null : list.get(0);

        //将消息列表序列化为 JSON
        String json = ChatMessageSerializer.messagesToJson(messages);

        //当前时间
        Date now = new Date();

        //如果不存在，则新增
        if (chatMemoryEntity == null) {
            ChatMemoryEntity chat = new ChatMemoryEntity();
            chat.setMemoryId(memoryIdInt);
            chat.setMessageJson(json);
            chat.setMessageCount(messages.size());
            chat.setCreateTime(now);
            chat.setUpdateTime(now);

            chatMemoryMapper.insert(chat);
        }
        //如果存在，则更新
        else {
            chatMemoryEntity.setMessageJson(json);
            chatMemoryEntity.setMessageCount(messages.size());
            chatMemoryEntity.setUpdateTime(now);

            chatMemoryMapper.updateById(chatMemoryEntity);
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        Integer memoryIdInt = toIntegerId(memoryId);
        if (memoryIdInt == null) {
            return;
        }

        chatMemoryMapper.delete(new
                LambdaQueryWrapper<ChatMemoryEntity>().eq(ChatMemoryEntity::getMemoryId,memoryIdInt)
        );
    }

    /*
     安全地将 memoryId 转换为 Integer，无法转换时返回 null（如 langchain4j 默认的 "default"）
     */
    private static Integer toIntegerId(Object memoryId) {
        try {
            return Integer.valueOf(memoryId.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
