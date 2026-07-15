package org.sdau.aicodehelper;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.sdau.aicodehelper.dto.UserDto;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeHelperApplicationTests {
    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Test
    void step01Chat1(){
        String result1 = aiCodeHelperService.step01Chat1("你好，我是铁蛋");
        System.out.println(result1);

        //大模型没有记忆
        String result2 = aiCodeHelperService.step01Chat1("你好，我是谁");
        System.out.println(result2);
    }

    @Test
    void step01Chat2(){
        String result = aiCodeHelperService.step01Chat2("写一个冒泡排序");
        System.out.println(result);
    }

    @Test
    void step02MultiUserChatTest(){
        //测试是否有记忆
        String result1 = aiCodeHelperService.step02MultiUserChat(1,"你好，我是铁蛋");

        String result2 = aiCodeHelperService.step02MultiUserChat(1,"你好，我是谁");
        System.out.println("user1的回复：\n" + result2);

        String result3 = aiCodeHelperService.step02MultiUserChat(3,"你好，我是谁");
        System.out.println("user3的回复：\n" + result3);
    }

    @Test
    void step03PersistentMemoryChatTest(){
//        String result1 = aiCodeHelperService.step03PersistentMemoryChat(4,"你好，我是峡谷程序员 卤蛋");
//        System.out.println("长久化记忆测试结果：\n" + result1);

        String result2 = aiCodeHelperService.step03PersistentMemoryChat(4,"你好，我是谁来着");
        System.out.println("长久化记忆测试结果：\n" + result2);
    }

    @Test
    void step04PromptEngineeringChatTest(){
        String prompt = """
                请展示一位程序员的信息
                请严格按照以下格式输出内容:
                {
                  'name': 人员姓名
                  'age': 年龄数字
                  'sex': 性别
                  'workHours': 工作时长
                  'address': 现住址
                }
                只返回上述格式的内容，不要添加任何额外解释""";

        String result = aiCodeHelperService.step03PersistentMemoryChat(4, prompt);
        //手动解析成json格式
        System.out.println("提示词工程测试结果：\n" + result);
    }

    @Test
    void step05StructureOutputChatTest(){
        String prompt = "请展示一位程序员的信息";

        UserDto result = aiCodeHelperService.step05StructuredOutputChat(5, prompt);
        System.out.println("结构化输出测试，直接得到Java对象：\n" + result);
    }

    @Test
    void step06StructuredOutputChatTest(){
        String usrMsg = "你好，我是程序员小黑，已经学习编程两年半，请给我制定一份学习报告，Java方向";

        AiCodeHelperService.LearningReport report = aiCodeHelperService.step06StructuredOutputForRecord(6, usrMsg);
        System.out.println("学习报告，record对象：\n" + report);

        System.out.println("姓名：" + report.name());
        System.out.println("学习建议列表：\n");
        report.suggestionsList().forEach(s -> System.out.println(" - " + s));
    }

    @Test
    void step07StreamChatTest(){
        aiCodeHelperService.step07StreamChat(7,"用5句话介绍一下Java语言的特点")
                .doOnNext(chunk -> {
                    System.out.print(chunk);
                    System.out.flush(); //每收到一个字符，立刻刷新到控制台
                }).doOnComplete(()-> System.out.println("\n---流式输出完成"))
                .blockLast();   //在单元测试用例，阻塞等待
    }

    @Test
    void step08RagChatTest(){
        String usrMsg1 = "有哪些适合自学Java项目资源";
        String usrMsg2 = "给我提供电商秒杀项目的学习链接";
        String usrMsg3 = "Python有哪些好的学习方法";

        String result = aiCodeHelperService.step08RagChat(8,usrMsg3);
        System.out.println("RAG回答结果：\n" + result);
    }

    @Test
    void step09ToolChatTest() {
        String userMsg1 ="我的 D 盘目录下有哪些文件";
        String userMsg2 = "2026年6月关于ai大模型有什么重要新闻？";

        String result = aiCodeHelperService.step09ToolChat(9, userMsg2);
        System.out.println("mcp工具测试结果：\n" + result);
    }
}
