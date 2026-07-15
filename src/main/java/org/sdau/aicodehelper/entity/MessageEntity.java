package org.sdau.aicodehelper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("message")
@AllArgsConstructor
@NoArgsConstructor
public class MessageEntity {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String sender;
    private Integer userId;
    private String content;
    private Date createTime;
}
