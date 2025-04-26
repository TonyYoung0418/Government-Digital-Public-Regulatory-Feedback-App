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
            textCategory.setText(String.valueOf(regulation.getCategoryID())); // 临时使用ID显示，后续可从分类库获取分类名称
            textContent.setText(regulation.getContent());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(regulation);
                }
            });
        }
    }
}
