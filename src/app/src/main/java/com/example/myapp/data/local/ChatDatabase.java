package com.example.myapp.data.local;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

/**
 * Singleton RoomDatabase instance that stores chat messages using the ChatMessage entity.
 *
 * Author: Zhihao Li (u7985777)
 */
@Database(entities = { ChatMessage.class }, version = 1, exportSchema = false)
public abstract class ChatDatabase extends RoomDatabase {

    /**
     * Abstract method to get the ChatMessageDao for accessing chat messages.
     *
     * @return ChatMessageDao instance
     */
    public abstract ChatMessageDao chatMessageDao();

    // Singleton instance of ChatDatabase
    private static volatile ChatDatabase INSTANCE;

    /**
     * Returns a singleton instance of the ChatDatabase.
     *
     * @param context application context
     * @return singleton ChatDatabase instance
     */
    public static ChatDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ChatDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ChatDatabase.class,
                                    "chat_database"
                            )
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
