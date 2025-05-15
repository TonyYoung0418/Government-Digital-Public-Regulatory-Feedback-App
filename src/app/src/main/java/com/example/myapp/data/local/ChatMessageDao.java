package com.example.myapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * Data Access Object (DAO) for querying and inserting chat messages.
 *
 * Author: Zhihao Li (u7985777)
 */
@Dao
public interface ChatMessageDao {

    /**
     * Retrieves all chat messages ordered by timestamp (oldest first).
     *
     * @return LiveData list of all ChatMessage objects
     */
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    LiveData<List<ChatMessage>> getAllMessages();

    /**
     * Inserts a new ChatMessage into the database.
     *
     * @param message the message to insert
     */
    @Insert
    void insert(ChatMessage message);
}
