package com.example.myapp.factory_observer;

import com.example.myapp.model.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Factory for creating {@link DataItem} instances based on a specified type.
 * Centralizes object creation logic by switching on {@link Type}.
 * Supports all DataItem subclasses defined in the model.
 */
public final class DataItemFactory {

    /**
     * Enumeration of supported DataItem types.
     */
    public enum Type {
        CATEGORY,
        REGULATION,
        FEEDBACK,
        COMMENT,
        ACCOUNT,
        USER,
        ADMIN
    }

    // Prevent instantiation
    private DataItemFactory() { }

    /**
     * Creates a new DataItem instance based on the provided {@code type} and constructor arguments.
     * Each Type expects its own set of arguments. Order and types must match the constructor:
     *   CATEGORY: (int id, String categoryName, String imgName, String description, List<Integer> regulationIDs)
     *   REGULATION: (int id, String regulationName, int categoryID, String content, List<Integer> feedbackIDList)
     *   FEEDBACK: (int id, int regulationID, String content, boolean isPublic,
     *        LocalDateTime timestamp, int userID, UserData user)
     *   COMMENT: (int id, int feedbackID, String content, LocalDateTime timestamp, int userID)
     *   ACCOUNT: (int id, String name, String email, String password)
     *   USER: (int id, String name, String email, String password,
     *        int phoneNum, String introduction, boolean profileIsPrivate)
     *   ADMIN: (int id, String name, String email, String password)
     *
     * @param <T>  concrete subclass of {@link DataItem}
     * @param type the {@link Type} enum value determining which DataItem to create
     * @param args constructor arguments matching the chosen type
     * @return newly created instance of the specified DataItem subtype
     * @throws IllegalArgumentException if the type is unsupported or args mismatch
     */
    @SuppressWarnings("unchecked")
    public static <T extends DataItem> T create(Type type, Object... args) {
        switch (type) {
            case CATEGORY:
                return (T) new CategoryData(
                        (Integer) args[0],
                        (String) args[1],
                        (String) args[2],
                        (String) args[3],
                        (List<Integer>) args[4]
                );
            case REGULATION:
                return (T) new RegulationData(
                        (Integer) args[0],
                        (String) args[1],
                        (Integer) args[2],
                        (String) args[3],
                        (List<Integer>) args[4]
                );
            case FEEDBACK:
                return (T) new FeedbackData1(
                        (Integer) args[0],
                        (Integer) args[1],
                        (String) args[2],
                        (Boolean) args[3],
                        (LocalDateTime) args[4],
                        (Integer) args[5],
                        (UserData) args[6]
                );
            case COMMENT:
                return (T) new CommentData(
                        (Integer) args[0],
                        (Integer) args[1],
                        (String) args[2],
                        (LocalDateTime) args[3],
                        (Integer) args[4]
                );
            case ACCOUNT:
                return (T) new AccountData(
                        (Integer) args[0],
                        (String) args[1],
                        (String) args[2],
                        (String) args[3]
                );
            case USER:
                return (T) new UserData(
                        (Integer) args[0],
                        (String) args[1],
                        (String) args[2],
                        (String) args[3],
                        (Integer) args[4],
                        (String) args[5],
                        (Boolean) args[6]
                );
            case ADMIN:
                return (T) new AdminData(
                        (Integer) args[0],
                        (String) args[1],
                        (String) args[2],
                        (String) args[3]
                );
            default:
                throw new IllegalArgumentException("Unsupported DataItem type: " + type);
        }
    }
}
