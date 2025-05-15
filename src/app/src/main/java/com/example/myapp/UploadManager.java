package com.example.myapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.myapp.data.uploader.AdminDataUploader;
import com.example.myapp.data.uploader.CategoryDataUploader;
import com.example.myapp.data.uploader.CommentDataUploader;
import com.example.myapp.data.uploader.Feedback1DataUploader;

import com.example.myapp.data.uploader.RegulationDataUploader;
import com.example.myapp.data.uploader.UserDataUploader;

/**
 * Handles the uploading of sample XML and JSON data into Firestore upon first launch.
 * Uses SharedPreferences to track upload status.
 *
 * Author: Feiran Wu u7896083
 */
public class UploadManager {
    private static final String PREFS_NAME   = "app_prefs";
    private static final String KEY_UPLOADED = "feedback_uploaded";

    /**
     * Initializes the upload logic by uploading data only if not already uploaded.
     *
     * @param context application context
     */
    public static void init(Context context) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean already = prefs.getBoolean(KEY_UPLOADED, false);
        if (false) {
            Log.d("UploadManager", "upload to Firestore");

            new AdminDataUploader(context)
                    .uploadFromXml("admin.xml");
            Log.d("UploaderManager", "admin success");
            new UserDataUploader(context)
                    .uploadFromXml("user_new.xml");
            new RegulationDataUploader(context)
                    .uploadFromJson();
            new CommentDataUploader(context)
                    .uploadFromXml("comments.xml");
            new Feedback1DataUploader(context)
                    .uploadFromXml("feedback2.xml");
            new CategoryDataUploader(context)
                    .uploadFromXml("categories.xml");

            prefs.edit()
                    .putBoolean(KEY_UPLOADED, true)
                    .apply();
        } else {
            Log.d("UploadManager", "have uploaded");
        }
    }
}
