package com.repocheck.data.models;

import com.google.gson.annotations.SerializedName;

/**
 * Response from GitHub API for file content
 */
public class FileContentResponse {
    @SerializedName("name")
    private String name;

    @SerializedName("path")
    private String path;

    @SerializedName("sha")
    private String sha;

    @SerializedName("size")
    private int size;

    @SerializedName("content")
    private String content; // Base64 encoded

    @SerializedName("encoding")
    private String encoding; // Usually "base64"

    @SerializedName("download_url")
    private String downloadUrl;

    public String getName() { return name; }
    public String getPath() { return path; }
    public String getSha() { return sha; }
    public int getSize() { return size; }
    public String getContent() { return content; }
    public String getEncoding() { return encoding; }
    public String getDownloadUrl() { return downloadUrl; }
}
