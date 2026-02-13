package com.repocheck.data.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

/**
 * Model representing a GitHub repository's metadata
 */
public class GitHubRepository implements Serializable {
    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("description")
    private String description;

    @SerializedName("owner")
    private Owner owner;

    @SerializedName("private")
    private boolean isPrivate;

    @SerializedName("html_url")
    private String htmlUrl;

    @SerializedName("default_branch")
    private String defaultBranch;

    @SerializedName("language")
    private String language;

    @SerializedName("stargazers_count")
    private int stargazersCount;

    @SerializedName("forks_count")
    private int forksCount;

    @SerializedName("open_issues_count")
    private int openIssuesCount;

    @SerializedName("size")
    private int size; // Size in KB

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    @SerializedName("has_wiki")
    private boolean hasWiki;

    @SerializedName("has_issues")
    private boolean hasIssues;

    // Getters
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDescription() {
        return description;
    }

    public Owner getOwner() {
        return owner;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public String getDefaultBranch() {
        return defaultBranch;
    }

    public String getLanguage() {
        return language;
    }

    public int getStargazersCount() {
        return stargazersCount;
    }

    public int getForksCount() {
        return forksCount;
    }

    public int getOpenIssuesCount() {
        return openIssuesCount;
    }

    public int getSize() {
        return size;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public boolean hasWiki() {
        return hasWiki;
    }

    public boolean hasIssues() {
        return hasIssues;
    }

    public static class Owner implements Serializable {
        @SerializedName("login")
        private String login;

        @SerializedName("avatar_url")
        private String avatarUrl;

        public String getLogin() {
            return login;
        }

        public String getAvatarUrl() {
            return avatarUrl;
        }
    }
}
