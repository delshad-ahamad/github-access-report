package com.cloudeagle.githubaccess.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GitHubApiException.class)
    public ResponseEntity<GitHubErrorResponse> handleGitHubApiException(
            GitHubApiException exception) {

        HttpStatus status;

        try {
            status = HttpStatus.valueOf(
                    exception.getStatusCode()
            );
        } catch (IllegalArgumentException e) {
            status = HttpStatus.BAD_GATEWAY;
        }

        GitHubErrorResponse response =
                new GitHubErrorResponse(
                        exception.getMessage(),
                        exception.getStatusCode()
                );

        return ResponseEntity
                .status(status)
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GitHubErrorResponse> handleGenericException(
            Exception exception) {

        GitHubErrorResponse response =
                new GitHubErrorResponse(
                        "Unexpected error occurred",
                        HttpStatus.INTERNAL_SERVER_ERROR.value()
                );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}