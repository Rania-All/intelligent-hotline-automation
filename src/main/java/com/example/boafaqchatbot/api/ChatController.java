package com.example.boafaqchatbot.api;

import com.example.boafaqchatbot.service.ChatService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    public ChatService.ChatResponse ask(@RequestBody Map<String, String> body) {
        return chatService.reply(body.get("question"));
    }
}