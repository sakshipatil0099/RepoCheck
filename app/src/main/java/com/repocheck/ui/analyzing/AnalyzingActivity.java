package com.repocheck.ui.analyzing;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ssmad.R;
import com.repocheck.data.models.AnalysisResult;
import com.repocheck.ui.results.ResultsActivity;
import com.repocheck.utils.Constants;
import com.repocheck.utils.NetworkModule;

import java.io.Serializable;

/**
 * Analyzing/Loading screen
 */
public class AnalyzingActivity extends AppCompatActivity {

    private TextView statusText;
    private ProgressBar progressBar;
    private AnalyzeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analyzing);

        initViews();
        setupViewModel();
        startAnalysis();
    }

    private void initViews() {
        statusText = findViewById(R.id.status_text);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(AnalyzeViewModel.class);

        // Get Gemini API key
        String apiKey = Constants.GEMINI_API_KEY;

        viewModel.init(NetworkModule.getGitHubApiService(), apiKey);

        // Observe status updates
        viewModel.getStatusMessage().observe(this, status -> {
            statusText.setText(status);
        });

        // Observe analysis result
        viewModel.getAnalysisResult().observe(this, result -> {
            showResults(result);
        });

        // Observe errors
        viewModel.getErrorMessage().observe(this, error -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Analysis Failed")
                    .setMessage(error)
                    .setPositiveButton("OK", (dialog, which) -> finish())
                    .setCancelable(false)
                    .show();
        });
    }

    private void startAnalysis() {
        String owner = getIntent().getStringExtra(Constants.EXTRA_OWNER);
        String repo = getIntent().getStringExtra(Constants.EXTRA_REPO);

        if (owner == null || repo == null) {
            Toast.makeText(this, "Invalid repository", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel.analyzeRepository(owner, repo);
    }

    private void showResults(AnalysisResult result) {
        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra(Constants.EXTRA_ANALYSIS_RESULT, (Serializable) result);
        startActivity(intent);
        finish();
    }
}
