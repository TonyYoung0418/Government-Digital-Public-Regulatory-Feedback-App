package com.example.myapp.data.uploader;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.CommentDataParser;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.CommentData;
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
 * Uploads CommentData parsed from an XML file to Firestore.
 */
public class CommentDataUploader {
    private static final String TAG = "CommentDataUploader";
    private static final String COLLECTION = "comments";

    private final FirebaseFirestore firestore;
    private final Context context;

    public CommentDataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads CommentData from the specified XML file and uploads each record to Firestore.
     * @param xmlFileName Name of the XML file in assets directory (e.g., "commentdata.xml").
     */
    public void uploadFromXml(String xmlFileName) {
        // Use existing XmlDataSource and CommentDataParser to parse the XML into a list of CommentData objects
        XmlDataSource<CommentData> xmlSource =
                new XmlDataSource<>(context, xmlFileName, new CommentDataParser());
        List<CommentData> dataList = xmlSource.loadData();

        for (CommentData comment : dataList) {
            String docId = String.valueOf(comment.getId());
            Map<String, Object> map = new HashMap<>();
            // Include the comment ID as a field in the document
            map.put("comment_id",   comment.getId());
            map.put("feedback_id",  comment.getFeedbackID());
            map.put("content",      comment.getContent());
            // Convert timestamp to ISO string
            map.put("timestamp",    comment.getTimestamp().toString());
            map.put("user_id",      comment.getUserID());
            // Add additional fields here if CommentData class is extended

            firestore.collection(COLLECTION)
                    .document(docId)                   // Use commentID as the document ID
                    .set(map, SetOptions.merge())      // Merge with existing fields; use set(map) to overwrite
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override public void onSuccess(Void unused) {
                            Log.d(TAG, "Uploaded comment id=" + docId);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Failed to upload comment id=" + docId, e);
                        }
                    });
        }
    }
}
