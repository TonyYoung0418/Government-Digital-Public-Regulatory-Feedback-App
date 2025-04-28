package com.example.myapp.data.uploader;

import android.content.Context;
import android.util.Log;

import com.example.myapp.data.UserDataParser;
import com.example.myapp.data.XmlDataSource;
import com.example.myapp.model.UserData;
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
 * Uploads UserData parsed from an XML file to Firestore.
 */
public class UserDataUploader {
    private static final String TAG = "UserDataUploader";
    private static final String COLLECTION = "accounts";

    private final FirebaseFirestore firestore;
    private final Context context;

    public UserDataUploader(Context context) {
        this.context = context;
        // Initialize FirebaseApp if not already initialized
        FirebaseApp.initializeApp(context);
        this.firestore = FirebaseFirestore.getInstance();
    }

    /**
     * Loads UserData from the specified XML file and uploads each record to Firestore.
     * @param xmlFileName Name of the XML file in assets directory (e.g., "userdata.xml").
     */
    public void uploadFromXml(String xmlFileName) {
        // Use existing XmlDataSource and UserDataParser to parse the XML into a list of UserData objects
        XmlDataSource<UserData> xmlSource =
                new XmlDataSource<>(context, xmlFileName, new UserDataParser());
        List<UserData> dataList = xmlSource.loadData();

        for (UserData user : dataList) {
            String docId = String.valueOf(user.getId());
            Map<String, Object> map = new HashMap<>();
            // Include the account ID as a field in the document
            map.put("account_id",         user.getId());
            map.put("name",               user.getName());
            map.put("email",              user.getEmail());
            map.put("password",           user.getPassword());
            map.put("phone_num",          user.getPhoneNum());
            map.put("introduction",       user.getIntroduction());
            map.put("profile_is_private", user.isProfileIsPrivate());
            // Add additional fields here if UserData class is extended

            firestore.collection(COLLECTION)
                    .document(docId)                   // Use accountID as the document ID
                    .set(map, SetOptions.merge())      // Merge with existing fields; use set(map) to overwrite
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override public void onSuccess(Void unused) {
                            Log.d(TAG, "Uploaded user id=" + docId);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "Failed to upload user id=" + docId, e);
                        }
                    });
        }
    }
}