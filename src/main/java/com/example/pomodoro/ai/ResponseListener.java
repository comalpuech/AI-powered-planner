package com.example.pomodoro.ai;

import java.util.concurrent.CountDownLatch;

/**
 * Functional interface for receiving asynchronous responses from the Ollama API.
 * Used to handle the response once it's available and signal completion via a latch.
 */
public interface ResponseListener {

    /**
     * Called when an {@link OllamaResponse} is received from an asynchronous request.
     *
     * @param response The response returned by the Ollama API (may be null).
     * @param latch    A {@link CountDownLatch} used to unblock the calling thread after processing is done.
     */
    void onResponseReceived(OllamaResponse response, CountDownLatch latch);
}
