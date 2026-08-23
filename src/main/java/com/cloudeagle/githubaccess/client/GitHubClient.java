package com.cloudeagle.githubaccess.client;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.cloudeagle.githubaccess.auth.GitHubTokenService;
import com.cloudeagle.githubaccess.model.GitHubCollaborator;
import com.cloudeagle.githubaccess.model.GitHubCollaboratorPermission;
import com.cloudeagle.githubaccess.model.GitHubRepository;

import org.springframework.web.reactive.function.client.ClientResponse;

import com.cloudeagle.githubaccess.exception.GitHubApiException;
import java.time.Duration;


import reactor.util.retry.Retry;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class GitHubClient {

    private final WebClient webClient;
    private final GitHubTokenService gitHubTokenService;

    public GitHubClient(
            WebClient.Builder webClientBuilder,
            GitHubTokenService gitHubTokenService) {

        this.webClient = webClientBuilder
                .baseUrl("https://api.github.com")
                .defaultHeader(
                        "Accept",
                        "application/vnd.github+json"
                )
                .defaultHeader(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                )
                .build();

        this.gitHubTokenService = gitHubTokenService;
    }

    public Mono<List<GitHubRepository>> getOrganizationRepositories(
            String organization) {

        return getOrganizationRepositoriesPage(
                organization,
                1,
                new ArrayList<>()
        );
    }
    
    private Mono<List<GitHubRepository>> getOrganizationRepositoriesPage(
            String organization,
            int page,
            List<GitHubRepository> allRepositories) {

        return webClient
                .get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path("/orgs/{organization}/repos")
                                .queryParam("page", page)
                                .queryParam("per_page", 100)
                                .build(organization)
                )
                .headers(headers ->
                        headers.setBearerAuth(
                                gitHubTokenService.getAccessToken()
                        )
                )
                .retrieve()
                .onStatus(
                        status -> status.isError(),
                        this::handleGitHubError
                )
                .bodyToFlux(GitHubRepository.class)
                .retryWhen(rateLimitRetry())
                .collectList()
                .flatMap(currentPage -> {

                    allRepositories.addAll(currentPage);

                    if (currentPage.size() < 100) {
                        return Mono.just(allRepositories);
                    }

                    return getOrganizationRepositoriesPage(
                            organization,
                            page + 1,
                            allRepositories
                    );
                });
    }

    public Flux<GitHubCollaborator> getCollaborators(
            String owner,
            String repository) {

        return getCollaboratorsPage(
                owner,
                repository,
                1
        );
    }

    public Mono<GitHubCollaboratorPermission> getCollaboratorPermission(
            String owner,
            String repository,
            String username) {

        return webClient
                .get()
                .uri(
                        "/repos/{owner}/{repository}/collaborators/{username}/permission",
                        owner,
                        repository,
                        username
                )
                .headers(headers ->
                        headers.setBearerAuth(
                                gitHubTokenService.getAccessToken()
                        )
                )
                .retrieve()
                .onStatus(
                        status -> status.isError(),
                        this::handleGitHubError
                )
                .bodyToMono(GitHubCollaboratorPermission.class)
                .retryWhen(rateLimitRetry())
                ;
    }
    
    private Flux<GitHubCollaborator> getCollaboratorsPage(
            String owner,
            String repository,
            int page) {

        return webClient
                .get()
                .uri(uriBuilder ->
                        uriBuilder
                                .path(
                                        "/repos/{owner}/{repository}/collaborators"
                                )
                                .queryParam("page", page)
                                .queryParam("per_page", 100)
                                .build(owner, repository)
                )
                .headers(headers ->
                        headers.setBearerAuth(
                                gitHubTokenService.getAccessToken()
                        )
                )
                .retrieve()
                .onStatus(
                        status -> status.isError(),
                        this::handleGitHubError
                )
                .bodyToFlux(GitHubCollaborator.class)
                .retryWhen(rateLimitRetry())
                .collectList()
                .flatMapMany(currentPage -> {

                    if (currentPage.size() < 100) {

                        return Flux.fromIterable(currentPage);
                    }

                    return Flux.concat(
                            Flux.fromIterable(currentPage),

                            getCollaboratorsPage(
                                    owner,
                                    repository,
                                    page + 1
                            )
                    );
                });
    }
    
    private Mono<? extends Throwable> handleGitHubError(
            ClientResponse response) {

        return response
                .bodyToMono(String.class)
                .defaultIfEmpty("GitHub API request failed")
                .map(message ->
                        new GitHubApiException(
                                message,
                                response.statusCode().value()
                        )
                );
    }
    
    private Retry rateLimitRetry() {

        return Retry
                .backoff(3, Duration.ofSeconds(2))
                .filter(throwable ->
                        throwable instanceof GitHubApiException
                        && ((GitHubApiException) throwable)
                                .getStatusCode() == 429
                )
                .onRetryExhaustedThrow(
                        (retrySpec, retrySignal) ->
                                retrySignal.failure()
                );
    }
    
    
    
}