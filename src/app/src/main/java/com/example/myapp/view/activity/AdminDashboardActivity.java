package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;

public class AdminDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    private CardView cardRegulations, cardUserSearch;
    private TextView textUserCount, textRegulationCount, textFeedbackCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // 初始化工具栏
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Admin Dashboard");

        // 初始化卡片
        cardRegulations = findViewById(R.id.card_regulations);
        cardUserSearch = findViewById(R.id.card_user_search);

        // 初始化统计文本
        textUserCount = findViewById(R.id.text_user_count);
        textRegulationCount = findViewById(R.id.text_regulation_count);
        textFeedbackCount = findViewById(R.id.text_feedback_count);

        // 设置点击监听
        cardRegulations.setOnClickListener(this);
        cardUserSearch.setOnClickListener(this);

        // 更新统计信息
        updateStatistics();
    }

    /**
     * 更新统计信息
     * 注意：这里只是设置静态数据用于展示
     * 实际应用中应从数据源获取真实数据
     */
    private void updateStatistics() {
        textUserCount.setText("145");
        textRegulationCount.setText("78");
        textFeedbackCount.setText("24");
    }

    @Override
    public void onClick(View v) {
        Intent intent = null;
        int id = v.getId();

        if (id == R.id.card_regulations) {
            // 跳转到规章搜索页面
            intent = new Intent(this, RegulationSearchActivity.class);
        } else if (id == R.id.card_user_search) {
            // 跳转到用户搜索页面
            intent = new Intent(this, UserSearchActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
    }
}