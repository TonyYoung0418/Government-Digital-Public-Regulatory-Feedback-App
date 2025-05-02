package com.example.myapp.data;

import org.w3c.dom.Element;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.model.UserData;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Parser implementation to convert an XML element into a FeedbackData1 instance.
 */
public class FeedbackData1Parser implements DataParser<FeedbackData1> {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;


    @Override
    public FeedbackData1 parse(Element e) {
        int feedbackID = Integer.parseInt(e.getElementsByTagName("id").item(0).getTextContent());
        int regulationID = Integer.parseInt(e.getElementsByTagName("regulationID").item(0).getTextContent());
        String content = e.getElementsByTagName("content").item(0).getTextContent();
        boolean isPublic = Boolean.parseBoolean(e.getElementsByTagName("isPublic").item(0).getTextContent());

        // Parse the timestamp
        String timestampStr = e.getElementsByTagName("timestamp").item(0).getTextContent();
        // 1) Parse the timestamp string into a LocalDateTime using the specified formatter
        LocalDateTime ldt = LocalDateTime.parse(timestampStr, DATE_FORMATTER);

        // 2) Convert the LocalDateTime to an Instant in the system default time zone, then to a java.util.Date
        Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);

        // 3) Construct a Firestore Timestamp from the java.util.Date
        com.google.firebase.Timestamp timestamp = new com.google.firebase.Timestamp(date);

        int userID = Integer.parseInt(e.getElementsByTagName("userID").item(0).getTextContent());



        return new FeedbackData1(feedbackID, regulationID, content, isPublic, timestamp, userID);
    }
}