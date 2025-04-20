package com.example.myapp.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData;

import java.util.List;

public class DataItemAdapter extends BaseAdapter {
    private Context context;
    private List<FeedbackData> dataList;

    public DataItemAdapter(Context context, List<FeedbackData> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    public void setDataList(List<FeedbackData> newList) {
        this.dataList = newList;
    }

    @Override
    public int getCount() {
        return dataList.size();
    }

    @Override
    public Object getItem(int position) {
        return dataList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return dataList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View itemView;
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            itemView = inflater.inflate(R.layout.list_item, parent, false);
        } else {
            itemView = convertView;
        }

        TextView textId = itemView.findViewById(R.id.textId);
        TextView textAdvisor = itemView.findViewById(R.id.textAdvisor);
        TextView textRegulation = itemView.findViewById(R.id.textRegulation);
        TextView textFeedback = itemView.findViewById(R.id.textFeedback);

        FeedbackData item = dataList.get(position);

        textId.setText("ID: " + item.getId());
        textAdvisor.setText("Advisor ID: " + item.getAdvisor_id());
        textRegulation.setText("Regulation ID: " + item.getRegulation_id());
        textFeedback.setText("Feedback: " + item.getFeedback());

        return itemView;
    }
}
