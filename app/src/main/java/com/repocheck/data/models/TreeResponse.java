package com.repocheck.data.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Response from GitHub API for git/trees endpoint
 */
public class TreeResponse {
    @SerializedName("sha")
    private String sha;

    @SerializedName("url")
    private String url;

    @SerializedName("tree")
    private List<FileNode> tree;

    @SerializedName("truncated")
    private boolean truncated;

    public String getSha() { return sha; }
    public String getUrl() { return url; }
    public List<FileNode> getTree() { return tree; }
    public boolean isTruncated() { return truncated; }
}
