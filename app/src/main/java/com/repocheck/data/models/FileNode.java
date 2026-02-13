package com.repocheck.data.models;

import com.google.gson.annotations.SerializedName;

/**
 * Model representing a file or directory in the repository tree
 */
public class FileNode {
    @SerializedName("path")
    private String path;

    @SerializedName("mode")
    private String mode;

    @SerializedName("type")
    private String type; // "blob" for file, "tree" for directory

    @SerializedName("sha")
    private String sha;

    @SerializedName("size")
    private Integer size; // null for directories

    @SerializedName("url")
    private String url;

    // Runtime fields (not from API)
    private String content; // File content if fetched

    public FileNode() {}

    public FileNode(String path, String type, Integer size) {
        this.path = path;
        this.type = type;
        this.size = size;
    }

    // Getters and setters
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSha() { return sha; }
    public void setSha(String sha) { this.sha = sha; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isFile() {
        return "blob".equals(type);
    }

    public boolean isDirectory() {
        return "tree".equals(type);
    }

    public String getFileName() {
        if (path == null) return "";
        int lastSlash = path.lastIndexOf('/');
        return lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
    }

    public String getExtension() {
        String fileName = getFileName();
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }
}
