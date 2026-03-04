package com.example.boafaqchatbot.history;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatHistoryService {

    private final ChatHistoryRepository repo;

    public ChatHistoryService(ChatHistoryRepository repo) {
        this.repo = repo;
    }

    public void save(String question, String answer, double confidence) {
        repo.save(new ChatHistory(question, answer, confidence));
    }

    public List<ChatHistory> getAll() {
        return repo.findAll();
    }

    public void clear() {
        repo.deleteAll();
    }
}