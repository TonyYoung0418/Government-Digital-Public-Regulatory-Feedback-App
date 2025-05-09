package com.example.myapp.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * A single chat message, either from the user or from the AI.
 */
@Entity(tableName = "chat_messages")
public class ChatMessage {
    /** Auto‐increment primary key. */
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** The text content of this message. */
    public String text;

    /** true if this message was sent by the user; false for AI replies. */
    public boolean fromUser;

    /** Unix millis timestamp when this message was created. */
    public long timestamp;

    public ChatMessage(String text, boolean fromUser, long timestamp) {
        this.text      = text;
        this.fromUser  = fromUser;
        this.timestamp = timestamp;
    }
}
