package com.repocheck.utils;

/**
 * Application-wide constants
 */
public class Constants {
    // API & Configuration
    public static final String GITHUB_API_BASE_URL = "https://api.github.com/";

    // SharedPreferences keys
    public static final String PREFS_NAME = "RepoCheckPrefs";
    public static final String PREF_GEMINI_API_KEY = "AIzaSyDqTT3ckZTu7Ol2T2dAExaIGgBhYHprC4c";

    // Hardcoded API Key (as requested)
    public static final String GEMINI_API_KEY = "AIzaSyDqTT3ckZTu7Ol2T2dAExaIGgBhYHprC4c";

    // GitHub Personal Access Token (for higher rate limits - 5000 req/hr)
    // Leave empty "" if you don't have one
    public static final String GITHUB_TOKEN = "YOUR_GITHUB_TOKEN_HERE";
    // Analysis limits
    public static final int MAX_FILE_SIZE_KB = 500; // Skip files larger than 500KB
    public static final int MAX_FILES_TO_ANALYZE = 10;
    public static final int MAX_TREE_SIZE = 1000; // Skip repos with > 1000 files

    // Score thresholds
    public static final int SCORE_EXCELLENT = 90;
    public static final int SCORE_GOOD = 75;
    public static final int SCORE_FAIR = 60;
    public static final int SCORE_NEEDS_IMPROVEMENT = 40;

    // Intent extras
    public static final String EXTRA_GITHUB_URL = "github_url";
    public static final String EXTRA_ANALYSIS_RESULT = "analysis_result";
    public static final String EXTRA_OWNER = "owner";
    public static final String EXTRA_REPO = "repo";

    // Error messages
    public static final String ERROR_INVALID_URL = "Invalid GitHub URL";
    public static final String ERROR_REPO_NOT_FOUND = "Repository not found";
    public static final String ERROR_NETWORK = "Network error. Please check your connection";
    public static final String ERROR_RATE_LIMIT = "GitHub API rate limit exceeded. Please try again later";
    public static final String ERROR_REPO_TOO_LARGE = "Repository is too large to analyze";
    public static final String ERROR_PRIVATE_REPO = "Cannot analyze private repositories";
    public static final String ERROR_NO_API_KEY = "Gemini API key not configured";
}
