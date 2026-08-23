package com.cloudeagle.githubaccess.model.report;

public class RepositoryAccess {

    private String repositoryName;

    private String repositoryUrl;

    private String permission;

    public RepositoryAccess() {
    }

    public RepositoryAccess(
            String repositoryName,
            String repositoryUrl,
            String permission) {

        this.repositoryName = repositoryName;
        this.repositoryUrl = repositoryUrl;
        this.permission = permission;
    }

    public String getRepositoryName() {
        return repositoryName;
    }

    public void setRepositoryName(String repositoryName) {
        this.repositoryName = repositoryName;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }
}