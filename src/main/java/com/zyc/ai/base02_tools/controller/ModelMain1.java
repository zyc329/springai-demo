package com.zyc.ai.base02_tools.controller;

import com.zyc.ai.base02_tools.tools.ReadFile1;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.ToolCallAdvisor;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.*;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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


    @GetMapping("/readFile")
    public String readFileTest(){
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

        // 获取到我们定义的方法
        Method method = ReflectionUtils.findMethod(ReadFile1.class, "readFile",String.class,String.class);
        // 封装成工具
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
                .internalToolExecutionEnabled(false) // 禁用自动处理
                .build();

        List<Message> messages =new ArrayList<>(List.of(systemMessage,userMessage));

        // 2.构建提示词 绑定工具
        Prompt prompt = new Prompt(messages,chatOptions);

        // 3. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        ChatResponse response = chatModel.call(prompt); // 像ai提问

        // 添加AIMessage
        AssistantMessage aiMessage = response.getResult().getOutput();
        messages.add(aiMessage);

        log.info("======= AI 第一次回答 =======");

        log.info("[response]：{}", aiMessage);

       // 4.执行工具tool_call - 手动实现简易版

        ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();

        while (response.hasToolCalls()){
            // 工具调用
            ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt,response);

            log.info("======= 工具执行结果 =======");
            log.info("[toolExecutionResult]：{}", toolExecutionResult);
            log.info("[toolExecutionResult.conversationHistory]：{}", toolExecutionResult.conversationHistory());

            // 把工具返回结果带入聊天记录里
            messages.add(toolExecutionResult.conversationHistory().get(toolExecutionResult.conversationHistory().size() - 1));

            // 构建新的提示词
            prompt = new Prompt(messages, chatOptions);
            response = chatModel.call(prompt);

            messages.add(response.getResult().getOutput());
        }
               
        // 判断 AI 返回的是否有工具调用
//        while (response.hasToolCalls()) {
//            log.info("======= 开始执行工具调用 =======");
//
//            // 获取 AI 消息中的所有工具调用请求
//            List<AssistantMessage.ToolCall> toolCalls = aiMessage.getToolCalls();
//
//            // 存储所有工具执行结果
//            List<ToolResponseMessage.ToolResponse> toolResponses = new ArrayList<>();
//
//            // 循环处理每个工具调用
//            for (AssistantMessage.ToolCall toolCall : toolCalls) {
//                String toolName = toolCall.name();           // 工具名称
//                String toolArguments = toolCall.arguments(); // 参数 (JSON 字符串)
//                String toolCallId = toolCall.id();           // 调用 ID
//
//                log.info("工具调用：name={}, arguments={}", toolName, toolArguments);
//
//                // 从 chatOptions 中获取工具回调列表
//                List<ToolCallback> toolCallbacks = ((ToolCallingChatOptions) chatOptions).getToolCallbacks();
//
//                // 匹配工具：根据工具名称查找对应的 ToolCallback
//                ToolCallback matchedToolCallback = toolCallbacks.stream()
//                    .filter(callback -> toolName.equals(callback.getToolDefinition().name()))
//                    .findFirst()
//                    .orElseThrow(() -> new IllegalStateException("未找到工具：" + toolName));
//
//                // 执行工具方法并获取到返回结果
//                String toolResult = matchedToolCallback.call(toolArguments, null);
//
//                log.info("工具执行结果：{}", toolResult);
//
//                // 封装成 ToolResponse
//                ToolResponseMessage.ToolResponse toolResponse =
//                    new ToolResponseMessage.ToolResponse(toolCallId, toolName, toolResult);
//                toolResponses.add(toolResponse);
//            }
//
//            // 把所有工具的执行结果打包成一个ToolResponseMessage
//            ToolResponseMessage toolResponseMessage = ToolResponseMessage.builder()
//                .responses(toolResponses)
//                .build();
//
//            // 把工具返回结果带入聊天记录里
//            messages.add(toolResponseMessage);
//
//            // 构建新的提示词，再次调用 AI
//            prompt = new Prompt(messages, chatOptions);
//            response = chatModel.call(prompt);
//
//            // 更新 aiMessage 用于下一次循环判断
//            aiMessage = response.getResult().getOutput();
//            messages.add(aiMessage);
//        }

        // 最后一次调用 AI
        ChatResponse newResponse = chatModel.call(prompt);

        // 打印AI最终返回的文本结果
        log.info("======= AI最终返回的文本结果 =======");
        String finalAnswer = newResponse.getResult().getOutput().getText();
        log.info("AI回答：{}", finalAnswer);

        return finalAnswer;
    }
}
