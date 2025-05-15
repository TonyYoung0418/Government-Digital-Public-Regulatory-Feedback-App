package com.example.myapp.util;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;
import java.util.Timer;
import java.util.TimerTask;

/**
 * A simulator that toggles a single FeedbackData1 between add and delete states every 3 seconds.
 * Useful for demo/testing reactive UI behavior.
 *
 * Author: Yijia Wang (u7952272)
 */
public class FeedbackSimulator {
    private final FeedbackService service;
    private final FeedbackData1 feedback;
    private final Timer timer = new Timer();
    private boolean isPresent = false;

    /**
     * Constructs a new simulator with the given service and feedback.
     */
    public FeedbackSimulator(FeedbackService service, FeedbackData1 feedback) {
        this.service = service;
        this.feedback = feedback;
    }

    /**
     * Starts the toggle loop.
     * - Adds feedback if absent, deletes if present.
     * - Runs every 3 seconds.
     */
    public void start() {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!isPresent) {
                    service.addFeedback(feedback);
                    isPresent = true;
                } else {
                    service.deleteFeedback(feedback);
                    isPresent = false;
                }
            }
        }, 0, 3000);
    }

    /** Stops the simulator and cancels further toggles. */
    public void stop() {
        timer.cancel();
    }
}