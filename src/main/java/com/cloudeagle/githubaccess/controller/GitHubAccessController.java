package com.cloudeagle.githubaccess.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cloudeagle.githubaccess.model.report.UserAccessReport;
import com.cloudeagle.githubaccess.service.GitHubAccessReportService;

import reactor.core.publisher.Mono;

@RestController
public class GitHubAccessController {

    private final GitHubAccessReportService gitHubAccessReportService;

    public GitHubAccessController(
            GitHubAccessReportService gitHubAccessReportService) {

        this.gitHubAccessReportService = gitHubAccessReportService;
    }

    @GetMapping("/api/github/access-report")
    public Mono<List<UserAccessReport>> getAccessReport(
            @RequestParam String organization) {

        return gitHubAccessReportService.generateAccessReport(
                organization
        );
    }
}