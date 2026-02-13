package com.repocheck.domain.scorer;

import com.repocheck.data.models.AnalysisResult;

/**
 * Calculates overall repository health score
 * Scoring breakdown:
 * - Documentation: 25 points
 * - Structure: 25 points
 * - Code Quality: 30 points
 * - Best Practices: 20 points
 * Total: 100 points
 */
public class HealthScorer {
    
    public static void calculateScore(AnalysisResult result) {
        int totalScore = 0;
        
        totalScore += result.getDocumentationScore().getEarnedPoints();
        totalScore += result.getStructureScore().getEarnedPoints();
        totalScore += result.getCodeQualityScore().getEarnedPoints();
        totalScore += result.getBestPracticesScore().getEarnedPoints();
        
        // Ensure score is within 0-100 range
        totalScore = Math.max(0, Math.min(100, totalScore));
        
        result.setOverallScore(totalScore);
    }
    
    public static String getScoreColor(int score) {
        if (score >= 90) return "#4CAF50"; // Green
        if (score >= 75) return "#8BC34A"; // Light Green
        if (score >= 60) return "#FFC107"; // Amber
        if (score >= 40) return "#FF9800"; // Orange
        return "#F44336"; // Red
    }
    
    public static String getScoreLabel(int score) {
        if (score >= 90) return "Excellent";
        if (score >= 75) return "Good";
        if (score >= 60) return "Fair";
        if (score >= 40) return "Needs Improvement";
        return "Poor";
    }
}
