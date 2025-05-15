package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.CommentData;
import com.google.firebase.Timestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Parses an XML element into a CommentData object, including handling of timestamp parsing to Firebase format.
 *
 * Author: Feiran Wu u7896083
 */
public class CommentDataParser implements DataParser<CommentData> {
    // Formatter for parsing ISO 8601 timestamps from XML.
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Parses an XML element into a CommentData object, converting date strings into Firebase Timestamps.
     *
     * @param e the XML element containing comment information
     * @return a CommentData instance
     */
    @Override
    public CommentData parse(Element e) {
        int commentID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        int feedbackID = Integer.parseInt(e.getElementsByTagName("feedbackID").item(0).getTextContent());
        String content = e.getElementsByTagName("content").item(0).getTextContent();

        // Parse the timestamp from ISO format
        String timestampStr = e.getElementsByTagName("timestamp").item(0).getTextContent();
        // Parse the timestamp string into a LocalDateTime using the specified formatter
        LocalDateTime ldt = LocalDateTime.parse(timestampStr, DATE_FORMATTER);

        // Convert the LocalDateTime to an Instant in the system default time zone, then to a java.util.Date
        Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);

        // Construct a FireStore Timestamp from the java.util.Date
        com.google.firebase.Timestamp timestamp = new com.google.firebase.Timestamp(date);

        int userID = Integer.parseInt(e.getElementsByTagName("userID").item(0).getTextContent());

        return new CommentData(commentID, feedbackID, content, timestamp, userID);
    }
}