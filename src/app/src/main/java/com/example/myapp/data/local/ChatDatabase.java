package com.example.myapp.data.local;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

/**
 * Room database that holds the chat messages.
 */
@Database(entities = { ChatMessage.class }, version = 1, exportSchema = false)
public abstract class ChatDatabase extends RoomDatabase {
    public abstract ChatMessageDao chatMessageDao();

    // Singleton instance
    private static volatile ChatDatabase INSTANCE;

    public static ChatDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ChatDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ChatDatabase.class,
                                    "chat_database"
                            )
                            .fallbackToDestructiveMigration() // 简易处理版本升级
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
