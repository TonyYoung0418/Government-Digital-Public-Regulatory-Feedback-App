package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.UserData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Parser implementation to convert an XML element into a FeedbackData1 instance.
 */
public class FeedbackData1Parser implements DataParser<FeedbackData1> {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final UserDataParser userDataParser;

    public FeedbackData1Parser(UserDataParser userDataParser) {
        this.userDataParser = userDataParser;
    }

    @Override
    public FeedbackData1 parse(Element e) {
        int feedbackID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        int regulationID = Integer.parseInt(e.getElementsByTagName("regulation_id").item(0).getTextContent());
        String content = e.getElementsByTagName("content").item(0).getTextContent();
        boolean isPublic = Boolean.parseBoolean(e.getElementsByTagName("is_public").item(0).getTextContent());

        // Parse the timestamp
        String timestampStr = e.getElementsByTagName("timestamp").item(0).getTextContent();
        LocalDateTime timestamp = LocalDateTime.parse(timestampStr, DATE_FORMATTER);

        int userID = Integer.parseInt(e.getElementsByTagName("user_id").item(0).getTextContent());

        // Parse the UserData if embedded in the XML
        UserData user = null;
        Element userElement = (Element) e.getElementsByTagName("user").item(0);
        if (userElement != null) {
            user = userDataParser.parse(userElement);
        }

        return new FeedbackData1(feedbackID, regulationID, content, isPublic, timestamp, userID, user);
    }
}