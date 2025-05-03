package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapp.R;
import com.example.myapp.model.UserData;
import com.example.myapp.service.UserService;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

public class EditProfileActivity extends AppCompatActivity {
    private EditText editName, editEmail, editPassword, editPhone, editIntro;
    private Button   btnSave;
    private UserService userService;
    private int userId;
    private boolean currentPrivacy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Toolbar 返回按钮
        Toolbar toolbar = findViewById(R.id.toolbar_edit);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // 视图绑定
        editName     = findViewById(R.id.editName);
        editEmail    = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editPhone    = findViewById(R.id.editPhone);
        editIntro    = findViewById(R.id.editIntro);
        btnSave      = findViewById(R.id.btnSave);

        // Service 初始化
        userService = UserService.getInstance(this);
        userId      = getIntent().getIntExtra("user_id", -1);

        // 载入当前用户数据
        userService.findUserById(userId,
                new OnSuccessListener<UserData>() {
                    @Override
                    public void onSuccess(UserData user) {
                        editName.setText(user.getName());
                        editEmail.setText(user.getEmail());
                        editPassword.setText(user.getPassword());
                        editPhone.setText(String.valueOf(user.getPhoneNum()));
                        editIntro.setText(user.getIntroduction());
                        currentPrivacy = user.isProfileIsPrivate();
                    }
                },
                new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Load failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

        // 保存按钮
        btnSave.setOnClickListener(v -> {
            String name     = editName.getText().toString().trim();
            String email    = editEmail.getText().toString().trim();
            String pwd      = editPassword.getText().toString().trim();
            String phoneStr = editPhone.getText().toString().trim();
            long   phone    = 0L;
            try {
                phone = Long.parseLong(phoneStr);
            } catch (NumberFormatException ignored) {}

            String intro = editIntro.getText().toString().trim();

            // 构造新的 UserData（保留原来的隐私设置）
            UserData updated = new UserData(
                    userId, name, email, pwd,
                    phone, intro, currentPrivacy
            );

            // 异步更新
            userService.updateUser(updated,
                    aVoid -> {
                        Toast.makeText(
                                EditProfileActivity.this,
                                "Profile updated",
                                Toast.LENGTH_SHORT
                        ).show();
                        // 通知 Profile_activity 刷新，并关闭自己
                        finish();
                    },
                    e -> Toast.makeText(
                            EditProfileActivity.this,
                            "Update failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show()
            );
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
