package com.example.myapp.factory_observer;

import com.example.myapp.model.DataItem;

public interface DataObserver {
    void onDataAdded(DataItem newItem);
}
