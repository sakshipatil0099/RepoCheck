package com.repocheck.domain.analyzer;

import com.repocheck.data.models.AnalysisResult;
import com.repocheck.data.models.FileNode;
import com.repocheck.data.models.GitHubRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Rule-based static analysis engine
 * Performs local checks without AI
 */
public class RuleBasedAnalyzer {
    private static final String TAG = "RuleBasedAnalyzer";
    
    // Patterns for detecting issues
    private static final Pattern API_KEY_PATTERN = Pattern.compile("(api[_-]?key|apikey|access[_-]?token)\\s*[=:]\\s*['\"][^'\"]+['\"]", Pattern.CASE_INSENSITIVE);
    private static final Pattern TODO_PATTERN = Pattern.compile("(TODO|FIXME|XXX|HACK):", Pattern.CASE_INSENSITIVE);
    private static final Pattern LONG_FUNCTION_PATTERN = Pattern.compile("(public|private|protected)\\s+\\w+\\s+\\w+\\s*\\([^)]*\\)\\s*\\{");

    public AnalysisResult analyze(GitHubRepository repo, List<FileNode> allFiles, List<FileNode> essentialFiles) {
        AnalysisResult result = new AnalysisResult();
        result.setRepository(repo);

        // Analyze Documentation
        analyzeDocumentation(result, allFiles, essentialFiles);

        // Analyze Structure
        analyzeStructure(result, allFiles);

        // Analyze Code Quality
        analyzeCodeQuality(result, essentialFiles);

        // Analyze Best Practices
        analyzeBestPractices(result, allFiles, essentialFiles);

        return result;
    }

    private void analyzeDocumentation(AnalysisResult result, List<FileNode> allFiles, List<FileNode> essentialFiles) {
        AnalysisResult.CategoryScore score = result.getDocumentationScore();
        
        // Check for README
        FileNode readme = findFile(essentialFiles, "readme.md");
        if (readme == null) {
            score.deductPoints(10);
            score.addIssue("Missing README.md file");
            result.addFinding(new AnalysisResult.Finding(
                "Documentation",
                AnalysisResult.Finding.Severity.CRITICAL,
                "Missing README",
                "No README.md found. Add a comprehensive README explaining the project."
            ));
        } else {
            String content = readme.getContent();
            if (content != null) {
                int length = content.length();
                if (length < 200) {
                    score.deductPoints(5);
                    score.addIssue("README is too short (< 200 characters)");
                    result.addFinding(new AnalysisResult.Finding(
                        "Documentation",
                        AnalysisResult.Finding.Severity.WARNING,
                        "Short README",
                        "README.md is very brief. Consider adding usage instructions, features, and setup guide."
                    ));
                }
            }
        }

        // Check for LICENSE
        if (findFile(essentialFiles, "license") == null) {
            score.deductPoints(5);
            score.addIssue("Missing LICENSE file");
            result.addFinding(new AnalysisResult.Finding(
                "Documentation",
                AnalysisResult.Finding.Severity.WARNING,
                "Missing LICENSE",
                "No LICENSE file found. Consider adding an appropriate open-source license."
            ));
        }

        // Check for docs folder
        boolean hasDocs = false;
        for (FileNode file : allFiles) {
            if (file.getPath().toLowerCase().startsWith("docs/")) {
                hasDocs = true;
                break;
            }
        }
        if (!hasDocs) {
            score.deductPoints(5);
            score.addIssue("No docs/ folder found");
        }
    }

    private void analyzeStructure(AnalysisResult result, List<FileNode> allFiles) {
        AnalysisResult.CategoryScore score = result.getStructureScore();
        
        Map<String, Integer> folderDepths = new HashMap<>();
        boolean hasTestFolder = false;
        
        for (FileNode file : allFiles) {
            String path = file.getPath();
            
            // Check for test folders
            if (path.toLowerCase().contains("test")) {
                hasTestFolder = true;
            }
            
            // Check folder depth
            int depth = path.split("/").length;
            if (file.isFile() && depth > 5) {
                String folder = path.substring(0, path.lastIndexOf('/'));
                folderDepths.put(folder, depth);
            }
        }

        // Penalize deep nesting
        if (!folderDepths.isEmpty()) {
            int maxDepth = 0;
            for (int depth : folderDepths.values()) {
                maxDepth = Math.max(maxDepth, depth);
            }
            if (maxDepth > 6) {
                score.deductPoints(5);
                score.addIssue("Deep folder nesting (depth > 6 levels)");
                result.addFinding(new AnalysisResult.Finding(
                    "Structure",
                    AnalysisResult.Finding.Severity.WARNING,
                    "Deep Folder Nesting",
                    "Some files are nested " + maxDepth + " levels deep. Consider flattening the structure."
                ));
            }
        }

        // Check for test folder
        if (!hasTestFolder) {
            score.deductPoints(10);
            score.addIssue("No test folder detected");
            result.addFinding(new AnalysisResult.Finding(
                "Structure",
                AnalysisResult.Finding.Severity.WARNING,
                "Missing Tests",
                "No test folder found. Consider adding unit tests."
            ));
        }

        // Check for basic structure
        boolean hasSrc = false;
        for (FileNode file : allFiles) {
            if (file.getPath().toLowerCase().startsWith("src/")) {
                hasSrc = true;
                break;
            }
        }
        if (!hasSrc && allFiles.size() > 10) {
            score.deductPoints(5);
            score.addIssue("No src/ folder - files may be scattered");
        }
    }

