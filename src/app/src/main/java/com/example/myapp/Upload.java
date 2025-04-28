package com.example.myapp;

import android.app.Application;

public class Upload extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // 只跑一次的上传逻辑
        UploadManager.init(this);
    }
}
