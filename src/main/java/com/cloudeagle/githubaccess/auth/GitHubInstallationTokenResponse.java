package com.cloudeagle.githubaccess.auth;

public class GitHubInstallationTokenResponse {

    private String token;

    private String expires_at;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getExpires_at() {
        return expires_at;
    }

    public void setExpires_at(String expires_at) {
        this.expires_at = expires_at;
    }
}