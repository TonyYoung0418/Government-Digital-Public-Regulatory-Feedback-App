// FileDataSource.java
package com.example.myapp.data;

import android.content.Context;
import android.util.Log;

import com.example.myapp.model.FeedbackData;
import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import javax.xml.parsers.*;
import org.w3c.dom.*;

public class FileDataSource
        implements DataSource<FeedbackData> {
    private final Context context;
    private final String fileName;
    private List<FeedbackData> dataList;
    private int currentIndex = 0;

    public FileDataSource(Context ctx, String fileName) {
        this.context = ctx;
        this.fileName = fileName;
    }

    @Override
    public List<FeedbackData> loadData() {
        List<FeedbackData> dataList = new ArrayList<>();
        Log.d("FileDataSource", "Start parsing FeedbackData XML");
        try (InputStream is = context.getAssets().open(fileName)) {
            DocumentBuilder builder = DocumentBuilderFactory
                    .newInstance()
                    .newDocumentBuilder();
            Document doc = builder.parse(is);


            NodeList items = doc.getDocumentElement()
                    .getElementsByTagName("FeedbackData");
            for (int i = 0; i < items.getLength(); i++) {
                Element e = (Element) items.item(i);

                int id = Integer.parseInt(
                        e.getElementsByTagName("id")
                                .item(0)
                                .getTextContent()
                );
                int advisorId = Integer.parseInt(
                        e.getElementsByTagName("advisor_id")
                                .item(0)
                                .getTextContent()
                );
                int regulationId = Integer.parseInt(
                        e.getElementsByTagName("regulation_id")
                                .item(0)
                                .getTextContent()
                );
                String fb = e
                        .getElementsByTagName("feedback")
                        .item(0)
                        .getTextContent();

                Log.d("FileDataSource", "Parsed FeedbackData id=" + id);
                dataList.add(new FeedbackData(id, advisorId, regulationId, fb));
            }
        } catch (Exception ex) {
            Log.e("FileDataSource", "Error parsing FeedbackData XML", ex);
        }
        return dataList;
    }

    @Override
    public FeedbackData getNextData() {
        if (dataList == null) return null;
        if (currentIndex < dataList.size()) {
            return dataList.get(currentIndex++);
        }
        return null;
    }
}
