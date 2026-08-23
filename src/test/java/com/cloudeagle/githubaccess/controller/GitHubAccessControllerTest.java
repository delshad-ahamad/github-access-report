package com.cloudeagle.githubaccess.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cloudeagle.githubaccess.model.report.RepositoryAccess;
import com.cloudeagle.githubaccess.model.report.UserAccessReport;
import com.cloudeagle.githubaccess.service.GitHubAccessReportService;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GitHubAccessControllerTest {

    @Mock
    private GitHubAccessReportService gitHubAccessReportService;

    @InjectMocks
    private GitHubAccessController gitHubAccessController;

    @Test
    void shouldReturnAccessReportForOrganization() {

        UserAccessReport userReport =
                new UserAccessReport("tafseeralam");

        userReport.setRepositories(
                List.of(
                        new RepositoryAccess(
                                "user_auth",
                                "https://github.com/cloudeagle-test-org/user_auth",
                                "admin"
                        )
                )
        );

        List<UserAccessReport> expectedReport =
                List.of(userReport);

        when(
                gitHubAccessReportService.generateAccessReport(
                        "cloudeagle-test-org"
                )
        ).thenReturn(Mono.just(expectedReport));

        Mono<List<UserAccessReport>> result =
                gitHubAccessController.getAccessReport(
                        "cloudeagle-test-org"
                );

        StepVerifier.create(result)
                .assertNext(report -> {

                    assertEquals(
                            1,
                            report.size()
                    );

                    assertEquals(
                            "tafseeralam",
                            report.get(0).getUsername()
                    );

                    assertEquals(
                            1,
                            report.get(0)
                                    .getRepositories()
                                    .size()
                    );

                    assertEquals(
                            "user_auth",
                            report.get(0)
                                    .getRepositories()
                                    .get(0)
                                    .getRepositoryName()
                    );

                    assertEquals(
                            "admin",
                            report.get(0)
                                    .getRepositories()
                                    .get(0)
                                    .getPermission()
                    );
                })
                .verifyComplete();
    }
}