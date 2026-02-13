package com.repocheck.data.api;

import com.repocheck.data.models.FileContentResponse;
import com.repocheck.data.models.GitHubRepository;
import com.repocheck.data.models.TreeResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit interface for GitHub REST API v3
 * Base URL: https://api.github.com
 */
public interface GitHubApiService {
    
    /**
     * Get repository information
     * GET /repos/{owner}/{repo}
     */
    @GET("repos/{owner}/{repo}")
    Call<GitHubRepository> getRepository(
        @Path("owner") String owner,
        @Path("repo") String repo
    );

    /**
     * Get repository file tree (recursive)
     * GET /repos/{owner}/{repo}/git/trees/{tree_sha}
     */
    @GET("repos/{owner}/{repo}/git/trees/{tree_sha}")
    Call<TreeResponse> getTree(
        @Path("owner") String owner,
        @Path("repo") String repo,
        @Path("tree_sha") String treeSha,
        @Query("recursive") String recursive // "1" for recursive
    );

    /**
     * Get file content
     * GET /repos/{owner}/{repo}/contents/{path}
     */
    @GET("repos/{owner}/{repo}/contents/{path}")
    Call<FileContentResponse> getFileContent(
        @Path("owner") String owner,
        @Path("repo") String repo,
        @Path(value = "path", encoded = true) String path
    );
}
