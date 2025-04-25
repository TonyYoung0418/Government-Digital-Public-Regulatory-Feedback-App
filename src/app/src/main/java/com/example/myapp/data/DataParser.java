package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.DataItem;

/**
 * Parser interface to convert a DOM Element into a DataItem instance.
 * @param <T> Type of DataItem
 */
public interface DataParser<T extends DataItem> {
    /**
     * Parse a DOM Element into a T object.
     * @param element XML Element representing the data
     * @return Parsed T instance
     */
    T parse(Element element);
}
