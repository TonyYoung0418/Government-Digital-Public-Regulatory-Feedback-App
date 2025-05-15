package com.example.myapp.service;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.myapp.LocalData;
import com.example.myapp.model.FeedbackData1;
import com.example.myapp.repository.DaoRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service for managing feedback entries.
 * Provides LiveData, filtering, and listener support.
 *
 * Author: Feiran Wu u7896083
 */
public class FeedbackService {
    private final DaoRepository<FeedbackData1> repo;
    private final MutableLiveData<List<FeedbackData1>> feedbackLiveData = new MutableLiveData<>();
    private final List<FeedbackListener> listeners = new CopyOnWriteArrayList<>();

    public FeedbackService(Context context) {
        LocalData app = (LocalData) context.getApplicationContext();
        this.repo = app.getRepo("feedbacks");
        feedbackLiveData.setValue(repo.getAllInOrder());
    }

    public LiveData<List<FeedbackData1>> getFeedbackLiveData() {
        return feedbackLiveData;
    }

    public List<FeedbackData1> getAllFeedback() {
        return repo.getAllInOrder();
    }

    public FeedbackData1 getFeedbackById(int feedbackId) {
        for (FeedbackData1 f : repo.getAllInOrder()) {
            if (f.getId() == feedbackId) return f;
        }
        return null;
    }

    public List<FeedbackData1> getAllFeedbackByOneUser(int userId) {
        List<FeedbackData1> all = getAllFeedback();
        List<FeedbackData1> userFeedback = new ArrayList<>();
        for (FeedbackData1 f : all) {
            if (f.getUserID() == userId) userFeedback.add(f);
        }
        return userFeedback;
    }

    public void addFeedback(FeedbackData1 feedback) {
        repo.add(feedback);
        feedbackLiveData.postValue(repo.getAllInOrder());
    }

    public void updateFeedback(FeedbackData1 feedback) {
        repo.update(feedback);
        feedbackLiveData.postValue(repo.getAllInOrder());
    }

    public void deleteFeedback(FeedbackData1 feedback) {
        repo.delete(feedback);
        feedbackLiveData.postValue(repo.getAllInOrder());
    }

    /** Listener interface for feedback events */
    public interface FeedbackListener {
        void onFeedbackAdded(FeedbackData1 feedback);
        void onFeedbackDeleted(FeedbackData1 feedback);
    }

    public void registerListener(FeedbackListener l) {
        listeners.add(l);
    }

    public void unregisterListener(FeedbackListener l) {
        listeners.remove(l);
    }
}