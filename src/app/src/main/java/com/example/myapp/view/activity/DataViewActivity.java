package com.example.myapp.view;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import com.example.myapp.R;
import com.example.myapp.model.*;

import java.util.List;

public class DataViewActivity extends AppCompatActivity implements DataObserver {
    private EditText editTextSearch;
    private Button buttonSearch;
    private ListView listViewData;
    private DataItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.data_view_activity);

        editTextSearch = findViewById(R.id.editTextSearch);
        buttonSearch = findViewById(R.id.buttonSearch);
        listViewData = findViewById(R.id.listViewData);

        // Register this activity as a data observer
        DataRepository.getInstance().initData(this);
        DataRepository repository = DataRepository.getInstance();
        repository.registerObserver(this);

        // Initialize the adapter with the current data list
        adapter = new DataItemAdapter(this, repository.getDataList());
        listViewData.setAdapter(adapter);

        // move into DetailActivity
        listViewData.setOnItemClickListener((parent, view, position, id) -> {
            DataItem clicked = adapter.getItem(position);
            if (clicked != null) {
                Intent intent = new Intent(DataViewActivity.this, DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_ITEM_ID, clicked.getId());
                startActivity(intent);
            }
        });

        // Start the data streaming process
        repository.startStreaming(3000);

        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String query = editTextSearch.getText().toString();
                DataRepository repo = DataRepository.getInstance();
                List<FeedbackData> results = repo.search(query);

                // Update the list with search results
                adapter.setDataList(results);
                adapter.notifyDataSetChanged();

                // Show feedback
                if (results.isEmpty()) {
                    Toast.makeText(DataViewActivity.this, "No matching data found", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(DataViewActivity.this, results.size() + " result(s) found", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Unregister observer and stop streaming
        DataRepository repository = DataRepository.getInstance();
        repository.unregisterObserver(this);
        repository.stopStreaming();
    }

    // Observer callback: a new data item was added
    @Override
    public void onDataAdded(DataItem newItem) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                adapter.notifyDataSetChanged();
                // Scroll to the bottom of the list to show the new item
                listViewData.smoothScrollToPosition(adapter.getCount() - 1);
                // Show a toast for the newly added data
                Toast.makeText(DataViewActivity.this, "New data added: " + newItem.getId(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
