package com.cloudeagle.githubaccess.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GitHubTokenServiceTest {

    @Mock
    private GitHubAppAuthenticationService authenticationService;

    @InjectMocks
    private GitHubTokenService gitHubTokenService;

    @Test
    void shouldGenerateTokenOnlyOnceAndReuseCachedToken() {

        String token = "test-installation-token";

        GitHubInstallationTokenResponse response =
                new GitHubInstallationTokenResponse();

        response.setToken(token);

        response.setExpires_at(
                "2099-01-01T12:00:00Z"
        );

        when(
                authenticationService
                        .generateInstallationAccessToken()
        )
        .thenReturn(response);

        String firstToken =
                gitHubTokenService.getAccessToken();

        String secondToken =
                gitHubTokenService.getAccessToken();

        assertEquals(
                token,
                firstToken
        );

        assertSame(
                firstToken,
                secondToken
        );

        verify(
                authenticationService,
                times(1)
        )
        .generateInstallationAccessToken();
    }
    @Test
    void shouldGenerateNewTokenWhenCachedTokenExpires() {

        GitHubInstallationTokenResponse firstResponse =
                new GitHubInstallationTokenResponse();

        firstResponse.setToken("old-token");

        firstResponse.setExpires_at(
                "2000-01-01T00:00:00Z"
        );

        GitHubInstallationTokenResponse secondResponse =
                new GitHubInstallationTokenResponse();

        secondResponse.setToken("new-token");

        secondResponse.setExpires_at(
                "2099-01-01T00:00:00Z"
        );

        when(
                authenticationService
                        .generateInstallationAccessToken()
        )
        .thenReturn(firstResponse)
        .thenReturn(secondResponse);

        String firstToken =
                gitHubTokenService.getAccessToken();

        String secondToken =
                gitHubTokenService.getAccessToken();

        assertEquals(
                "old-token",
                firstToken
        );

        assertEquals(
                "new-token",
                secondToken
        );

        verify(
                authenticationService,
                times(2)
        )
        .generateInstallationAccessToken();
    }
}