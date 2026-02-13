package com.repocheck.ui.results;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.ssmad.R;
import com.repocheck.data.models.AnalysisResult;
import com.repocheck.domain.scorer.HealthScorer;
import com.repocheck.utils.Constants;

/**
 * Results display screen
 */
public class ResultsActivity extends AppCompatActivity {

    private TextView scoreText;
    private TextView scoreLabelText;
    private TextView repoNameText;

    private CardView docCard;
    private CardView structureCard;
    private CardView codeQualityCard;
    private CardView bestPracticesCard;
    private CardView aiCard;

    private AnalysisResult result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        result = (AnalysisResult) getIntent().getSerializableExtra(Constants.EXTRA_ANALYSIS_RESULT);
        if (result == null) {
            Toast.makeText(this, "No results to display", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        displayResults();
    }

    private void initViews() {
        scoreText = findViewById(R.id.score_text);
        scoreLabelText = findViewById(R.id.score_label);
        repoNameText = findViewById(R.id.repo_name_text);

        docCard = findViewById(R.id.doc_card);
        structureCard = findViewById(R.id.structure_card);
        codeQualityCard = findViewById(R.id.code_quality_card);
        bestPracticesCard = findViewById(R.id.best_practices_card);
        aiCard = findViewById(R.id.ai_card);
    }

    private void displayResults() {
        // Overall score
        scoreText.setText(String.valueOf(result.getOverallScore()));
        scoreLabelText.setText(result.getScoreLabel());
        scoreText.setTextColor(Color.parseColor(HealthScorer.getScoreColor(result.getOverallScore())));

        // Repo name
        if (result.getRepository() != null) {
            repoNameText.setText(result.getRepository().getFullName());
        }

        // Category cards
        populateCard(docCard, result.getDocumentationScore());
        populateCard(structureCard, result.getStructureScore());
        populateCard(codeQualityCard, result.getCodeQualityScore());
        populateCard(bestPracticesCard, result.getBestPracticesScore());

        // AI suggestions
        TextView aiSuggestionsText = aiCard.findViewById(R.id.ai_suggestions_text);
        String suggestions = result.getAiSuggestions();
        if (suggestions != null && !suggestions.isEmpty()) {
            aiSuggestionsText.setText(suggestions);
        } else {
            aiSuggestionsText.setText("AI suggestions not available");
        }
    }

    private void populateCard(CardView card, AnalysisResult.CategoryScore score) {
        TextView titleText = card.findViewById(R.id.category_title);
        TextView scoreValueText = card.findViewById(R.id.category_score);
        LinearLayout issuesLayout = card.findViewById(R.id.issues_layout);

        titleText.setText(score.getName());
        scoreValueText.setText(score.getEarnedPoints() + "/" + score.getMaxPoints());

        // Set score color
        int percentage = score.getPercentage();
        if (percentage >= 80) {
            scoreValueText.setTextColor(Color.parseColor("#4CAF50"));
        } else if (percentage >= 60) {
            scoreValueText.setTextColor(Color.parseColor("#FFC107"));
        } else {
            scoreValueText.setTextColor(Color.parseColor("#F44336"));
        }

        // Display issues
        issuesLayout.removeAllViews();
        if (score.getIssues().isEmpty()) {
            TextView noIssues = new TextView(this);
            noIssues.setText("✓ No issues found");
            noIssues.setTextColor(Color.parseColor("#4CAF50"));
            issuesLayout.addView(noIssues);
        } else {
            for (String issue : score.getIssues()) {
                TextView issueText = new TextView(this);
                issueText.setText("• " + issue);
                issueText.setPadding(0, 8, 0, 8);
                issuesLayout.addView(issueText);
            }
        }
    }
}
