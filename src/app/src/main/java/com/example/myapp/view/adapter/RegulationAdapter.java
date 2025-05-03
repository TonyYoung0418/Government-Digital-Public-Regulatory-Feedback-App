package com.example.myapp.view.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapp.R;
import com.example.myapp.model.RegulationData;
import com.example.myapp.view.activity.RegulationDetailActivity;

import java.util.List;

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
            textRegulationId = itemView.findViewById(R.id.textRegulationId);
            textRegulationName = itemView.findViewById(R.id.textRegulationName);
            textCategory = itemView.findViewById(R.id.textCategory);
            textContent = itemView.findViewById(R.id.textContent);
        }

        public void bind(final RegulationData regulation, final OnItemClickListener listener) {
            textRegulationId.setText(String.valueOf(regulation.getId()));
            textRegulationName.setText(regulation.getRegulationName());
            textCategory.setText(getCategoryNameById(regulation.getCategoryID())); //show name

            // Set content (truncated if needed)
            String content = regulation.getContent();
            if (content != null && content.length() > 100) {
                content = content.substring(0, 97) + "...";
            }
            textContent.setText(content);

            itemView.setOnClickListener(v -> {
                // Notify via listener (for backward compatibility)
                if (listener != null) {
                    listener.onItemClick(regulation);
                }

                // Direct navigation implementation (not needed if using listener)
                /*
                // Create intent to navigate to detail
                Intent intent = new Intent(v.getContext(), RegulationDetailActivity.class);

                // Pass regulation data to the detail activity
                intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_ID, regulation.getId());
                intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_NAME, regulation.getRegulationName());
                intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CATEGORY,
                        getCategoryNameById(regulation.getCategoryID()));
                intent.putExtra(RegulationDetailActivity.EXTRA_REGULATION_CONTENT, regulation.getContent());
                intent.putExtra(RegulationDetailActivity.EXTRA_CATEGORY_ID, regulation.getCategoryID());

                // Start the activity
                v.getContext().startActivity(intent);
                */
            });
        }

        private String getCategoryNameById(int categoryId) {
            switch (categoryId) {
                case 1:
                    return "Raising Kids";
                case 2:
                    return "Living Arrangement";
                case 3:
                    return "Ageing";
                case 4:
                    return "Work";
                case 5:
                    return "Education";
                case 6:
                    return "Health";
                default:
                    return "Unknown";
            }
        }
    }
}