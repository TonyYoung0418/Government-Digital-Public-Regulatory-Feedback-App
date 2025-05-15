package com.example.myapp.factory_observer;

import android.content.Context;

import com.example.myapp.data.DataParser;
import com.example.myapp.data.DataSource;
import com.example.myapp.data.StreamDataSource;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.DataItem;

/**
 * Factory for creating DataSource instances, supporting both file-based and streaming sources.
 *
 * Author: Feiran Wu u7896083
 */
public class DataSourceFactory {

    /**
     * Enum representing the source type: full XML load (FILE) or simulated streaming (STREAM).
     */
    public enum SourceType { FILE, STREAM }

    /**
     * Creates a DataSource of the specified type using the provided parser and file.
     *
     * @param type         the data source type (FILE or STREAM)
     * @param context      the application context for accessing assets
     * @param fileName     the XML file name in assets
     * @param parser       a parser to convert XML nodes to model instances
     * @param initialCount used only for STREAM sources (ignored for FILE)
     * @param <T>          a class extending DataItem
     * @return a configured DataSource instance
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