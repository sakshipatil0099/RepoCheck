package com.repocheck.domain.analyzer;

import com.repocheck.data.models.AnalysisResult;
import com.repocheck.data.models.FileNode;

import java.util.List;

/**
 * Generates context for AI analysis
 */
public class AISuggestionGenerator {
    
    public static String buildStructureSummary(List<FileNode> allFiles) {
        StringBuilder summary = new StringBuilder();
        
        int fileCount = 0;
        int dirCount = 0;
        int maxDepth = 0;
        
        for (FileNode file : allFiles) {
            if (file.isFile()) {
                fileCount++;
            } else {
                dirCount++;
            }
            
            int depth = file.getPath().split("/").length;
            maxDepth = Math.max(maxDepth, depth);
        }
        
        summary.append("Total Files: ").append(fileCount).append("\n");
        summary.append("Total Directories: ").append(dirCount).append("\n");
        summary.append("Max Depth: ").append(maxDepth).append(" levels\n\n");
        
        // List top-level folders
        summary.append("Top-level structure:\n");
        for (FileNode file : allFiles) {
            String path = file.getPath();
            if (!path.contains("/")) {
                summary.append("- ").append(path);
                if (file.isDirectory()) summary.append("/");
                summary.append("\n");
            }
        }
        
        return summary.toString();
    }
    
    public static String buildFindingsSummary(AnalysisResult result) {
        StringBuilder summary = new StringBuilder();
        
        summary.append("Documentation Score: ")
            .append(result.getDocumentationScore().getEarnedPoints())
            .append("/")
            .append(result.getDocumentationScore().getMaxPoints())
            .append("\n");
        
        for (String issue : result.getDocumentationScore().getIssues()) {
            summary.append("  - ").append(issue).append("\n");
        }
        
        summary.append("\nStructure Score: ")
            .append(result.getStructureScore().getEarnedPoints())
            .append("/")
            .append(result.getStructureScore().getMaxPoints())
            .append("\n");
        
        for (String issue : result.getStructureScore().getIssues()) {
            summary.append("  - ").append(issue).append("\n");
        }
        
        summary.append("\nCode Quality Score: ")
            .append(result.getCodeQualityScore().getEarnedPoints())
            .append("/")
            .append(result.getCodeQualityScore().getMaxPoints())
            .append("\n");
        
        for (String issue : result.getCodeQualityScore().getIssues()) {
            summary.append("  - ").append(issue).append("\n");
        }
        
        summary.append("\nBest Practices Score: ")
            .append(result.getBestPracticesScore().getEarnedPoints())
            .append("/")
            .append(result.getBestPracticesScore().getMaxPoints())
            .append("\n");
        
        for (String issue : result.getBestPracticesScore().getIssues()) {
            summary.append("  - ").append(issue).append("\n");
        }
        
        return summary.toString();
    }
    
    public static String buildCodeSamplesSummary(List<FileNode> essentialFiles) {
        StringBuilder summary = new StringBuilder();
        
        int count = 0;
        for (FileNode file : essentialFiles) {
            if (file.getContent() != null && file.isFile()) {
                summary.append("\n--- File: ").append(file.getPath()).append(" ---\n");
                
                String content = file.getContent();
                // Truncate if too long (max 500 chars per file)
                if (content.length() > 500) {
                    content = content.substring(0, 500) + "\n... (truncated)";
                }
                
                summary.append(content).append("\n");
                
                count++;
                if (count >= 3) break; // Max 3 code samples
            }
        }
        
        return summary.toString();
    }
}
