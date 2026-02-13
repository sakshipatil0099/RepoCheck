package com.repocheck.data.api;

import android.util.Log;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Service for interacting with Google Gemini AI
 */
public class GeminiService {
    private static final String TAG = "GeminiService";
    private static final String MODEL_NAME = "gemini-flash-latest";

    private GenerativeModelFutures model;
    private Executor executor;

    private String apiKey;

    public GeminiService(String apiKey) {
        this.apiKey = apiKey;
        // Only initialize model if key is present to avoid immediate crash
        if (apiKey != null && !apiKey.isEmpty()) {
            GenerativeModel gm = new GenerativeModel(MODEL_NAME, apiKey);
            this.model = GenerativeModelFutures.from(gm);
        }
        this.executor = Executors.newSingleThreadExecutor();
    }

    public String getApiKey() {
        return apiKey;
    }

    /**
     * Generate AI suggestions based on repository analysis context
     */
    public void generateSuggestions(String prompt, SuggestionCallback callback) {
        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String suggestions = result.getText();
                callback.onSuccess(suggestions);
            }

            @Override
            public void onFailure(Throwable t) {
                Log.e(TAG, "Error generating AI suggestions", t);
                callback.onError(t.getMessage());
            }
        }, executor);
    }

    /**
     * Build analysis prompt for Gemini based on repository context
     */
    public static String buildAnalysisPrompt(
            String repoName,
            String language,
            String structure,
            String ruleBasedFindings,
            String codeSamples) {
        StringBuilder prompt = new StringBuilder();
        prompt.append(
                "You are a code review expert. Analyze this GitHub repository and provide constructive feedback.\n\n");
        prompt.append("**Repository:** ").append(repoName).append("\n");
        prompt.append("**Primary Language:** ").append(language != null ? language : "Unknown").append("\n\n");

        prompt.append("**Repository Structure:**\n");
        prompt.append(structure).append("\n\n");

        prompt.append("**Rule-Based Analysis Findings:**\n");
        prompt.append(ruleBasedFindings).append("\n\n");

        if (codeSamples != null && !codeSamples.isEmpty()) {
            prompt.append("**Code Samples:**\n");
            prompt.append(codeSamples).append("\n\n");
        }

        prompt.append("**Please provide:**\n");
        prompt.append("1. Suggested structural improvements\n");
        prompt.append("2. Code readability observations\n");
        prompt.append("3. Missing documentation areas\n");
        prompt.append("4. Best practice recommendations\n");
        prompt.append("5. Overall quality assessment\n\n");
        prompt.append("Keep your response concise and actionable (max 500 words).");

        return prompt.toString();
    }

    public interface SuggestionCallback {
        void onSuccess(String suggestions);

        void onError(String error);
    }
}
