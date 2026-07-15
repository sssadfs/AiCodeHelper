package org.sdau.aicodehelper.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import dev.langchain4j.memory.ChatMemory;
import org.apache.ibatis.annotations.Mapper;
import org.sdau.aicodehelper.entity.ChatMemoryEntity;

@Mapper
public interface ChatMemoryMapper extends BaseMapper<ChatMemoryEntity> {
    //BaseMapper已经提供了insert update delete select等方法
    //对于单表操作不需要额外接口

}
