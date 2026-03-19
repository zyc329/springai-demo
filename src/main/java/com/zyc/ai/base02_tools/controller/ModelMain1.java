package com.zyc.ai.base02_tools.controller;

import com.zyc.ai.base02_tools.tools.ReadFile1;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.method.MethodToolCallback;
import org.springframework.ai.tool.support.ToolDefinitions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/base02/modelMain1")
public class ModelMain1 {
    // 创建一个model实例
    private final ChatModel chatModel;

    @Autowired
    public ModelMain1(OpenAiChatModel chatModel){
        this.chatModel = chatModel;
    }

    // 1. 构建消息
    SystemMessage systemMessage = new SystemMessage("""
                        你是一个电脑文件助手，可以使用工具读取并分析内容
        
                        工作流程:
                        1.用户要求读取文件时，立即调用readFile工具
                        2.等待工具返回内容
                        3.读取到文件内容后分析文件总结文件内容
        
                        可用工具清单：
                        - readFile:读取文件内容（使用此工具来获取到文件的内容）
        """);
    UserMessage  userMessage=new UserMessage("""
                读取 /Users/memoriescityz/Desktop/AI/ai-agen-springAI/springAi_demo/src/main/java/com/zyc/ai/base01_chatModel/ChatModelTest.java
                文件并解释里面的代码内容
        """);

    Method method = ReflectionUtils.findMethod(ReadFile1.class, "readFile",String.class,String.class);
    ToolCallback toolCallback = MethodToolCallback.builder()
            .toolDefinition(ToolDefinitions.builder(method)
                    .name("readFile")
                    .description("这是一个可以根据路径提取文件内容的工具")
//                    .inputSchema()
                    .build())
            .toolMethod(method)
            .toolObject(new ReadFile1())
            .build();

    ChatOptions chatOptions = ToolCallingChatOptions.builder()
            .toolCallbacks(toolCallback)
            .build();
    @GetMapping("/readFile")
    public String readFileTest(){
        // 2.构建提示词 绑定工具
        Prompt prompt = new Prompt(List.of(systemMessage,userMessage),chatOptions);

        // 3. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        ChatResponse response = chatModel.call(prompt);

        return response.getResult().getOutput().getText();
    }
}
