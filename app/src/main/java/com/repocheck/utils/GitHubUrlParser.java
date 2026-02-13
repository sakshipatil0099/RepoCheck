package com.repocheck.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility to parse GitHub URLs and extract owner and repository name
 */
public class GitHubUrlParser {
    private static final Pattern GITHUB_URL_PATTERN = Pattern.compile(
        "github\\.com[/:]([^/]+)/([^/\\.]+)(\\.git)?",
        Pattern.CASE_INSENSITIVE
    );

    public static ParseResult parse(String url) {
        if (url == null || url.trim().isEmpty()) {
            return new ParseResult(null, null, "URL cannot be empty");
        }

        Matcher matcher = GITHUB_URL_PATTERN.matcher(url);
        if (matcher.find()) {
            String owner = matcher.group(1);
            String repo = matcher.group(2);
            return new ParseResult(owner, repo, null);
        }

        return new ParseResult(null, null, "Invalid GitHub URL format. Expected: https://github.com/owner/repo");
    }

    public static class ParseResult {
        private String owner;
        private String repo;
        private String error;

        public ParseResult(String owner, String repo, String error) {
            this.owner = owner;
            this.repo = repo;
            this.error = error;
        }

        public boolean isValid() {
            return error == null;
        }

        public String getOwner() {
            return owner;
        }

        public String getRepo() {
            return repo;
        }

        public String getError() {
            return error;
        }
    }
}
