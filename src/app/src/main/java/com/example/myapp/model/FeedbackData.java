package com.example.myapp.model;

public class FeedbackData extends DataItem {
    private int advisor_id;
    private int regulation_id;
    private String feedback;

    /**
     * Constructor
     * @param id ID from superclass
     * @param advisor_id advisor ID
     * @param regulation_id regulation ID
     * @param feedback feedback text
     */
    public FeedbackData(int id, int advisor_id, int regulation_id, String feedback) {
        super(id);
        this.advisor_id = advisor_id;
        this.regulation_id = regulation_id;
        this.feedback = feedback;
    }

    // Getter and Setter for advisor_id
    public int getAdvisor_id() {
        return advisor_id;
    }

    public void setAdvisor_id(int advisor_id) {
        this.advisor_id = advisor_id;
    }

    // Getter and Setter for regulation_id
    public int getRegulation_id() {
        return regulation_id;
    }

    public void setRegulation_id(int regulation_id) {
        this.regulation_id = regulation_id;
    }

    // Getter and Setter for feedback
    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    @Override
    public String toString() {
        return "ExtendedDataItem{" +
                "id=" + getId() +
                ", advisor_id=" + advisor_id +
                ", regulation_id=" + regulation_id +
                ", feedback='" + feedback + '\'' +
                '}';
    }
}
