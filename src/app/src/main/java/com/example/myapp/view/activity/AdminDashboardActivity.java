package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;

public class AdminDashboardActivity extends AppCompatActivity implements View.OnClickListener {

    private CardView cardFeedback, cardRegulations, cardUserSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Initialize toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Admin Dashboard");

        // Initialize cards
        cardFeedback = findViewById(R.id.card_feedback);
        cardRegulations = findViewById(R.id.card_regulations);
        cardUserSearch = findViewById(R.id.card_user_search);

        // Set click listeners
        cardFeedback.setOnClickListener(this);
        cardRegulations.setOnClickListener(this);
        cardUserSearch.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        Intent intent = null;
        int id = v.getId();

        if (id == R.id.card_feedback) {
            // Navigate to feedback search page
            intent = new Intent(this, FeedbackSearchActivity.class);
        } else if (id == R.id.card_regulations) {
            // Navigate to regulation search page
            intent = new Intent(this, AdminRegulationSearchActivity.class);
        } else if (id == R.id.card_user_search) {
            // Navigate to user search page
            intent = new Intent(this, UserSearchActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
    }
}