package com.example.myapp;

import android.app.Application;

public class Upload extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        UploadManager.init(this);
    }
}
