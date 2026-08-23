package com.cloudeagle.githubaccess.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    @Test
    void shouldHandleGitHubApiException() {

        GitHubApiException exception =
                new GitHubApiException(
                        "GitHub API request failed",
                        429
                );

        ResponseEntity<GitHubErrorResponse> response =
                handler.handleGitHubApiException(exception);

        assertEquals(
                429,
                response.getStatusCode().value()
        );

        assertEquals(
                "GitHub API request failed",
                response.getBody().getError()
        );

        assertEquals(
                429,
                response.getBody().getStatus()
        );
    }

    @Test
    void shouldHandleUnexpectedException() {

        Exception exception =
                new RuntimeException("Unexpected failure");

        ResponseEntity<GitHubErrorResponse> response =
                handler.handleGenericException(exception);

        assertEquals(
                500,
                response.getStatusCode().value()
        );

        assertEquals(
                "Unexpected error occurred",
                response.getBody().getError()
        );

        assertEquals(
                500,
                response.getBody().getStatus()
        );
    }
}