    private void analyzeCodeQuality(AnalysisResult result, List<FileNode> essentialFiles) {
        AnalysisResult.CategoryScore score = result.getCodeQualityScore();
        
        int largeFileCount = 0;
        int todoCount = 0;
        int hardcodedSecretCount = 0;
        
        for (FileNode file : essentialFiles) {
            if (!file.isFile() || file.getContent() == null) continue;
            
            String content = file.getContent();
            int lines = content.split("\n").length;
            
            // Check for large files
            if (lines > 1000) {
                largeFileCount++;
            }
            
            // Check for TODOs/FIXMEs
            if (TODO_PATTERN.matcher(content).find()) {
                todoCount++;
            }
            
            // Check for hardcoded secrets
            if (API_KEY_PATTERN.matcher(content).find()) {
                hardcodedSecretCount++;
            }
        }
        
        if (largeFileCount > 0) {
            score.deductPoints(Math.min(10, largeFileCount * 3));
            score.addIssue(largeFileCount + " file(s) > 1000 lines");
            result.addFinding(new AnalysisResult.Finding(
                "Code Quality",
                AnalysisResult.Finding.Severity.WARNING,
                "Large Files Detected",
                largeFileCount + " file(s) exceed 1000 lines. Consider splitting into smaller modules."
            ));
        }
        
        if (todoCount > 2) {
            score.deductPoints(5);
            score.addIssue("Multiple TODO/FIXME comments found");
        }
        
        if (hardcodedSecretCount > 0) {
            score.deductPoints(10);
            score.addIssue("Possible hardcoded API keys detected");
            result.addFinding(new AnalysisResult.Finding(
                "Code Quality",
                AnalysisResult.Finding.Severity.CRITICAL,
                "Hardcoded Secrets",
                "Detected patterns resembling hardcoded API keys. Use environment variables instead."
            ));
        }
    }

    private void analyzeBestPractices(AnalysisResult result, List<FileNode> allFiles, List<FileNode> essentialFiles) {
        AnalysisResult.CategoryScore score = result.getBestPracticesScore();
        
        // Check for .gitignore
        if (findFile(essentialFiles, ".gitignore") == null) {
            score.deductPoints(5);
            score.addIssue("Missing .gitignore file");
            result.addFinding(new AnalysisResult.Finding(
                "Best Practices",
                AnalysisResult.Finding.Severity.WARNING,
                "Missing .gitignore",
                "No .gitignore file found. This may lead to accidental commits of build artifacts."
            ));
        }
        
        // Check for dependency management
        FileNode packageJson = findFile(essentialFiles, "package.json");
        FileNode buildGradle = findFile(essentialFiles, "build.gradle");
        FileNode pomXml = findFile(essentialFiles, "pom.xml");
        
        boolean hasDependencyFile = packageJson != null || buildGradle != null || pomXml != null;
        if (!hasDependencyFile && allFiles.size() > 20) {
            score.deductPoints(5);
            score.addIssue("No dependency management file detected");
        }
        
        // Check for lock files if package.json exists
        if (packageJson != null) {
            boolean hasLockFile = findFile(allFiles, "package-lock.json") != null ||
                                 findFile(allFiles, "yarn.lock") != null;
            if (!hasLockFile) {
                score.deductPoints(3);
                score.addIssue("package.json present but no lock file");
            }
        }
    }

    private FileNode findFile(List<FileNode> files, String fileName) {
        for (FileNode file : files) {
            if (file.getFileName().equalsIgnoreCase(fileName)) {
                return file;
            }
        }
        return null;
    }
}
