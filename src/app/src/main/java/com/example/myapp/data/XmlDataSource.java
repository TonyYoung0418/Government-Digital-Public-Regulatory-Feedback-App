package com.example.myapp.data;

import android.content.Context;
import android.util.Log;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import com.example.myapp.model.DataItem;

/**
 * A generic XML-based data source that reads and parses items of type T from a specified asset file.
 *
 * @param <T> Type extending DataItem
 *
 * Author: Feiran Wu u7896083
 */
public class XmlDataSource<T extends DataItem> implements DataSource<T> {

    // Android context for accessing asset files
    private final Context context;

    // Name of the XML file in the assets folder
    private final String fileName;

    // Parser to convert XML elements into Java objects
    private final DataParser<T> parser;

    // Parsed list of data items
    private List<T> dataList;

    // Current index for streaming next data item
    private int currentIndex = 0;

    /**
     * Constructs an XmlDataSource for reading and parsing data from an XML file.
     *
     * @param context application context
     * @param fileName name of the XML asset file
     * @param parser parser for converting XML elements to T
     */
    public XmlDataSource(Context context, String fileName, DataParser<T> parser) {
        this.context = context;
        this.fileName = fileName;
        this.parser = parser;
    }

    /**
     * Loads all data items from the specified XML file.
     *
     * @return list of parsed data items
     */
    @Override
    public List<T> loadData() {
        dataList = new ArrayList<>();
        try (InputStream is = context.getAssets().open(fileName)) {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(is);
            Element root = doc.getDocumentElement();
            NodeList nodes = root.getChildNodes();
            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                if (node instanceof Element) {
                    Element elem = (Element) node;
                    dataList.add(parser.parse(elem));
                }
            }
        } catch (Exception e) {
            Log.e("XmlDataSource", "Failed to load data from XML", e);
        }
        return dataList;
    }

    /**
     * Returns the next available item in the data list.
     *
     * @return next item or null if no more items
     */
    @Override
    public T getNextData() {
        if (dataList == null || currentIndex >= dataList.size()) {
            return null;
        }
        return dataList.get(currentIndex++);
    }
}