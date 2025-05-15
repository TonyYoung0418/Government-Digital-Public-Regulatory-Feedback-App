package com.example.myapp.data.uploader;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.RegulationDataParser;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.RegulationData;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.example.myapp.util.RegulationParser;
import com.example.myapp.R;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Uploads RegulationData from JSON (in raw resources) to FireStore using the "regulations" collection.
 *
 * Author: Feiran Wu u7896083
 */
public class RegulationDataUploader {
    private static final String TAG = "RegulationDataUploader";
    private static final String COLLECTION = "regulations";
    private final FirebaseFirestore firestore;
    private final Context context;

    public RegulationDataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads RegulationData from raw JSON and uploads each entry to FireStore.
     */
    public void uploadFromJson() {
        // Use existing XmlDataSource and RegulationDataParser to parse the XML into a list of RegulationData objects
        List<RegulationData> dataList = new ArrayList<>();
        dataList = RegulationParser.parseFromRaw(context, R.raw.regulations);

        for (RegulationData regulation : dataList) {
            String docId = String.valueOf(regulation.getId());
            Map<String, Object> map = new HashMap<>();
            // Include the regulation ID as a field in the document
            map.put("regulation_id",   regulation.getId());
            map.put("name",            regulation.getRegulationName());
            map.put("category_id",     regulation.getCategoryID());
            map.put("content",         regulation.getContent());

            firestore.collection(COLLECTION)
                    .document(docId)                   // Use regulationID as the document ID
                    .set(map, SetOptions.merge())      // Merge with existing fields; use set(map) to overwrite
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override public void onSuccess(Void unused) {
                            Log.d(TAG, "Uploaded regulation id=" + docId);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Failed to upload regulation id=" + docId, e);
                        }
                    });
        }
    }
}
