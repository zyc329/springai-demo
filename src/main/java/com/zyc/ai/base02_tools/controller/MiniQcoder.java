package com.zyc.ai.base02_tools.controller;
import com.zyc.ai.base02_tools.tools.FileTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@Slf4j
@RestController
@RequestMapping("/base02/miniQcoder")
public class MiniQcoder {
    // 注入本地Ollama大模型实例
    private final ChatModel chatModel;
    @Autowired
    public MiniQcoder(OllamaChatModel chatModel){
        this.chatModel = chatModel;
    }

    @GetMapping("/generated")
    public String generated(@RequestParam(defaultValue = """
            在桌面创建一个 Spring Boot 项目，要求：
            1. 使用 Maven 运行，端口号 8081
            2. 使用 Spring AI 对接阿里云 DashScope 的 qwen-plus 模型
            3. AI 配置从 application.yaml 读取（配置已存在）
            4. 编写一个简单的 Controller，接受请求并调用 AI 问"你是谁"
            5. 项目命名为 my-spring-ai-demo
            
            请创建完整的项目结构并运行测试
            """) String query){
        // 系统提示词：定义AI角色、运行环境、任务规则、工具使用规范
        SystemMessage systemMessage = new SystemMessage("""
               你是一个项目管理助手，使用工具完成任务。
               当前系统是 macOS，不是 Linux！
        
               桌面路径: /Users/memoriescityz/Desktop
               你的任务是：
               1. 在桌面创建一个 Spring Boot 项目 my-spring-ai-demo
               2. 添加 Spring AI 依赖（pom.xml）
               3. AI 配置从 application.yaml 读取（已有配置，路径：/Users/memoriescityz/Desktop/AI/ai-agen-springAI/springAi_demo/src/main/resources/application.yaml）
               4. 编写 Controller，调用 AI 问"你是谁"
               5. 运行项目测试
               工具：
               1. readFile: 读取文件
               2. writeFile: 写入文件
               3. executeCommand: 执行命令（支持 workingDirectory 参数）
               4. listDirectory: 列出目录
       
               重要规则：
               - workingDirectory 参数会自动切换到指定目录
               - 当使用 workingDirectory 时，不要在 command 中使用 cd
               - Spring Boot 项目用 mvn spring-boot:run 启动
               - 使用管道命令处理交互式输入
       
               回复要简洁，只说做了什么
        """);
        // 用户提问：传入自动化项目创建需求
        UserMessage userMessage = new UserMessage(query);
        // 扫描自定义工具类，批量注册为AI可调用工具
        ToolCallback[] fileTools = ToolCallbacks.from(new FileTools());
        // 开启工具调用能力，绑定自定义工具集
        ChatOptions chatOptions = ToolCallingChatOptions.builder()
                .toolCallbacks(fileTools)
                .build();
        // 组装完整对话上下文
        Prompt prompt = new Prompt(List.of(systemMessage,userMessage),chatOptions);
        // 调用大模型，自动触发工具调用链路
        ChatResponse chatResponse = chatModel.call(prompt);
        // 打印最终执行结果并返回前端
        log.info("【调用完成】:{}",chatResponse.getResult().getOutput().getText());
        return chatResponse.getResult().getOutput().getText();
    }
}