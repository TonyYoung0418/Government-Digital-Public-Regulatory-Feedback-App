package com.example.myapp.ai;

/**
 * Represents a message used in communication with the language model.
 * Each message has a role (e.g., "user", "system") and content.
 *
 * Author: Zhihao Li (u7985777)
 */
public class Message {

    // The role of the message sender (e.g., "user", "system")
    public final String role;

    // The textual content of the message
    public final String content;

    /**
     * Constructs a new Message.
     *
     * @param role the sender's role
     * @param content the content of the message
     */
    public Message(String role, String content) {
        this.role    = role;
        this.content = content;
    }
}
