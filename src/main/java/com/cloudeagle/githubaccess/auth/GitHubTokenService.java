package com.cloudeagle.githubaccess.auth;

import java.time.Instant;

import org.springframework.stereotype.Service;

@Service
public class GitHubTokenService {

    private final GitHubAppAuthenticationService authenticationService;

    private String cachedToken;

    private long tokenExpiresAt;

    public GitHubTokenService(
            GitHubAppAuthenticationService authenticationService) {

        this.authenticationService = authenticationService;
    }

    public synchronized String getAccessToken() {

        long currentTime = System.currentTimeMillis();

        if (cachedToken != null
                && currentTime < tokenExpiresAt) {

            return cachedToken;
        }

        GitHubInstallationTokenResponse response =
                authenticationService
                        .generateInstallationAccessToken();

        cachedToken = response.getToken();

        long expiresAt =
                Instant.parse(response.getExpires_at())
                        .toEpochMilli();

        /*
         * Keep a 5-minute safety buffer so that we don't
         * start an API request with a token that is about
         * to expire.
         */
        tokenExpiresAt =
                expiresAt - (5 * 60 * 1000);

        return cachedToken;
    }
}