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
 * Uploads AdminData from XML to FireStore using the "accounts" collection.
 *
 * Author: Feiran Wu u7896083
 */
public class AdminDataUploader {
    private static final String TAG = "AdminDataUploader";
    private static final String COLLECTION = "accounts";

    private final FirebaseFirestore firestore;
    private final Context context;

    /**
     * Initializes Firebase and prepares FireStore instance.
     *
     * @param context application context
     */
    public AdminDataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads AdminData from XML file and uploads each entry to FireStore.
     *
     * @param xmlFileName name of the XML file in assets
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
