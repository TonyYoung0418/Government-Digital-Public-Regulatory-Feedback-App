package com.example.myapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.search.FeedbackSearcher;
import com.example.myapp.service.FeedbackService;
import com.example.myapp.view.adapter.FeedbackDataAdapter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Activity for searching and displaying feedback entries using the Parser framework.
 * Implements auto-search with typing delay.
 *
 * Searching Rule:
 *
 * search feedback by userid 10017
 * search feedback by regulationid 20016
 * search feedback by content public
 * search feedback by userid 10015 or id 100045
 * search feedback by userid 10443 and content low
 * 100298
 * show all
 *
 */
public class FeedbackSearchActivity extends AppCompatActivity {

    private static final String TAG = "FeedbackSearchActivity";
    // Delay in milliseconds before performing search after typing stops
    private static final long SEARCH_DELAY = 500;

    // UI components
    private EditText editTextSearch;
    private Button buttonClear;
    private ListView listViewFeedback;
    private TextView descriptionText;
    private TextView noResultsText;
    private CardView feedbackListCard;

    // Data
    private List<FeedbackData1> allFeedbackList;
    private List<FeedbackData1> filteredFeedbackList;
    private FeedbackDataAdapter adapter;
    private FeedbackService feedbackService;

    // Handler for delayed search
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback_search);

        // Initialize service
        feedbackService = new FeedbackService(this);

        // Initialize toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Feedback Search");
        }

        // Bind views
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonClear = findViewById(R.id.buttonClear);
        listViewFeedback = findViewById(R.id.listViewFeedback);
        descriptionText = findViewById(R.id.descriptionText);
        noResultsText = findViewById(R.id.textNoResults);
        feedbackListCard = findViewById(R.id.feedbackListCard);

        // Initialize feedback lists
        allFeedbackList = new ArrayList<>();
        filteredFeedbackList = new ArrayList<>();

        // Load all feedback
        loadAllFeedback();

        // Set up adapter with edit and delete buttons hidden
        adapter = new FeedbackDataAdapter(this, filteredFeedbackList) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                // Hide edit and delete buttons as admin cannot edit/delete
                View btnEdit = view.findViewById(R.id.btnEdit);
                View btnDelete = view.findViewById(R.id.btnDelete);
                if (btnEdit != null) btnEdit.setVisibility(View.GONE);
                if (btnDelete != null) btnDelete.setVisibility(View.GONE);
                return view;
            }
        };
        listViewFeedback.setAdapter(adapter);

        // Set up clear button
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            // Show all feedback when search is cleared
            filteredFeedbackList.clear();
            filteredFeedbackList.addAll(allFeedbackList);
            updateUI();
        });

        // Set up search functionality with delay
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not used
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Cancel any pending searches
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }

                // Create a new search with delay
                searchRunnable = () -> performSearch();

                // Execute after delay
                searchHandler.postDelayed(searchRunnable, SEARCH_DELAY);
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not used
            }
        });

        // Set up item click listener
        listViewFeedback.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                FeedbackData1 selectedFeedback = filteredFeedbackList.get(position);
                openFeedbackDetail(selectedFeedback);
            }
        });
    }

    /**
     * Load all feedback from the service
     */
    private void loadAllFeedback() {
        try {
            allFeedbackList = feedbackService.getAllFeedback();

            // Sort by ID in ascending order
            allFeedbackList.sort(Comparator.comparingInt(FeedbackData1::getId));

            // Initialize filtered list with all feedback
            filteredFeedbackList.addAll(allFeedbackList);

            updateUI();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading feedback", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Perform search using the FeedbackSearcher
     */
    private void performSearch() {
        String query = editTextSearch.getText().toString().trim();

        // Use the FeedbackSearcher to search for feedback
        List<FeedbackData1> results = FeedbackSearcher.searchFeedback(allFeedbackList, query);

        // Update the filtered list
        filteredFeedbackList.clear();
        filteredFeedbackList.addAll(results);
        updateUI();
    }

    /**
     * Update UI based on current data state
     */
    private void updateUI() {
        // Update adapter
        adapter.updateData(filteredFeedbackList);

        // Show/hide no results message
        if (filteredFeedbackList.isEmpty()) {
            noResultsText.setVisibility(View.VISIBLE);
            feedbackListCard.setVisibility(View.GONE);
        } else {
            noResultsText.setVisibility(View.GONE);
            feedbackListCard.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Open feedback detail activity for the selected feedback
     */
    private void openFeedbackDetail(FeedbackData1 feedback) {
        Intent intent = new Intent(this, FeedbackDetailActivity.class);
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, feedback.getId());
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, feedback.getContent());
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, feedback.getUserID());
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP, feedback.getTimestamp().toDate().getTime());
        intent.putExtra(FeedbackDetailActivity.EXTRA_REGULATION_NAME, feedback.getRegulation());
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}