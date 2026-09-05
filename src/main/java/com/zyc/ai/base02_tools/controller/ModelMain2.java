package com.zyc.ai.base02_tools.controller;

import com.zyc.ai.base02_tools.tools.ReadFile2;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/base02/modelMain")
public class ModelMain2 {
    // 创建一个model实例
    private final ChatModel chatModel;

    @Autowired
    public ModelMain2(OllamaChatModel chatModel){
        this.chatModel = chatModel;
    }

    @GetMapping("/readFile")
    public String readFileTest(){
        // 1. 构建提示词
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

        ToolCallback[] dateTimeTools = ToolCallbacks.from(new ReadFile2());
        ChatOptions chatOptions = ToolCallingChatOptions.builder()
                .toolCallbacks(dateTimeTools)
                .build();

        Prompt prompt = new Prompt(List.of(systemMessage,userMessage),chatOptions);

        // 2. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        ChatResponse response = chatModel.call(prompt);

        return response.getResult().getOutput().getText();
    }
}
