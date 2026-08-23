package com.cloudeagle.githubaccess.auth;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.Date;

import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import io.jsonwebtoken.Jwts;

@Service
public class GitHubAppAuthenticationService {

    @Value("${github.app.id}")
    private String appId;

    @Value("${github.app.private-key-path}")
    private String privateKeyPath;

    @Value("${github.app.installation-id}")
    private String installationId;

    public String generateJwt() {

        try {
            PrivateKey privateKey = loadPrivateKey();

            Instant now = Instant.now();

            return Jwts.builder()
                    .issuedAt(Date.from(now.minusSeconds(60)))
                    .expiration(Date.from(now.plusSeconds(540)))
                    .issuer(appId)
                    .signWith(privateKey, Jwts.SIG.RS256)
                    .compact();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to generate GitHub App JWT",
                    e
            );
        }
    }

    private PrivateKey loadPrivateKey() throws Exception {

        try (Reader reader = Files.newBufferedReader(
                Path.of(privateKeyPath))) {

            try (PEMParser pemParser = new PEMParser(reader)) {

                Object pemObject = pemParser.readObject();

                JcaPEMKeyConverter converter =
                        new JcaPEMKeyConverter();

                if (pemObject instanceof PEMKeyPair pemKeyPair) {

                    return converter
                            .getKeyPair(pemKeyPair)
                            .getPrivate();
                }

                if (pemObject instanceof PrivateKeyInfo privateKeyInfo) {

                    return converter
                            .getPrivateKey(privateKeyInfo);
                }

                throw new IllegalStateException(
                        "Unsupported private key format: "
                                + pemObject.getClass().getName()
                );
            }
        }
    }

    public GitHubInstallationTokenResponse
            generateInstallationAccessToken() {

        String jwt = generateJwt();

        WebClient webClient = WebClient.builder()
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

        GitHubInstallationTokenResponse response =
                webClient.post()
                        .uri(
                                "/app/installations/{installationId}/access_tokens",
                                installationId
                        )
                        .header(
                                "Authorization",
                                "Bearer " + jwt
                        )
                        .retrieve()
                        .bodyToMono(
                                GitHubInstallationTokenResponse.class
                        )
                        .block();

        if (response == null
                || response.getToken() == null
                || response.getExpires_at() == null) {

            throw new IllegalStateException(
                    "Failed to generate GitHub installation access token"
            );
        }

        return response;
    }
}