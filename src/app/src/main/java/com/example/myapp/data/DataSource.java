// DataSource.java
package com.example.myapp.data;

import java.util.List;
import com.example.myapp.model.DataItem;

public interface DataSource<T extends DataItem> {
    List<T> loadData();
    T getNextData();
}
