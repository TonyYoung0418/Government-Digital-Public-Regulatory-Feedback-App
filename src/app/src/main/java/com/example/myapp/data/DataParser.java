package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.DataItem;

/**
 * Interface for parsing an XML Element into a specific DataItem type.
 *
 * @param <T> a type extending DataItem
 *
 * Author: Feiran Wu u7896083
 */
public interface DataParser<T extends DataItem> {

    /**
     * Parses an XML element into an instance of type T.
     *
     * @param element the DOM XML element to parse
     * @return the parsed DataItem object of type T
     */
    T parse(Element element);
}
