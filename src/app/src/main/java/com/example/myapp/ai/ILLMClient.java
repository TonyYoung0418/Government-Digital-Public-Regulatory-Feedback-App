package com.example.myapp.ai;

import java.util.List;

/**
 * Interface for interacting with a large language model client.
 * Provides methods for sending prompts and receiving responses asynchronously.
 *
 * Author: Zhihao Li (u7985777)
 */
public interface ILLMClient {

    /**
     * Sends a sequence of system/user messages to the language model.
     *
     * @param messages list of Message objects
     * @param cb callback to handle the asynchronous result
     */
    void ask(List<Message> messages, Callback cb);

    /**
     * Convenience method to send a single user question.
     *
     * @param question the user question string
     * @param cb callback to handle the result
     */
    default void ask(String question, Callback cb) {
        ask(List.of(new Message("user", question)), cb);
    }

    /**
     * Callback interface for handling asynchronous language model responses.
     */
    interface Callback {
        /**
         * Called when a response is successfully received.
         *
         * @param answer the language model's response
         */
        void onSuccess(String answer);

        /**
         * Called when an error occurs during the request or response.
         *
         * @param t the error or exception
         */
        void onFailure(Throwable t);
    }
}
