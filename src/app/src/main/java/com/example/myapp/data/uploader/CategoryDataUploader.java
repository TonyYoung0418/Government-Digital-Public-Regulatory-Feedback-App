package com.example.myapp.data.uploader;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.CategoryDataParser;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.CategoryData;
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
 * Uploads CategoryData parsed from an XML file to Firestore.
 */
public class CategoryDataUploader {
    private static final String TAG = "CategoryDataUploader";
    private static final String COLLECTION = "categories";

    private final FirebaseFirestore firestore;
    private final Context context;

    public CategoryDataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads CategoryData from the specified XML file and uploads each record to Firestore.
     * @param xmlFileName Name of the XML file in assets directory (e.g., "categorydata.xml").
     */
    public void uploadFromXml(String xmlFileName) {
        // Use existing XmlDataSource and CategoryDataParser to parse the XML into a list of CategoryData objects
        XmlDataSource<CategoryData> xmlSource =
                new XmlDataSource<>(context, xmlFileName, new CategoryDataParser());
        List<CategoryData> dataList = xmlSource.loadData();

        for (CategoryData category : dataList) {
            String docId = String.valueOf(category.getId());
            Map<String, Object> map = new HashMap<>();
            // Include the category ID as a field in the document
            map.put("category_id",   category.getId());
            map.put("category_name", category.getCategoryName());
            map.put("img_name",      category.getImgName());
            map.put("description",   category.getDescription());
            // Add additional fields here if CategoryData class is extended

            firestore.collection(COLLECTION)
                    .document(docId)                   // Use categoryID as the document ID
                    .set(map, SetOptions.merge())      // Merge with existing fields; use set(map) to overwrite
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override public void onSuccess(Void unused) {
                            Log.d(TAG, "Uploaded category id=" + docId);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Failed to upload category id=" + docId, e);
                        }
                    });
        }
    }
}

