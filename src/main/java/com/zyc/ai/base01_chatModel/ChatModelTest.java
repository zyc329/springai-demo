package com.zyc.ai.base01_chatModel;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RequiredArgsConstructor
@RestController
@RequestMapping("/chat") // 类级别的请求路径，所有接口都以/chat开头
public class ChatModelTest {
    private final OpenAiChatModel openaiChatModel;

    private final OllamaChatModel ollamaChatModel;

    @GetMapping("/ai/openai/question")
    public String openaiWithAi(@RequestParam(value = "question",defaultValue = "你是谁？") String question){
        // 1.构建Prompt（提问）：封装成标准提问封装，可包含上下文/参数
        Prompt prompt = new Prompt(question);

        // 2. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        ChatResponse response = openaiChatModel.call(prompt);

        // 3. 提取回答内容（从Response中获取AI的回复文本）
        String aiAnswer = response.getResult().getOutput().getText();

        // 4. 返回给前端
        return "你的问题："+question+"\nAI回答："+aiAnswer;
    }

    @GetMapping(value = "/ai/openai/question/stream",produces = "text/html;charset=utf-8")
    public Flux<String> openaiWithAiStream(@RequestParam(value = "question",defaultValue = "你是谁？") String question){
        // 1.构建Prompt（提问）：封装成标准提问封装，可包含上下文/参数
        Prompt prompt = new Prompt(question);

        // 2. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        Flux<ChatResponse> response = openaiChatModel.stream(prompt);
        return response.map(res->res.getResult().getOutput().getText());
    }

    @GetMapping(value = "/ai/openai/question/stream2",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> openaiWithAiStream2(@RequestParam(value = "question",defaultValue = "你是谁？") String question){
        // 1.构建Prompt（提问）：封装成标准提问封装，可包含上下文/参数
        Prompt prompt = new Prompt(question);

        // 2. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        Flux<ChatResponse> response = openaiChatModel.stream(prompt);

        return response.map(res->res.getResult().getOutput().getText());
    }

    @GetMapping("/ai/ollama/question")
    public String ollamaWithAi(@RequestParam(value = "question",defaultValue = "你是谁？") String question){
        // 1.构建Prompt（提问）：封装成标准提问封装，可包含上下文/参数
        Prompt prompt = new Prompt(question);
        // 2. 核心调用：ChatModel的generate方法 → 传入Prompt，返回ChatResponse
        ChatResponse response = ollamaChatModel.call(prompt);
        // 3. 提取回答内容（从Response中获取AI的回复文本）
        String aiAnswer = response.getResult().getOutput().getText();
        // 4. 返回给前端
        return "你的问题："+question+"\nAI回答："+aiAnswer;
    }
}
