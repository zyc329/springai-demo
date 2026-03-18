//package com.zyc.ai.base01_chatModel;
//
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//public class HelloSpringAI {
//
//    private final ChatClient chatClient;
//
//    public HelloSpringAI(ChatClient.Builder chatClientBuilder) {
//        this.chatClient = chatClientBuilder.build();
//    }
//
//    @GetMapping("/ai/hello")
//    public String hello(@RequestParam(defaultValue = "你是谁？") String message) {
//        return chatClient.prompt()
//                .user(message)
//                .call()
//                .content();
//    }
//}
