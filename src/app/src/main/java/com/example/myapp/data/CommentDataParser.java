package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.CommentData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Parser implementation to convert an XML element into a CommentData instance.
 */
public class CommentDataParser implements DataParser<CommentData> {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public CommentData parse(Element e) {
        int commentID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        int feedbackID = Integer.parseInt(e.getElementsByTagName("feedback_id").item(0).getTextContent());
        String content = e.getElementsByTagName("content").item(0).getTextContent();

        // Parse the timestamp from ISO format
        String timestampStr = e.getElementsByTagName("timestamp").item(0).getTextContent();
        LocalDateTime timestamp = LocalDateTime.parse(timestampStr, DATE_FORMATTER);

        int userID = Integer.parseInt(e.getElementsByTagName("user_id").item(0).getTextContent());

        return new CommentData(commentID, feedbackID, content, timestamp, userID);
    }
}