package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapp.R;
import com.example.myapp.view.activity.RegulationsActivity;

public class BrowseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.browse_activity);

        // Hook up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable back/up button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void onCategoryClicked(View view) {
        String tag = (String) view.getTag();
        int categoryID = -1;

        switch (tag) {
            case "raising_kid":
                categoryID = 1;
                break;
            case "living_arrangement":
                categoryID = 2;
                break;
            case "ageing":
                categoryID = 3;
                break;
            case "work":
                categoryID = 4;
                break;
            case "education":
                categoryID = 5;
                break;
            case "health":
                categoryID = 6;
                break;
        }

        Intent intent = new Intent(this, RegulationsActivity.class);
        intent.putExtra("categoryID", categoryID);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // go back to the previous activity
        return true;
    }
}