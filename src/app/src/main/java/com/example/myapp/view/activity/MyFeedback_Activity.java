package com.example.myapp.view.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapp.R;
import com.example.myapp.model.DataItem;
import com.example.myapp.model.DataObserver;
import com.example.myapp.model.DataRepository;
import com.example.myapp.model.FeedbackData;
import com.example.myapp.view.adapter.DataItemAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MyFeedback_Activity extends AppCompatActivity implements DataObserver {

    private DataItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge layout
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_feedback);

        // Apply padding for status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
                    return insets;
                }
        );

        // Set up the top App Bar with a back arrow
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize ListView and adapter
        ListView listView = findViewById(R.id.listViewFeedback);
        List<FeedbackData> initial = DataRepository.getInstance().getDataList();
        adapter = new DataItemAdapter(this, initial);
        listView.setAdapter(adapter);

        // Set up FAB for adding new feedback
        FloatingActionButton fab = findViewById(R.id.fabAddFeedback);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // You could launch activity to add new feedback here
                Toast.makeText(MyFeedback_Activity.this,
                        "Add new feedback",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Register as observer for new data and start streaming every 3 seconds
        DataRepository.getInstance().registerObserver(this);
        DataRepository.getInstance().startStreaming(3000);
    }

    /**
     * Called when a new data item is added.
     * @param newItem the newly added DataItem
     */
    @Override
    public void onDataAdded(DataItem newItem) {
        // Only handle FeedbackData instances
        if (newItem instanceof FeedbackData) {
            final FeedbackData fb = (FeedbackData) newItem;
            // Update UI on the main thread
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    adapter.notifyDataSetChanged();
                }
            });
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle App Bar back arrow click
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Unregister observer and stop data streaming
        DataRepository.getInstance().unregisterObserver(this);
        DataRepository.getInstance().stopStreaming();
    }
}