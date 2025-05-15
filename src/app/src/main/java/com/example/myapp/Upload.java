package com.example.myapp;

import android.app.Application;

/**
 * Entry point that initializes UploadManager to control data uploading behavior on app launch.
 *
 * Author: Feiran Wu u7896083
 */
public class Upload extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        UploadManager.init(this);
    }
}
