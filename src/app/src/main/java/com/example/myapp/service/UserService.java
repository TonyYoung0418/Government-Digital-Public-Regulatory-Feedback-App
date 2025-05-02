//package com.example.myapp.service;
//
//import com.example.myapp.model.*;
//import com.example.myapp.repository.DaoRepository;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
///**
// * Service layer for standard user operations.
// * CRUD is handled by DaoRepository<T>.
// */
//public class UserService {
//    private final DaoRepository<AccountData>    accountRepo;
//    private final DaoRepository<RegulationData> regulationRepo;
//    private final DaoRepository<FeedbackData1>  feedbackRepo;
//    private final DaoRepository<CommentData>    commentRepo;
//
//    public UserService() {
//        accountRepo    = new DaoRepository<>("accounts",    AccountData.class);
//        regulationRepo = new DaoRepository<>("regulations", RegulationData.class);
//        feedbackRepo   = new DaoRepository<>("feedbacks",   FeedbackData1.class);
//        commentRepo    = new DaoRepository<>("comments",    CommentData.class);
//    }
//
//    /**
//     * Retrieve the current user’s profile by ID.
//     */
//    public UserData getUserProfile(int userId) {
//        AccountData a = accountRepo.getById(userId);
//        return (a instanceof UserData) ? (UserData)a : null;
//    }
//
//    /**
//     * Browse all public regulations.
//     */
//    public List<RegulationData> browseRegulations() {
//        return regulationRepo.getAllInOrder();
//    }
//
//    /**
//     * Fetch a specific regulation by ID.
//     */
//    public RegulationData getRegulationById(int regulationId) {
//        return regulationRepo.getById(regulationId);
//    }
//
//    /**
//     * List all feedback authored by the given user.
//     */
//    public List<FeedbackData1> getFeedbacksByUser(int userId) {
//        return feedbackRepo.getAllInOrder().stream()
//                .filter(f -> f.getUserID() == userId)
//                .collect(Collectors.toList());
//    }
//
//    /**
//     * Post new feedback.
//     */
//    public void writeFeedback(FeedbackData1 feedback) {
//        feedbackRepo.add(feedback);
//    }
//
//    /**
//     * Add a comment to an existing feedback.
//     */
//    public void addComment(CommentData comment) {
//        commentRepo.add(comment);
//    }
//
//    /**
//     * “Like” a feedback entry by ID.
//     * (Assumes you’ve added a likes counter or similar in FeedbackData1.)
//     */
//    public void likeFeedback(int feedbackId) {
//        FeedbackData1 fb = feedbackRepo.getById(feedbackId);
//        if (fb != null) {
//            fb.setLikes(fb.getLikes() + 1);
//            feedbackRepo.update(fb);
//        }
//    }
//}
