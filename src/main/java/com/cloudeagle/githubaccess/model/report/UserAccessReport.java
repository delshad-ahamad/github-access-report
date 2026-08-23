package com.cloudeagle.githubaccess.model.report;

import java.util.ArrayList;
import java.util.List;

public class UserAccessReport {

    private String username;

    private List<RepositoryAccess> repositories = new ArrayList<>();

    public UserAccessReport() {
    }

    public UserAccessReport(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<RepositoryAccess> getRepositories() {
        return repositories;
    }

    public void setRepositories(List<RepositoryAccess> repositories) {
        this.repositories = repositories;
    }
}