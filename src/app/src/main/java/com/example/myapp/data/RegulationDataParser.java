package com.example.myapp.data;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import com.example.myapp.model.RegulationData;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser implementation to convert an XML element into a RegulationData instance.
 */
public class RegulationDataParser implements DataParser<RegulationData> {
    @Override
    public RegulationData parse(Element e) {
        int regulationID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        String regulationName = e.getElementsByTagName("name").item(0).getTextContent();
        int categoryID = Integer.parseInt(e.getElementsByTagName("category_id").item(0).getTextContent());
        String content = e.getElementsByTagName("content").item(0).getTextContent();

        // Parse feedback IDs if available
        List<Integer> feedbackIDList = new ArrayList<>();
        NodeList feedbackIDElements = e.getElementsByTagName("feedback_id");
        for (int i = 0; i < feedbackIDElements.getLength(); i++) {
            int fbID = Integer.parseInt(feedbackIDElements.item(i).getTextContent());
            feedbackIDList.add(fbID);
        }

        return new RegulationData(regulationID, regulationName, categoryID, content, feedbackIDList);
    }
}