package com.cloudeagle.githubaccess.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cloudeagle.githubaccess.client.GitHubClient;
import com.cloudeagle.githubaccess.model.GitHubCollaborator;
import com.cloudeagle.githubaccess.model.GitHubCollaboratorPermission;
import com.cloudeagle.githubaccess.model.GitHubRepository;
import com.cloudeagle.githubaccess.model.report.UserAccessReport;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GitHubAccessReportServiceTest {

    @Mock
    private GitHubClient gitHubClient;

    @InjectMocks
    private GitHubAccessReportService gitHubAccessReportService;

    @Test
    void shouldGenerateAccessReportForOrganization() {

        GitHubRepository repository = new GitHubRepository();

        repository.setId(1L);
        repository.setName("payment_service");
        repository.setFullName("cloudeagle-test-org/payment_service");
        repository.setHtmlUrl(
                "https://github.com/cloudeagle-test-org/payment_service"
        );
        repository.setPrivate(false);

        GitHubCollaborator collaborator = new GitHubCollaborator();

        collaborator.setId(100L);
        collaborator.setLogin("delshad-ahamad");
        collaborator.setHtmlUrl(
                "https://github.com/delshad-ahamad"
        );
        collaborator.setType("User");

        GitHubCollaboratorPermission permission =
                new GitHubCollaboratorPermission();

        permission.setPermission("admin");
        permission.setRoleName("admin");
        permission.setUser(collaborator);

        when(gitHubClient.getOrganizationRepositories(
                "cloudeagle-test-org"))
                .thenReturn(Mono.just(List.of(repository)));

        when(gitHubClient.getCollaborators(
                "cloudeagle-test-org",
                "payment_service"))
                .thenReturn(Flux.just(collaborator));

        when(gitHubClient.getCollaboratorPermission(
                "cloudeagle-test-org",
                "payment_service",
                "delshad-ahamad"))
                .thenReturn(Mono.just(permission));

        StepVerifier.create(
                gitHubAccessReportService.generateAccessReport(
                        "cloudeagle-test-org"
                )
        )
        .assertNext(report -> {

            assertNotNull(report);

            assertEquals(1, report.size());

            UserAccessReport userReport = report.get(0);

            assertEquals(
                    "delshad-ahamad",
                    userReport.getUsername()
            );

            assertEquals(
                    1,
                    userReport.getRepositories().size()
            );

            assertEquals(
                    "payment_service",
                    userReport
                            .getRepositories()
                            .get(0)
                            .getRepositoryName()
            );

            assertEquals(
                    "admin",
                    userReport
                            .getRepositories()
                            .get(0)
                            .getPermission()
            );
        })
        .verifyComplete();
    }
}