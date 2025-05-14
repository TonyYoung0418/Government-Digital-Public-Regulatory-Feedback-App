package com.example.myapp.testUtils;

import android.os.IBinder;
import android.view.WindowManager;

import androidx.test.espresso.Root;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
import org.hamcrest.Matcher;

public class ToastMatcher extends TypeSafeMatcher<Root> {
    @Override public void describeTo(Description description) {
        description.appendText("is toast");
    }
    @Override protected boolean matchesSafely(Root root) {
        WindowManager.LayoutParams params =
                (WindowManager.LayoutParams) root.getWindowLayoutParams().get();
        int type = params.type;

        // 允许多种 Toast 相关类型
        if (type == WindowManager.LayoutParams.TYPE_TOAST ||
                type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY ||
                type == WindowManager.LayoutParams.TYPE_APPLICATION_PANEL) {

            // 同时要确保 WindowToken == AppToken，才能锁定系统 Toast 而不是 Activity 自己的 Dialog
            IBinder windowToken = root.getDecorView().getWindowToken();
            IBinder appToken    = root.getDecorView().getApplicationWindowToken();
            return windowToken == appToken;
        }
        return false;
    }
}

