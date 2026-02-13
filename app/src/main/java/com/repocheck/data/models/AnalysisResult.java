package com.repocheck.data.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive analysis result containing rule-based findings,
 * AI suggestions, and health scores
 */
public class AnalysisResult implements Serializable {
    private GitHubRepository repository;
    private int overallScore; // 0-100

    // Category scores
    private CategoryScore documentationScore;
    private CategoryScore structureScore;
    private CategoryScore codeQualityScore;
    private CategoryScore bestPracticesScore;

    // Findings
    private List<Finding> findings;

    // AI Suggestions
    private String aiSuggestions;

    public AnalysisResult() {
        this.findings = new ArrayList<>();
        this.documentationScore = new CategoryScore("Documentation", 25);
        this.structureScore = new CategoryScore("Structure", 25);
        this.codeQualityScore = new CategoryScore("Code Quality", 30);
        this.bestPracticesScore = new CategoryScore("Best Practices", 20);
    }

    // Getters and setters
    public GitHubRepository getRepository() {
        return repository;
    }

    public void setRepository(GitHubRepository repository) {
        this.repository = repository;
    }

    public int getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(int overallScore) {
        this.overallScore = overallScore;
    }

    public CategoryScore getDocumentationScore() {
        return documentationScore;
    }

    public CategoryScore getStructureScore() {
        return structureScore;
    }

    public CategoryScore getCodeQualityScore() {
        return codeQualityScore;
    }

    public CategoryScore getBestPracticesScore() {
        return bestPracticesScore;
    }

    public List<Finding> getFindings() {
        return findings;
    }

    public void setFindings(List<Finding> findings) {
        this.findings = findings;
    }

    public void addFinding(Finding finding) {
        this.findings.add(finding);
    }

    public String getAiSuggestions() {
        return aiSuggestions;
    }

    public void setAiSuggestions(String aiSuggestions) {
        this.aiSuggestions = aiSuggestions;
    }

    public String getScoreLabel() {
        if (overallScore >= 90)
            return "Excellent";
        if (overallScore >= 75)
            return "Good";
        if (overallScore >= 60)
            return "Fair";
        if (overallScore >= 40)
            return "Needs Improvement";
        return "Poor";
    }

    /**
     * Represents a score for a specific category
     */
    public static class CategoryScore implements Serializable {
        private String name;
        private int maxPoints;
        private int earnedPoints;
        private List<String> issues;

        public CategoryScore(String name, int maxPoints) {
            this.name = name;
            this.maxPoints = maxPoints;
            this.earnedPoints = maxPoints; // Start with full points
            this.issues = new ArrayList<>();
        }

        public String getName() {
            return name;
        }

        public int getMaxPoints() {
            return maxPoints;
        }

        public int getEarnedPoints() {
            return earnedPoints;
        }

        public void setEarnedPoints(int earnedPoints) {
            this.earnedPoints = earnedPoints;
        }

        public void deductPoints(int points) {
            this.earnedPoints = Math.max(0, this.earnedPoints - points);
        }

        public List<String> getIssues() {
            return issues;
        }

        public void addIssue(String issue) {
            this.issues.add(issue);
        }

        public int getPercentage() {
            return maxPoints > 0 ? (earnedPoints * 100) / maxPoints : 0;
        }
    }

    /**
     * Represents a single finding from analysis
     */
    public static class Finding implements Serializable {
        private String category; // Documentation, Structure, CodeQuality, BestPractices
        private Severity severity;
        private String title;
        private String description;

        public Finding(String category, Severity severity, String title, String description) {
            this.category = category;
            this.severity = severity;
            this.title = title;
            this.description = description;
        }

        public String getCategory() {
            return category;
        }

        public Severity getSeverity() {
            return severity;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public enum Severity {
            INFO, WARNING, CRITICAL
        }
    }
}
