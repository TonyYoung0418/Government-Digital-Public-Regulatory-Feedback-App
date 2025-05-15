package com.example.myapp.data;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import com.example.myapp.model.DataItem;

/**
 * Simulates a streaming data source using a preloaded list of items from an XML file.
 * Supports incremental access to data for progressive UI display.
 *
 * @param <T> Type of data extending DataItem
 *
 * Author: Feiran Wu u7896083
 */
public class StreamDataSource<T extends DataItem> implements DataSource<T> {

    // All data loaded from XML file.
    private final List<T> allData;

    // Index of the next item to return.
    private int currentIndex;

    /**
     * Constructs a stream-based data source by loading data from an XML file.
     *
     * @param context Android context for asset access
     * @param fileName name of the XML file in assets
     * @param parser parser to convert XML elements into objects
     * @param initialCount number of items to initially expose in loadData()
     */
    public StreamDataSource(Context context, String fileName, DataParser<T> parser, int initialCount) {
        // Use XmlDataSource to load all items first
        XmlDataSource<T> xmlSource = new XmlDataSource<>(context, fileName, parser);
        this.allData = xmlSource.loadData();
        this.currentIndex = initialCount;
    }

    /**
     * Returns the current list of loaded items, up to the initial count.
     *
     * @return list of T items
     */
    @Override
    public List<T> loadData() {
        if (currentIndex <= 0 || currentIndex > allData.size()) {
            return new ArrayList<>(allData);
        }
        return new ArrayList<>(allData.subList(0, currentIndex));
    }

    /**
     * Retrieves the next item in the stream, or null if all data has been returned.
     *
     * @return next data item or null
     */
    @Override
    public T getNextData() {
        if (currentIndex < allData.size()) {
            return allData.get(currentIndex++);
        }
        return null;
    }
}