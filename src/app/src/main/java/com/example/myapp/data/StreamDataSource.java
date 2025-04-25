package com.example.myapp.data;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import com.example.myapp.model.DataItem;

/**
 * Generic stream data source that simulates streaming of loaded XML items.
 * @param <T> Type of DataItem
 */
public class StreamDataSource<T extends DataItem> implements DataSource<T> {
    private final List<T> allData;
    private int currentIndex;

    public StreamDataSource(Context context, String fileName, DataParser<T> parser, int initialCount) {
        // Use XmlDataSource to load all items first
        XmlDataSource<T> xmlSource = new XmlDataSource<>(context, fileName, parser);
        this.allData = xmlSource.loadData();
        this.currentIndex = initialCount;
    }

    @Override
    public List<T> loadData() {
        if (currentIndex <= 0 || currentIndex > allData.size()) {
            return new ArrayList<>(allData);
        }
        return new ArrayList<>(allData.subList(0, currentIndex));
    }

    @Override
    public T getNextData() {
        if (currentIndex < allData.size()) {
            return allData.get(currentIndex++);
        }
        return null;
    }
}