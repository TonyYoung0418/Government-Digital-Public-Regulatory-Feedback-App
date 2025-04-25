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
 * Generic XML data source that loads items of type T using a provided DataParser.
 * @param <T> Type of DataItem
 */
public class XmlDataSource<T extends DataItem> implements DataSource<T> {
    private final Context context;
    private final String fileName;
    private final DataParser<T> parser;
    private List<T> dataList;
    private int currentIndex = 0;

    public XmlDataSource(Context context, String fileName, DataParser<T> parser) {
        this.context = context;
        this.fileName = fileName;
        this.parser = parser;
    }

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
                    @SuppressWarnings("unchecked")
                    Element elem = (Element) node;
                    dataList.add(parser.parse(elem));
                }
            }
        } catch (Exception e) {
            Log.e("XmlDataSource", "Failed to load data from XML", e);
        }
        return dataList;
    }

    @Override
    public T getNextData() {
        if (dataList == null || currentIndex >= dataList.size()) {
            return null;
        }
        return dataList.get(currentIndex++);
    }
}