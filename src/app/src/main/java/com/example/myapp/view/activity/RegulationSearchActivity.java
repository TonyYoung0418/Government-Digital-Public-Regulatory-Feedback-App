package com.example.myapp.view.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapp.R;

public class RegulationSearchActivity extends AppCompatActivity {

    private EditText editTextSearch;
    private Button buttonClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_search);

        // 初始化工具栏
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        // 初始化视图
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);

        // 初始状态设置
        buttonClear.setVisibility(View.GONE);

        // 搜索框文本变化监听
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 根据搜索框是否有文本来显示/隐藏清除按钮
                buttonClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // 清除按钮点击事件
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            // 隐藏清除按钮
            buttonClear.setVisibility(View.GONE);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}