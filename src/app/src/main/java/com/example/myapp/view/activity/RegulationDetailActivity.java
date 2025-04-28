package com.example.myapp.view.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.util.CategoryMapper;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Activity for displaying regulation details and feedback submission.
 */
public class RegulationDetailActivity extends AppCompatActivity {

    private static final String TAG = "RegulationDetailActivity";

    // Intent extra keys
    public static final String EXTRA_REGULATION_ID = "extra_regulation_id";
    public static final String EXTRA_REGULATION_NAME = "extra_regulation_name";
    public static final String EXTRA_REGULATION_CATEGORY = "extra_regulation_category";
    public static final String EXTRA_REGULATION_CONTENT = "extra_regulation_content";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";

    // UI components
    private TextView textRegulationId;
    private TextView textCategory;
    private TextView textRegulationName;
    private TextView textContent;
    private TextInputEditText editTextFeedback;
    private Button buttonSubmitFeedback;

    // Data
    private int regulationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_regulation_detail);

        // Initialize toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Bind views
        textRegulationId = findViewById(R.id.textRegulationId);
        textCategory = findViewById(R.id.textCategory);
        textRegulationName = findViewById(R.id.textRegulationName);
        textContent = findViewById(R.id.textContent);
        editTextFeedback = findViewById(R.id.editTextFeedback);
        buttonSubmitFeedback = findViewById(R.id.buttonSubmitFeedback);

        // Get regulation data from intent
        if (getIntent() != null) {
            regulationId = getIntent().getIntExtra(EXTRA_REGULATION_ID, -1);
            String name = getIntent().getStringExtra(EXTRA_REGULATION_NAME);
            String category = getIntent().getStringExtra(EXTRA_REGULATION_CATEGORY);
            String content = getIntent().getStringExtra(EXTRA_REGULATION_CONTENT);

            if (regulationId != -1) {
                displayRegulationDetails(regulationId, name, category, content);
            } else {
                Toast.makeText(this, "Error: Invalid regulation ID", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Error: Regulation details not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up submit button click listener
        buttonSubmitFeedback.setOnClickListener(v -> {
            String feedback = editTextFeedback.getText().toString().trim();
            if (!TextUtils.isEmpty(feedback)) {
                // Here you would normally save the feedback to a database
                // For now, just show a toast message
                Toast.makeText(RegulationDetailActivity.this,
                        "Thank you for your feedback!", Toast.LENGTH_SHORT).show();

                // Clear the feedback input field
                editTextFeedback.setText("");

                // In the future, you can implement feedback storage:
                // Create a FeedbackData object and store it
                // Then update the regulation by calling regulation.addFeedback(feedbackId)
            } else {
                Toast.makeText(RegulationDetailActivity.this,
                        "Please enter your feedback", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Display the regulation details in the UI
     */
    private void displayRegulationDetails(int id, String name, String category, String content) {
        // Display the regulation details in the UI
        textRegulationId.setText(String.valueOf(id));
        textCategory.setText(category);
        textRegulationName.setText(name);
        textContent.setText(content);

        // Update toolbar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(name);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}