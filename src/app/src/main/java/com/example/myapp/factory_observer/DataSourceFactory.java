package com.example.myapp.factory_observer;

import android.content.Context;

import com.example.myapp.data.DataParser;
import com.example.myapp.data.DataSource;
import com.example.myapp.data.StreamDataSource;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.DataItem;

/**
 * Factory for creating DataSource instances for different types.
 */
public class DataSourceFactory {
    public enum SourceType { FILE, STREAM }

    /**
     * Create a DataSource of the given type.
     *
     * @param type SourceType enum indicating FILE or STREAM mode.
     * @param context Android Context for asset/file access.
     * @param fileName Name of the XML file in assets.
     * @param parser Parser to convert XML elements into T instances.
     * @param initialCount For STREAM mode, initial number of items to load; ignored in FILE mode.
     * @param <T> Type extending DataItem.
     * @return DataSource<T> instance.
     */
    public static <T extends DataItem> DataSource<T> create(
            SourceType type,
            Context context,
            String fileName,
            DataParser<T> parser,
            int initialCount
    ) {
        if (type == null) {
            throw new IllegalArgumentException("SourceType cannot be null");
        }

        switch (type) {
            case FILE:
                return new XmlDataSource<>(context, fileName, parser);
            case STREAM:
                return new StreamDataSource<>(context, fileName, parser, initialCount);
            default:
                throw new IllegalArgumentException("Unsupported source type: " + type);
        }
    }
}