package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.FeedbackData;

/**
 * Parser implementation to convert an XML element into a FeedbackData instance.
 */
public class FeedbackDataParser implements DataParser<FeedbackData> {
    @Override
    public FeedbackData parse(Element e) {
        int id = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        int advisorId = Integer.parseInt(e.getElementsByTagName("advisor_id").item(0).getTextContent());
        int regulationId = Integer.parseInt(e.getElementsByTagName("regulation_id").item(0).getTextContent());
        String feedback = e.getElementsByTagName("feedback").item(0).getTextContent();
        return new FeedbackData(id, advisorId, regulationId, feedback);
    }
}
