package com.cloudeagle.githubaccess.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.cloudeagle.githubaccess.client.GitHubClient;
import com.cloudeagle.githubaccess.model.GitHubCollaborator;
import com.cloudeagle.githubaccess.model.GitHubCollaboratorPermission;
import com.cloudeagle.githubaccess.model.GitHubRepository;
import com.cloudeagle.githubaccess.model.report.RepositoryAccess;
import com.cloudeagle.githubaccess.model.report.UserAccessReport;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class GitHubAccessReportService {

    private final GitHubClient gitHubClient;

    public GitHubAccessReportService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    public Mono<List<UserAccessReport>> generateAccessReport(
            String organization) {

        return gitHubClient
                .getOrganizationRepositories(organization)
                .flatMapMany(Flux::fromIterable)

                .flatMap(
                        repository ->
                                getRepositoryAccess(
                                        organization,
                                        repository
                                ),
                        5
                )

                .collectList()

                .map(this::aggregateByUser);
    }

    private Flux<RepositoryUserAccess> getRepositoryAccess(
            String organization,
            GitHubRepository repository) {

        return gitHubClient
                .getCollaborators(
                        organization,
                        repository.getName()
                )

                .flatMap(
                        collaborator ->
                                gitHubClient
                                        .getCollaboratorPermission(
                                                organization,
                                                repository.getName(),
                                                collaborator.getLogin()
                                        )
                                        .map(permission ->
                                                new RepositoryUserAccess(
                                                        collaborator.getLogin(),
                                                        repository,
                                                        permission
                                                )
                                        ),
                        10
                );
    }

    private List<UserAccessReport> aggregateByUser(
            List<RepositoryUserAccess> accessList) {

        Map<String, UserAccessReport> users =
                new LinkedHashMap<>();

        for (RepositoryUserAccess access : accessList) {

            UserAccessReport userReport =
                    users.computeIfAbsent(
                            access.username(),
                            UserAccessReport::new
                    );

            GitHubRepository repository =
                    access.repository();

            GitHubCollaboratorPermission permission =
                    access.permission();

            RepositoryAccess repositoryAccess =
                    new RepositoryAccess(
                            repository.getName(),
                            repository.getHtmlUrl(),
                            permission.getPermission()
                    );

            userReport
                    .getRepositories()
                    .add(repositoryAccess);
        }

        return new ArrayList<>(users.values());
    }

    private record RepositoryUserAccess(
            String username,
            GitHubRepository repository,
            GitHubCollaboratorPermission permission) {
    }
}