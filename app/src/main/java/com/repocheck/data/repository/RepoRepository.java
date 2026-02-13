package com.repocheck.data.repository;

import android.util.Base64;
import android.util.Log;

import com.repocheck.data.api.GitHubApiService;
import com.repocheck.data.models.FileContentResponse;
import com.repocheck.data.models.FileNode;
import com.repocheck.data.models.GitHubRepository;
import com.repocheck.data.models.TreeResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Response;

/**
 * Repository layer for managing GitHub API data operations
 */
public class RepoRepository {
    private static final String TAG = "RepoRepository";
    private GitHubApiService apiService;

    public RepoRepository(GitHubApiService apiService) {
        this.apiService = apiService;
    }

    /**
     * Fetch repository metadata
     */
    public GitHubRepository getRepository(String owner, String repo) throws IOException {
        Call<GitHubRepository> call = apiService.getRepository(owner, repo);
        Response<GitHubRepository> response = call.execute();
        
        if (response.isSuccessful() && response.body() != null) {
            return response.body();
        } else {
            throw new IOException("Failed to fetch repository: " + response.code());
        }
    }

    /**
     * Fetch full file tree recursively
     */
    public List<FileNode> getFileTree(String owner, String repo, String branch) throws IOException {
        Call<TreeResponse> call = apiService.getTree(owner, repo, branch, "1");
        Response<TreeResponse> response = call.execute();
        
        if (response.isSuccessful() && response.body() != null) {
            TreeResponse treeResponse = response.body();
            return treeResponse.getTree();
        } else {
            throw new IOException("Failed to fetch file tree: " + response.code());
        }
    }

    /**
     * Fetch specific file content
     */
    public String getFileContent(String owner, String repo, String path) throws IOException {
        Call<FileContentResponse> call = apiService.getFileContent(owner, repo, path);
        Response<FileContentResponse> response = call.execute();
        
        if (response.isSuccessful() && response.body() != null) {
            FileContentResponse fileContent = response.body();
            String content = fileContent.getContent();
            
            // Decode base64 content
            if (content != null && "base64".equals(fileContent.getEncoding())) {
                byte[] decodedBytes = Base64.decode(content.replace("\n", ""), Base64.DEFAULT);
                return new String(decodedBytes);
            }
            return content;
        } else {
            Log.w(TAG, "Failed to fetch file " + path + ": " + response.code());
            return null;
        }
    }

    /**
     * Fetch essential files for analysis
     * Returns README, config files, and top source files
     */
    public List<FileNode> getEssentialFiles(String owner, String repo, List<FileNode> allFiles) {
        List<FileNode> essentialFiles = new ArrayList<>();
        List<FileNode> sourceFiles = new ArrayList<>();
        
        for (FileNode file : allFiles) {
            if (!file.isFile()) continue;
            
            String path = file.getPath().toLowerCase();
            String fileName = file.getFileName().toLowerCase();
            
            // Priority files
            if (fileName.equals("readme.md") || 
                fileName.equals("package.json") ||
                fileName.equals("build.gradle") ||
                fileName.equals("pom.xml") ||
                fileName.equals(".gitignore") ||
                fileName.equals("license")) {
                
                essentialFiles.add(file);
                
                // Fetch content
                try {
                    String content = getFileContent(owner, repo, file.getPath());
                    file.setContent(content);
                } catch (IOException e) {
                    Log.w(TAG, "Failed to fetch content for " + file.getPath(), e);
                }
            }
            // Collect source files for sampling
            else if (isSourceFile(file)) {
                sourceFiles.add(file);
            }
        }
        
        // Add top 5 source files (by size, likely more important)
        sourceFiles.sort((a, b) -> {
            Integer sizeA = a.getSize() != null ? a.getSize() : 0;
            Integer sizeB = b.getSize() != null ? b.getSize() : 0;
            return sizeB.compareTo(sizeA);
        });
        
        int count = 0;
        for (FileNode sourceFile : sourceFiles) {
            if (count >= 5) break;
            
            try {
                String content = getFileContent(owner, repo, sourceFile.getPath());
                sourceFile.setContent(content);
                essentialFiles.add(sourceFile);
                count++;
            } catch (IOException e) {
                Log.w(TAG, "Failed to fetch source file " + sourceFile.getPath(), e);
            }
        }
        
        return essentialFiles;
    }

    private boolean isSourceFile(FileNode file) {
        String ext = file.getExtension();
        return ext.equals("java") || ext.equals("kt") || ext.equals("js") || 
               ext.equals("ts") || ext.equals("py") || ext.equals("cpp") ||
               ext.equals("c") || ext.equals("go") || ext.equals("rs") ||
               ext.equals("swift") || ext.equals("rb");
    }
}
