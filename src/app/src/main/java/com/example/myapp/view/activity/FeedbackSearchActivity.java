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
 * <p>This activity handles:
 * <ul>
 *   <li>Toolbar setup with back navigation</li>
 *   <li>Loading and sorting all feedback entries</li>
 *   <li>Delayed auto-search based on user input</li>
 *   <li>Displaying filtered results and handling no-results state</li>
 *   <li>Navigation to feedback detail screen</li>
 * </ul>
 *
 * @author Yijia Wang (u7952272)
 */
public class FeedbackSearchActivity extends AppCompatActivity {

    // Tag for logging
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

    // Data lists and adapter
    private List<FeedbackData1> allFeedbackList;
    private List<FeedbackData1> filteredFeedbackList;
    private FeedbackDataAdapter adapter;
    private FeedbackService feedbackService;

    // Handler and runnable for delayed search execution
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback_search);

        // Initialize the feedback service
        feedbackService = new FeedbackService(this);

        // Set up toolbar with back-navigation enabled
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Feedback Search");
        }

        // Bind UI components by their IDs
        editTextSearch    = findViewById(R.id.editTextSearch);
        buttonClear       = findViewById(R.id.buttonClear);
        listViewFeedback  = findViewById(R.id.listViewFeedback);
        descriptionText   = findViewById(R.id.descriptionText);
        noResultsText     = findViewById(R.id.textNoResults);
        feedbackListCard  = findViewById(R.id.feedbackListCard);

        // Prepare data lists
        allFeedbackList      = new ArrayList<>();
        filteredFeedbackList = new ArrayList<>();

        // Load and sort all feedback entries from the service
        loadAllFeedback();

        // Initialize adapter and hide edit/delete buttons on each row
        adapter = new FeedbackDataAdapter(this, filteredFeedbackList) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                // Hide edit and delete buttons as admin cannot edit/delete
                View btnEdit   = view.findViewById(R.id.btnEdit);
                View btnDelete = view.findViewById(R.id.btnDelete);
                if (btnEdit != null)   btnEdit.setVisibility(View.GONE);
                if (btnDelete != null) btnDelete.setVisibility(View.GONE);
                return view;
            }
        };
        listViewFeedback.setAdapter(adapter);

        // Clear search input and reset list when clear button is clicked
        buttonClear.setOnClickListener(v -> {
            editTextSearch.setText("");
            filteredFeedbackList.clear();
            filteredFeedbackList.addAll(allFeedbackList);
            updateUI();
        });

        // Set up delayed auto-search on text input
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void afterTextChanged(Editable s) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Cancel any pending search tasks
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                // Schedule a new search after the defined delay
                searchRunnable = () -> performSearch();
                searchHandler.postDelayed(searchRunnable, SEARCH_DELAY);
            }
        });

        // Open detail view when a feedback item is clicked
        listViewFeedback.setOnItemClickListener((parent, view, position, id) -> {
            FeedbackData1 selectedFeedback = filteredFeedbackList.get(position);
            openFeedbackDetail(selectedFeedback);
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle toolbar back button press
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Load all feedback entries, sort by ID ascending, and initialize filtered list.
     */
    private void loadAllFeedback() {
        try {
            allFeedbackList = feedbackService.getAllFeedback();
            allFeedbackList.sort(Comparator.comparingInt(FeedbackData1::getId));
            filteredFeedbackList.addAll(allFeedbackList);
            updateUI();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading feedback", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Perform search using the FeedbackSearcher and update the list.
     */
    private void performSearch() {
        String query = editTextSearch.getText().toString().trim();
        List<FeedbackData1> results = FeedbackSearcher.searchFeedback(allFeedbackList, query);
        filteredFeedbackList.clear();
        filteredFeedbackList.addAll(results);
        updateUI();
    }

    /**
     * Refresh the UI: update adapter and show/hide the no-results message.
     */
    private void updateUI() {
        adapter.updateData(filteredFeedbackList);
        if (filteredFeedbackList.isEmpty()) {
            noResultsText.setVisibility(View.VISIBLE);
            feedbackListCard.setVisibility(View.GONE);
        } else {
            noResultsText.setVisibility(View.GONE);
            feedbackListCard.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Launch FeedbackDetailActivity for the selected feedback entry.
     */
    private void openFeedbackDetail(FeedbackData1 feedback) {
        Intent intent = new Intent(this, FeedbackDetailActivity.class);
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_ID, feedback.getId());
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_CONTENT, feedback.getContent());
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_USER_ID, feedback.getUserID());
        intent.putExtra(FeedbackDetailActivity.EXTRA_FEEDBACK_TIMESTAMP,
                feedback.getTimestamp().toDate().getTime());
        intent.putExtra(FeedbackDetailActivity.EXTRA_REGULATION_NAME, feedback.getRegulation());
        startActivity(intent);
    }
}
