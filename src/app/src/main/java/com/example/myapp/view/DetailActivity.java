package com.example.myapp.view;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.content.Intent;

import com.example.myapp.R;
import com.example.myapp.model.DataRepository;
import com.example.myapp.model.FeedbackData;
import com.example.myapp.model.DataItem;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_ITEM_ID = "extra_item_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Retrieve the passed-in ID
        Intent intent = getIntent();
        int id = intent.getIntExtra(EXTRA_ITEM_ID, -1);

        // Fetch the DataItem from the repository and cast it
        DataItem base = DataRepository.getInstance().getItemById(id);
        if (!(base instanceof FeedbackData)) {
            // If it's not a FeedbackData instance, close this Activity
            finish();
            return;
        }
        FeedbackData item = (FeedbackData) base;

        // Find the TextViews in the layout
        TextView tvId         = findViewById(R.id.tv_id);
        TextView tvAdvisor    = findViewById(R.id.tv_advisor_id);
        TextView tvRegulation = findViewById(R.id.tv_regulation_id);
        TextView tvFeedback   = findViewById(R.id.tv_feedback);

        // Populate the views with the data
        tvId.setText("ID: " + item.getId());
        tvAdvisor.setText("Advisor ID: " + item.getAdvisor_id());
        tvRegulation.setText("Regulation ID: " + item.getRegulation_id());
        tvFeedback.setText(item.getFeedback());
    }
}
