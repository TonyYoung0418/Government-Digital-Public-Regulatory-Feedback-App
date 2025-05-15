package com.example.myapp.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;

import java.util.List;

/**
 * Adapter for displaying a list of regulations in a RecyclerView.
 *
 * <p>This adapter handles:
 * <ul>
 *   <li>Binding RegulationData fields (ID, name, category, truncated content) to item views</li>
 *   <li>Handling item click events through an OnItemClickListener callback</li>
 * </ul>
 *
 * @author Chengxu Yang u7954427
 */
public class RegulationAdapter extends RecyclerView.Adapter<RegulationAdapter.RegulationViewHolder> {

    private List<RegulationData> regulationList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(RegulationData regulation);
    }

    public RegulationAdapter(List<RegulationData> regulationList, OnItemClickListener listener) {
        this.regulationList = regulationList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RegulationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_regulation, parent, false);
        return new RegulationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RegulationViewHolder holder, int position) {
        RegulationData regulation = regulationList.get(position);
        holder.bind(regulation, listener);
    }

    @Override
    public int getItemCount() {
        return regulationList != null ? regulationList.size() : 0;
    }

    public void updateData(List<RegulationData> newRegulationList) {
        this.regulationList = newRegulationList;
        notifyDataSetChanged();
    }

    static class RegulationViewHolder extends RecyclerView.ViewHolder {
        private TextView textRegulationId;
        private TextView textRegulationName;
        private TextView textCategory;
        private TextView textContent;

        public RegulationViewHolder(@NonNull View itemView) {
            super(itemView);
            textRegulationId   = itemView.findViewById(R.id.textRegulationId);
            textRegulationName = itemView.findViewById(R.id.textRegulationName);
            textCategory       = itemView.findViewById(R.id.textCategory);
            textContent        = itemView.findViewById(R.id.textContent);
        }

        public void bind(final RegulationData regulation, final OnItemClickListener listener) {
            textRegulationId.setText(String.valueOf(regulation.getId()));
            textRegulationName.setText(regulation.getRegulationName());
            textCategory.setText(getCategoryNameById(regulation.getCategoryID()));

            // Truncate content for preview if necessary
            String content = regulation.getContent();
            if (content != null && content.length() > 100) {
                content = content.substring(0, 97) + "...";
            }
            textContent.setText(content);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(regulation);
                }
            });
        }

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
}
