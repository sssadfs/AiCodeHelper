package org.sdau.aicodehelper.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.sdau.aicodehelper.AiCodeHelperService;
import org.sdau.aicodehelper.entity.MessageEntity;
import org.sdau.aicodehelper.service.MessageService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {
    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Resource
    private MessageService messageService;

    //http://localhost:8080/chat/call
    //普通对话接口，使用数据库持久化存储
    @GetMapping("/call")
    public String call(String msg) {
        return aiCodeHelperService.step03PersistentMemoryChat(11, msg);
    }

    //http://localhost:8080/chat/stream?userMsg=今天天气怎么样
    @GetMapping(value = "/stream",produces = "text/plain;charset=UTF-8")
    public Flux<String> stream(String userMsg) {
        try{
            //先存用户问题
            MessageEntity msg = new MessageEntity(null,"鹿哥",12,userMsg,new Date());
            messageService.save(msg);

            StringBuffer answer = new StringBuffer();
            Flux<String> result = aiCodeHelperService.step07StreamChat(12, userMsg);

            return result.map(msgSegment -> {
                //拼接所有的片段
                answer.append(msgSegment);

                return msgSegment;
            }).doOnComplete(()->{
                MessageEntity aiMsg = new MessageEntity(null,"ai",12,answer.toString(),new Date());
                messageService.save(aiMsg);
            });
        }catch (Exception e){
            e.printStackTrace();
            return Flux.just("服务器正在重连，请稍后重试");
        }
    }

    //http://localhost:8080/chat/chatHistory
    @GetMapping("chatHistory")
    public Map<String,Object> chatHistory() {
        Map<String,Object> result = new HashMap<>();
        List<MessageEntity> list = messageService.list(new LambdaQueryWrapper<MessageEntity>().eq(MessageEntity::getUserId,12));

        result.put("code",200);
        result.put("msg","查询成功");
        result.put("data",list);

        return result;
    }
}