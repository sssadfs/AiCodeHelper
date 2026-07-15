package org.sdau.aicodehelper;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.sdau.aicodehelper.entity.ChatMemoryEntity;
import org.sdau.aicodehelper.mapper.ChatMemoryMapper;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;

@SpringBootTest
public class MybatisTest {

    @Resource
    private ChatMemoryMapper chatMemoryMapper;

    @Test
    void insert(){
        ChatMemoryEntity chat = new ChatMemoryEntity();

        chat.setMemoryId(999);
        chat.setMessageCount(10);
        chat.setMessageJson("{\"message\":\"瞎聊了几句\"}");
        chat.setCreateTime(new Date());

        chatMemoryMapper.insert(chat);
    }
}
