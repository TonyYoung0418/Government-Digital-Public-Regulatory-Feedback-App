package com.example.myapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * DAO for inserting and querying chat messages.
 */
@Dao
public interface ChatMessageDao {
    /** Select all messages in chronological order. */
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    LiveData<List<ChatMessage>> getAllMessages();

    /** Insert a single new message into the database. */
    @Insert
    void insert(ChatMessage message);
}
