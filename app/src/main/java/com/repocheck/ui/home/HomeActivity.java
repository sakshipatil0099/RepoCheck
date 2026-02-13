package com.repocheck.ui.home;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ssmad.R;
import com.repocheck.ui.analyzing.AnalyzingActivity;
import com.repocheck.utils.Constants;
import com.repocheck.utils.GitHubUrlParser;

/**
 * Home screen - GitHub URL input
 */
public class HomeActivity extends AppCompatActivity {

    private EditText urlInput;
    private Button analyzeButton;
    private TextView exampleText;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);

        initViews();
    }

    private void initViews() {
        urlInput = findViewById(R.id.url_input);
        analyzeButton = findViewById(R.id.analyze_button);
        exampleText = findViewById(R.id.example_text);

        analyzeButton.setOnClickListener(v -> startAnalysis());
    }

    private void startAnalysis() {
        String url = urlInput.getText().toString().trim();

        if (TextUtils.isEmpty(url)) {
            Toast.makeText(this, "Please enter a GitHub URL", Toast.LENGTH_SHORT).show();
            return;
        }

        GitHubUrlParser.ParseResult parseResult = GitHubUrlParser.parse(url);
        if (!parseResult.isValid()) {
            Toast.makeText(this, parseResult.getError(), Toast.LENGTH_LONG).show();
            return;
        }

        // Start analyzing activity
        Intent intent = new Intent(this, AnalyzingActivity.class);
        intent.putExtra(Constants.EXTRA_OWNER, parseResult.getOwner());
        intent.putExtra(Constants.EXTRA_REPO, parseResult.getRepo());
        startActivity(intent);
    }
}
