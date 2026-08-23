package com.cloudeagle.githubaccess.client;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;

import com.cloudeagle.githubaccess.auth.GitHubTokenService;
import com.cloudeagle.githubaccess.exception.GitHubApiException;
import com.cloudeagle.githubaccess.model.GitHubRepository;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GitHubClientTest {

    @Mock
    private GitHubTokenService gitHubTokenService;

    @Test
    void shouldGetOrganizationRepositories() {

        ExchangeFunction exchangeFunction =
                mock(ExchangeFunction.class);

        String responseBody = """
                [
                    {
                        "id": 1343641690,
                        "name": "payment_service",
                        "full_name": "cloudeagle-test-org/payment_service",
                        "private": false,
                        "html_url": "https://github.com/cloudeagle-test-org/payment_service"
                    }
                ]
                """;

        ClientResponse response =
                ClientResponse
                        .create(HttpStatus.OK)
                        .header(
                                "Content-Type",
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .body(responseBody)
                        .build();

        when(exchangeFunction.exchange(
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(Mono.just(response));

        when(gitHubTokenService.getAccessToken())
                .thenReturn("test-token");

        GitHubClient gitHubClient =
                createClient(exchangeFunction);

        StepVerifier.create(
                gitHubClient.getOrganizationRepositories(
                        "cloudeagle-test-org"
                )
        )
        .assertNext(repositories -> {

            assertEquals(1, repositories.size());

            GitHubRepository repository =
                    repositories.get(0);

            assertEquals(
                    "payment_service",
                    repository.getName()
            );

            assertEquals(
                    "cloudeagle-test-org/payment_service",
                    repository.getFullName()
            );

            assertEquals(
                    "https://github.com/cloudeagle-test-org/payment_service",
                    repository.getHtmlUrl()
            );

            assertEquals(
                    1343641690L,
                    repository.getId()
            );
        })
        .verifyComplete();
    }

    @Test
    void shouldGetCollaborators() {

        ExchangeFunction exchangeFunction =
                mock(ExchangeFunction.class);

        String responseBody = """
                [
                    {
                        "id": 316919979,
                        "login": "delshad-ahamad",
                        "html_url": "https://github.com/delshad-ahamad",
                        "type": "User",
                        "permission": null,
                        "role_name": "admin"
                    }
                ]
                """;

        ClientResponse response =
                ClientResponse
                        .create(HttpStatus.OK)
                        .header(
                                "Content-Type",
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .body(responseBody)
                        .build();

        when(exchangeFunction.exchange(
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(Mono.just(response));

        when(gitHubTokenService.getAccessToken())
                .thenReturn("test-token");

        GitHubClient gitHubClient =
                createClient(exchangeFunction);

        StepVerifier.create(
                gitHubClient.getCollaborators(
                        "cloudeagle-test-org",
                        "payment_service"
                )
        )
        .assertNext(collaborator -> {

            assertEquals(
                    "delshad-ahamad",
                    collaborator.getLogin()
            );

            assertEquals(
                    "User",
                    collaborator.getType()
            );

            assertEquals(
                    "admin",
                    collaborator.getRoleName()
            );

            assertEquals(
                    "https://github.com/delshad-ahamad",
                    collaborator.getHtmlUrl()
            );
        })
        .verifyComplete();
    }

    @Test
    void shouldConvertGitHubErrorToGitHubApiException() {

        ExchangeFunction exchangeFunction =
                mock(ExchangeFunction.class);

        ClientResponse response =
                ClientResponse
                        .create(HttpStatus.FORBIDDEN)
                        .header(
                                "Content-Type",
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .body("""
                                {
                                    "message": "API rate limit exceeded"
                                }
                                """)
                        .build();

        when(exchangeFunction.exchange(
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(Mono.just(response));

        when(gitHubTokenService.getAccessToken())
                .thenReturn("test-token");

        GitHubClient gitHubClient =
                createClient(exchangeFunction);

        StepVerifier.create(
                gitHubClient.getOrganizationRepositories(
                        "cloudeagle-test-org"
                )
        )
        .expectErrorSatisfies(error -> {

            assertEquals(
                    GitHubApiException.class,
                    error.getClass()
            );

            GitHubApiException exception =
                    (GitHubApiException) error;

            assertEquals(
                    403,
                    exception.getStatusCode()
            );

            assertTrue(
                    exception.getMessage().contains(
                            "\"message\": \"API rate limit exceeded\""
                    )
            );
        })
        .verify();
    }

    @Test
    void shouldRetryWhenGitHubReturns429() {

        ExchangeFunction exchangeFunction =
                mock(ExchangeFunction.class);

        AtomicInteger requestCount =
                new AtomicInteger();

        ClientResponse rateLimitResponse =
                ClientResponse
                        .create(HttpStatus.TOO_MANY_REQUESTS)
                        .header(
                                "Content-Type",
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .body("""
                                {
                                    "message": "rate limit exceeded"
                                }
                                """)
                        .build();

        ClientResponse successResponse =
                ClientResponse
                        .create(HttpStatus.OK)
                        .header(
                                "Content-Type",
                                MediaType.APPLICATION_JSON_VALUE
                        )
                        .body("""
                                [
                                    {
                                        "id": 1,
                                        "name": "payment_service",
                                        "full_name": "cloudeagle-test-org/payment_service",
                                        "private": false,
                                        "html_url": "https://github.com/cloudeagle-test-org/payment_service"
                                    }
                                ]
                                """)
                        .build();

        when(exchangeFunction.exchange(
                org.mockito.ArgumentMatchers.any()
        )).thenAnswer(invocation -> {

            int attempt =
                    requestCount.incrementAndGet();

            if (attempt == 1) {
                return Mono.just(rateLimitResponse);
            }

            return Mono.just(successResponse);
        });

        when(gitHubTokenService.getAccessToken())
                .thenReturn("test-token");

        GitHubClient gitHubClient =
                createClient(exchangeFunction);

        StepVerifier.create(
                gitHubClient.getOrganizationRepositories(
                        "cloudeagle-test-org"
                )
        )
        .assertNext(repositories -> {

            assertEquals(
                    1,
                    repositories.size()
            );

            assertEquals(
                    "payment_service",
                    repositories.get(0).getName()
            );
        })
        .verifyComplete();

        assertEquals(
                2,
                requestCount.get()
        );
    }

    private GitHubClient createClient(
            ExchangeFunction exchangeFunction) {

        WebClient.Builder builder =
                WebClient
                        .builder()
                        .exchangeFunction(exchangeFunction);

        return new GitHubClient(
                builder,
                gitHubTokenService
        );
    }
}