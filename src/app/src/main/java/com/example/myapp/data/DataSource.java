package com.example.myapp.data;

import java.util.List;
import com.example.myapp.model.DataItem;

/**
 * Interface representing a data source that can load and serve data items.
 *
 * @param <T> a type extending DataItem
 *
 * Author: Feiran Wu u7896083
 */
public interface DataSource<T extends DataItem> {

    /**
     * Loads all available data items from the source.
     *
     * @return list of data items
     */
    List<T> loadData();

    /**
     * Retrieves the next available data item.
     *
     * @return the next data item
     */
    T getNextData();
}
