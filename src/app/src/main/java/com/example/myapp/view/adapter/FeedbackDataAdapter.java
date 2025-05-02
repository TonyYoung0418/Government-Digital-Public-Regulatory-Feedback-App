package com.example.myapp.view.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.myapp.R;
import com.example.myapp.model.FeedbackData1;

import java.util.List;

public class FeedbackDataAdapter extends BaseAdapter {
    private static final String TAG = "FeedbackDataAdapter";

    private Context context;
    private List<FeedbackData1> dataList;

    public FeedbackDataAdapter(Context context, List<FeedbackData1> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    public void add(FeedbackData1 item) {
        dataList.add(item);
        notifyDataSetChanged();
    }

    public void updateData(List<FeedbackData1> newList) {
        this.dataList = newList;
        notifyDataSetChanged();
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

        Log.d(TAG, "Creating view for item at position " + position);

        TextView textId = itemView.findViewById(R.id.textId);
        TextView textSubInfo = itemView.findViewById(R.id.textSubInfo);
        TextView textFeedback = itemView.findViewById(R.id.textFeedback);

        FeedbackData1 item = dataList.get(position);

        textId.setText("ID: " + item.getId());
        textSubInfo.setText("User ID: " + item.getUserID()
                + " | Regulation ID: " + item.getRegulation());
        textFeedback.setText("Feedback: " + item.getContent());

        return itemView;
    }
}