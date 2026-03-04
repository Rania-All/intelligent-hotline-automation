package com.example.boafaqchatbot.history;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class ChatHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String question;

    @Column(length = 5000)
    private String answer;

    private double confidence;

    private LocalDateTime timestamp;

    public ChatHistory() {}

    public ChatHistory(String q, String a, double c) {
        this.question = q;
        this.answer = a;
        this.confidence = c;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public double getConfidence() { return confidence; }
    public LocalDateTime getTimestamp() { return timestamp; }
}