/**
 * Adapter for admin view of regulations, supporting click, edit, and delete actions.
 *
 * <p>This adapter binds a list of RegulationData items to RecyclerView item views,
 * and delegates user actions (click, edit, delete) to the provided listener callback.
 *
 * @author Chengxu Yang u7954427
 */
package com.example.myapp.view.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.service.RegulationService;

import java.util.List;


public class AdminRegulationAdapter
        extends RecyclerView.Adapter<AdminRegulationAdapter.ViewHolder> {

    /**
     * Listener interface for handling item click, edit, and delete events.
     */
    public interface OnItemClickListener {
        void onItemClick(RegulationData reg);
        void onEditClick(RegulationData reg);
        void onDeleteClick(RegulationData reg);
    }

    private List<RegulationData> dataList;        // list of regulation items
    private final Context context;                // context for inflating views and dialogs
    private final OnItemClickListener listener;   // external callback listener
    private final RegulationService service;      // service for data operations

    /**
     * Constructor: initialize adapter with context, data, and listener.
     * @param context current context
     * @param dataList initial list of regulations
     * @param listener callback for user actions
     */
    public AdminRegulationAdapter(Context context,
                                  List<RegulationData> dataList,
                                  OnItemClickListener listener) {
        this.context  = context;
        this.dataList = dataList;
        this.listener = listener;
        // Initialize service for update/delete operations
        this.service  = new RegulationService(context);
    }

    /**
     * Replace the current data list and refresh the view.
     * @param newList updated list of regulations
     */
    public void updateData(List<RegulationData> newList) {
        this.dataList = newList;
        notifyDataSetChanged();  // notify RecyclerView to rebind all items
    }

    @Override
    public int getItemCount() {
        // Return number of items, or zero if list is null
        return dataList == null ? 0 : dataList.size();
    }

    @Override
    public long getItemId(int pos) {
        // Use regulation ID as stable item ID
        return dataList.get(pos).getId();
    }

    @Override
    public int getItemViewType(int pos) {
        // Only one view type, so return 0
        return 0;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for each item in the RecyclerView
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_regulation, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Bind data to view holder at the given position
        RegulationData reg = dataList.get(position);
        holder.bind(reg, listener);
    }

    /**
     * ViewHolder class holds references to the item views and binds data.
     */
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvCategory, tvName, tvContent;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            // Find child views by ID
            tvId       = itemView.findViewById(R.id.textRegulationId);
            tvCategory = itemView.findViewById(R.id.textCategory);
            tvName     = itemView.findViewById(R.id.textRegulationName);
            tvContent  = itemView.findViewById(R.id.textContent);
            btnEdit    = itemView.findViewById(R.id.btnEdit);
            btnDelete  = itemView.findViewById(R.id.btnDelete);
        }

        /**
         * Bind a RegulationData object to the UI and set up click handlers.
         * @param reg data object to display
         * @param listener callback for user actions
         */
        void bind(RegulationData reg, OnItemClickListener listener) {
            // Populate text fields from the RegulationData object
            tvId.setText(String.valueOf(reg.getId()));
            tvCategory.setText(getCategoryNameById(reg.getCategoryID()));
            tvName.setText(reg.getRegulationName());
            tvContent.setText(reg.getContent());

            // Handle item click to notify listener
            itemView.setOnClickListener(v -> listener.onItemClick(reg));

            // Handle edit button click to invoke edit callback
            btnEdit.setOnClickListener(v -> listener.onEditClick(reg));

            // Handle delete button click to invoke delete callback
            btnDelete.setOnClickListener(v -> listener.onDeleteClick(reg));
        }
    }

    /**
     * Map category ID to human-readable name.
     * @param categoryId integer category identifier
     * @return displayable category name
     */
    private String getCategoryNameById(int categoryId) {
        switch (categoryId) {
            case 1: return "Raising Kids";
            case 2: return "Living Arrangement";
            case 3: return "Ageing";
            case 4: return "Work";
            case 5: return "Education";
            case 6: return "Health";
            default: return "Unknown";
        }
    }
}
