package com.example.myapp.data.uploader;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.AdminDataParser;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.AdminData;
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
 * Uploads AdminData parsed from an XML file to Firestore.
 */
public class AdminDataUploader {
    private static final String TAG = "AdminDataUploader";
    private static final String COLLECTION = "accounts";

    private final FirebaseFirestore firestore;
    private final Context context;

    public AdminDataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads AdminData from the specified XML file and uploads each record to Firestore.
     * @param xmlFileName Name of the XML file in assets directory (e.g., "admindata.xml").
     */
    public void uploadFromXml(String xmlFileName) {
        // Use existing XmlDataSource and AdminDataParser to parse the XML into a list of AdminData objects
        XmlDataSource<AdminData> xmlSource =
                new XmlDataSource<>(context, xmlFileName, new AdminDataParser());
        List<AdminData> dataList = xmlSource.loadData();

        for (AdminData admin : dataList) {
            String docId = String.valueOf(admin.getId());
            Map<String, Object> map = new HashMap<>();
            // Include the account ID as a field in the document
            map.put("account_id",   admin.getId());
            map.put("name",         admin.getName());
            map.put("email",        admin.getEmail());
            map.put("password",     admin.getPassword());
            // Add additional fields here if AdminData class is extended

            firestore.collection(COLLECTION)
                    .document(docId)                   // Use accountID as the document ID
                    .set(map, SetOptions.merge())      // Merge with existing fields; use set(map) to overwrite
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override public void onSuccess(Void unused) {
                            Log.d(TAG, "Uploaded admin id=" + docId);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Failed to upload admin id=" + docId, e);
                        }
                    });
        }
    }
}
