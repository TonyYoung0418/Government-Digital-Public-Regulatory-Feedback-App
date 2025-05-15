/**
 * Adapter for displaying and managing a list of feedback entries in a ListView.
 *
 * <p>This adapter handles:
 * <ul>
 *   <li>Binding FeedbackData1 fields (ID, user/regulation info, content) to list item views</li>
 *   <li>Providing edit and delete operations via AlertDialogs</li>
 *   <li>Persisting changes by invoking FeedbackService for update/delete</li>
 *   <li>Refreshing the list automatically on data modifications</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
package com.example.myapp.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;

import java.util.List;


public class FeedbackDataAdapter extends BaseAdapter {
    private static final String TAG = "FeedbackDataAdapter";

    private final Context context;               // Context for inflating layouts and displaying toasts
    private List<FeedbackData1> dataList;        // List of feedback items to display

    /**
     * Constructor: initializes the adapter with context and initial data.
     * @param context the hosting activity context
     * @param dataList initial list of FeedbackData1 objects
     */
    public FeedbackDataAdapter(Context context, List<FeedbackData1> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    /**
     * Adds a new feedback item to the list and refreshes the view.
     * @param item the FeedbackData1 object to add
     */
    public void add(FeedbackData1 item) {
        dataList.add(item);
        notifyDataSetChanged();
    }

    /**
     * Replaces the current data list and triggers a refresh.
     * @param newList updated list of FeedbackData1 objects
     */
    public void updateData(List<FeedbackData1> newList) {
        this.dataList = newList;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        // Return the number of feedback items
        return dataList.size();
    }

    @Override
    public Object getItem(int position) {
        // Return the feedback object at the specified position
        return dataList.get(position);
    }

    @Override
    public long getItemId(int position) {
        // Use feedback ID as the stable row ID
        return dataList.get(position).getId();
    }

    /**
     * Creates or reuses a list item view for the feedback at the given position,
     * binds its data, and sets up edit/delete handlers.
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View itemView;
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            itemView = inflater.inflate(R.layout.list_item, parent, false);
        } else {
            itemView = convertView;
        }

        TextView textId       = itemView.findViewById(R.id.textId);
        TextView textSubInfo  = itemView.findViewById(R.id.textSubInfo);
        TextView textFeedback = itemView.findViewById(R.id.textFeedback);
        ImageButton btnEdit   = itemView.findViewById(R.id.btnEdit);
        ImageButton btnDelete = itemView.findViewById(R.id.btnDelete);

        FeedbackData1 item = dataList.get(position);

        // Display ID, user ID, regulation ID, and feedback content
        textId.setText("ID: " + item.getId());
        textSubInfo.setText("User ID: " + item.getUserID()
                + " | Regulation ID: " + item.getRegulation());
        textFeedback.setText("Feedback: " + item.getContent());

        FeedbackService service = new FeedbackService(context);

        // Set up the edit button to show a dialog for modifying feedback content
        btnEdit.setOnClickListener(v -> {
            final EditText input = new EditText(context);
            input.setText(item.getContent());
            new AlertDialog.Builder(context)
                    .setTitle("Edit Feedback")
                    .setView(input)
                    .setPositiveButton("Confirm", (dlg, which) -> {
                        String newContent = input.getText().toString().trim();
                        if (!newContent.isEmpty()) {
                            item.setContent(newContent);
                            service.updateFeedback(item);
                            notifyDataSetChanged();
                            Toast.makeText(context, "Feedback updated", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Set up the delete button to confirm and remove the feedback item
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setMessage("Are you sure you want to delete this feedback?")
                    .setPositiveButton("Delete", (dlg, which) -> {
                        service.deleteFeedback(item);
                        dataList.remove(position);
                        notifyDataSetChanged();
                        Toast.makeText(context, "Feedback deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        return itemView;
    }
}
