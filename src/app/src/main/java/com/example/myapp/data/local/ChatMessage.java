package com.example.myapp.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Represents a single chat message stored in the local database.
 * Each message includes text, sender info, and timestamp.
 *
 * Author: Zhihao Li (u7985777)
 */
@Entity(tableName = "chat_messages")
public class ChatMessage {

    // Auto-incremented primary key for each message.
    @PrimaryKey(autoGenerate = true)
    public long id;

    // The actual message content.
    public String text;

    // Whether the message was sent by the user (true) or AI (false).
    public boolean fromUser;

    // The time the message was sent, in Unix milliseconds.
    public long timestamp;

    /**
     * Constructs a ChatMessage instance.
     *
     * @param text      the message content
     * @param fromUser  true if sent by the user
     * @param timestamp the time the message was created
     */
    public ChatMessage(String text, boolean fromUser, long timestamp) {
        this.text      = text;
        this.fromUser  = fromUser;
        this.timestamp = timestamp;
    }
}
