package com.repocheck.ui.analyzing;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.repocheck.data.api.GeminiService;
import com.repocheck.data.api.GitHubApiService;
import com.repocheck.data.models.AnalysisResult;
import com.repocheck.data.models.FileNode;
import com.repocheck.data.models.GitHubRepository;
import com.repocheck.data.repository.RepoRepository;
import com.repocheck.domain.analyzer.AISuggestionGenerator;
import com.repocheck.domain.analyzer.RuleBasedAnalyzer;
import com.repocheck.domain.scorer.HealthScorer;
import com.repocheck.utils.Constants;

import java.util.List;

/**
 * ViewModel for analysis flow
 */
public class AnalyzeViewModel extends ViewModel {
    private static final String TAG = "AnalyzeViewModel";

    private MutableLiveData<String> statusMessage = new MutableLiveData<>();
    private MutableLiveData<AnalysisResult> analysisResult = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private RepoRepository repository;
    private GeminiService geminiService;

    public AnalyzeViewModel() {
        // Dependencies will be injected via setters or init method
    }

    public void init(GitHubApiService apiService, String geminiApiKey) {
        this.repository = new RepoRepository(apiService);
        this.geminiService = new GeminiService(geminiApiKey);
    }

    public LiveData<String> getStatusMessage() {
        return statusMessage;
    }

    public LiveData<AnalysisResult> getAnalysisResult() {
        return analysisResult;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Start analysis process
     */
    public void analyzeRepository(String owner, String repo) {
        // Run in background thread
        new Thread(() -> {
            try {
                // Step 1: Fetch repository metadata
                updateStatus("Fetching repository metadata...");
                GitHubRepository repoData = repository.getRepository(owner, repo);

                if (repoData.isPrivate()) {
                    postError(Constants.ERROR_PRIVATE_REPO);
                    return;
                }

                // Step 2: Fetch file tree
                updateStatus("Analyzing file structure...");
                String defaultBranch = repoData.getDefaultBranch();
                List<FileNode> allFiles = repository.getFileTree(owner, repo, defaultBranch);

                if (allFiles.size() > Constants.MAX_TREE_SIZE) {
                    postError(Constants.ERROR_REPO_TOO_LARGE);
                    return;
                }

                // Step 3: Fetch essential files
                updateStatus("Fetching key files...");
                List<FileNode> essentialFiles = repository.getEssentialFiles(owner, repo, allFiles);

                // Step 4: Rule-based analysis
                updateStatus("Running quality checks...");
                RuleBasedAnalyzer analyzer = new RuleBasedAnalyzer();
                AnalysisResult result = analyzer.analyze(repoData, allFiles, essentialFiles);

                // Step 5: Calculate score
                HealthScorer.calculateScore(result);

                // Step 6: Generate AI suggestions
                updateStatus("Generating AI insights...");
                String apiKey = geminiService.getApiKey();

                if (apiKey == null || apiKey.isEmpty()) {
                    Log.w(TAG, "No API key found, skipping AI suggestions");
                    result.setAiSuggestions("AI suggestions disabled (No API Key provided)");
                    analysisResult.postValue(result);
                    return;
                }

                try {
                    String structureSummary = AISuggestionGenerator.buildStructureSummary(allFiles);
                    String findingsSummary = AISuggestionGenerator.buildFindingsSummary(result);
                    String codeSamples = AISuggestionGenerator.buildCodeSamplesSummary(essentialFiles);

                    String prompt = GeminiService.buildAnalysisPrompt(
                            repoData.getFullName(),
                            repoData.getLanguage(),
                            structureSummary,
                            findingsSummary,
                            codeSamples);

                    // AI call (async)
                    geminiService.generateSuggestions(prompt, new GeminiService.SuggestionCallback() {
                        @Override
                        public void onSuccess(String suggestions) {
                            result.setAiSuggestions(suggestions);
                            analysisResult.postValue(result);
                        }

                        @Override
                        public void onError(String error) {
                            Log.w(TAG, "AI suggestions failed: " + error);
                            result.setAiSuggestions("AI suggestions unavailable: " + error);
                            analysisResult.postValue(result);
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Error preparing AI prompt", e);
                    result.setAiSuggestions("Error generating AI suggestions");
                    analysisResult.postValue(result);
                }

            } catch (Exception e) {
                Log.e(TAG, "Analysis error", e);

                String error = e.getMessage();
                if (error != null && error.contains("404")) {
                    postError(Constants.ERROR_REPO_NOT_FOUND);
                } else if (error != null && error.contains("403")) {
                    postError(Constants.ERROR_RATE_LIMIT);
                } else {
                    postError(Constants.ERROR_NETWORK + ": " + error);
                }
            }
        }).start();
    }

    private void updateStatus(String message) {
        statusMessage.postValue(message);
    }

    private void postError(String error) {
        errorMessage.postValue(error);
    }
}
