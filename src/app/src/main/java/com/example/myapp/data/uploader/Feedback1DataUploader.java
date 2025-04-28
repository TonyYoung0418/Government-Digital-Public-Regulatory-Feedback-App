package com.example.myapp.data.uploader;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.FeedbackData1Parser;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.FeedbackData1;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import androidx.annotation.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Uploads FeedbackData parsed from an XML file to Firestore.
 */
public class Feedback1DataUploader {
    private static final String TAG = "FeedbackData1Uploader";
    private static final String COLLECTION = "feedbackT";

    private final FirebaseFirestore firestore;
    private final Context context;

    public Feedback1DataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads FeedbackData1 from the specified XML file and uploads each record to Firestore.
     * @param xmlFileName Name of the XML file in assets directory (e.g., "feedbackdata1.xml").
     */
    public void uploadFromXml(String xmlFileName) {
        // Use existing XmlDataSource and FeedbackData1Parser to parse the XML into a list of FeedbackData1 objects
        XmlDataSource<FeedbackData1> xmlSource =
                new XmlDataSource<>(context, xmlFileName, new FeedbackData1Parser());
        List<FeedbackData1> dataList = xmlSource.loadData();

        for (FeedbackData1 feedback : dataList) {
            String docId = String.valueOf(feedback.getId());
            Map<String, Object> map = new HashMap<>();
            // Include the feedback ID as a field in the document
            map.put("feedback_id",    feedback.getId());
            map.put("regulation_id",  feedback.getRegulation());
            map.put("content",        feedback.getContent());
            map.put("is_public",      feedback.isPublic());
            // Convert timestamp to ISO string
            map.put("timestamp",      feedback.getTimestamp().toString());
            map.put("user_id",        feedback.getUserID());
            // Comments omitted; add if necessary

            firestore.collection(COLLECTION)
                    .document(docId)                   // Use feedbackID as the document ID
                    .set(map, SetOptions.merge())      // Merge with existing fields; use set(map) to overwrite
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override public void onSuccess(Void unused) {
                            Log.d(TAG, "Uploaded feedback id=" + docId);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Failed to upload feedback id=" + docId, e);
                        }
                    });
        }
    }
}