package com.example.myapp.ai;

public class Message {
    public final String role;
    public final String content;
    public Message(String role, String content) {
        this.role    = role;
        this.content = content;
    }
}
