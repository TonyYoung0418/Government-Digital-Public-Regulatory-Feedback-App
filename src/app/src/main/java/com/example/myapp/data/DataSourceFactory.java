// DataSourceFactory.java
package com.example.myapp.data;

import android.content.Context;
import com.example.myapp.model.FeedbackData;

public class DataSourceFactory {
    public static DataSource<FeedbackData> createFeedbackSource(
            String type, Context ctx, String fileName, int initialCount) {
        if ("file".equalsIgnoreCase(type)) {
            return new FileDataSource(ctx, fileName);
        } else if ("stream".equalsIgnoreCase(type)) {
            return new StreamDataSource(ctx, fileName, initialCount);
        }
        return null;
    }
}
