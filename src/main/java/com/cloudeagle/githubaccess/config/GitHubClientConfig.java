package com.cloudeagle.githubaccess.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class GitHubClientConfig {

    @Bean
    public WebClient.Builder githubWebClientBuilder() {
        return WebClient.builder();
    }
}