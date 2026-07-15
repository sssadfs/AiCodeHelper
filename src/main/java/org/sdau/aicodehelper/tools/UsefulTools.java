package org.sdau.aicodehelper.tools;

import dev.langchain4j.agent.tool.Tool;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class UsefulTools {
    @Tool("获取当前的日期和时间(北京时间，格式 yyyy-MM-dd HH:mm:ss)")
    public String getCurrentDateTime(){
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));

        //时间日期格式化器，将时间日期对象格式化为指定的字符串日期格式进行输出
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return now.format(formatter);
    }
}
