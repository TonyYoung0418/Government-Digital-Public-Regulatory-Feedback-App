// StreamDataSource.java
package com.example.myapp.data;

import android.content.Context;
import com.example.myapp.model.FeedbackData;
import java.util.ArrayList;
import java.util.List;

public class StreamDataSource
        implements DataSource<FeedbackData> {

    private final List<FeedbackData> allData;
    private int currentIndex;

    public StreamDataSource(Context ctx, String fileName, int initialCount) {
        FileDataSource fileSrc = new FileDataSource(ctx, fileName);
        this.allData = fileSrc.loadData();
        this.currentIndex = initialCount;
    }

    @Override
    public List<FeedbackData> loadData() {
        if (currentIndex <= 0 || currentIndex > allData.size())
            return new ArrayList<>(allData);
        return new ArrayList<>(allData.subList(0, currentIndex));
    }

    @Override
    public FeedbackData getNextData() {
        if (currentIndex < allData.size())
            return allData.get(currentIndex++);
        return null;
    }
}

