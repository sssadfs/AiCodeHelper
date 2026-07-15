package org.sdau.aicodehelper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("chat_memory")   //和数据库的表名进行映射
public class ChatMemoryEntity {
    //标识主键字段，并设置主键模式自动递增
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer memoryId;

    //消息列表的json数据
    private String messageJson;
    private Integer messageCount;
    private Date createTime;
    private Date updateTime;
}
