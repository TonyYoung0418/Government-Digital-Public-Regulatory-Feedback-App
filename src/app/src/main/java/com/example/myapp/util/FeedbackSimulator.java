// File: FeedbackToggleSimulator.java
package com.example.myapp.util;

import android.content.Context;

import com.example.myapp.model.FeedbackData1;
import com.example.myapp.service.FeedbackService;

import java.util.Timer;
import java.util.TimerTask;

/**
 * A simulator that repeatedly toggles a single FeedbackData1:
 *   – on the first tick it adds the feedback,
 *   – on the next tick it deletes it,
 *   – then adds again, and so on.
 */
public class FeedbackSimulator {
    private final FeedbackService service;
    private final FeedbackData1 feedback;
    private final Timer timer = new Timer();
    private boolean isPresent = false;

    /**

     * @param feedback the exact FeedbackData1 instance to toggle
     */
    public FeedbackSimulator(FeedbackService service, FeedbackData1 feedback) {
        this.service = service;
        this.feedback = feedback;
    }

    /**
     * Starts the toggle loop:
     * – Delay = 0: execute immediately
     * – Period = 3000ms fixed-delay: wait 3 seconds after each execution completes
     */
    public void start() {
        timer.schedule(new TimerTask() {
                           @Override
                           public void run() {
                               if (!isPresent) {
                                   // Add the feedback if it's not in the repo
                                   service.addFeedback(feedback);
                                   isPresent = true;
                               } else {
                                   // Otherwise delete the same feedback
                                   service.deleteFeedback(feedback);
                                   isPresent = false;
                               }
                           }
                       },
                /* delay  */ 0,
                /* period */ 3000);
    }

    /** Stops the toggling and cancels any scheduled tasks. */
    public void stop() {
        timer.cancel();
    }
}
