package com.cloudeagle.githubaccess.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GitHubCollaboratorPermission {

    private String permission;

    @JsonProperty("role_name")
    private String roleName;

    private GitHubCollaborator user;

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public GitHubCollaborator getUser() {
        return user;
    }

    public void setUser(GitHubCollaborator user) {
        this.user = user;
    }
}