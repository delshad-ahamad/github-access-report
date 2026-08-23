# GitHub Access Report

A Spring Boot application that generates a user-wise access report for repositories belonging to a GitHub organization.

The application retrieves organization repositories, fetches repository collaborators and their permissions, and aggregates the result so that each GitHub user is listed with the repositories they can access and their effective permission.

## 1. Technology Stack

- Java 17
- Spring Boot 4.1.1
- Spring WebFlux
- Spring WebMVC
- WebClient
- Project Reactor
- JJWT
- Bouncy Castle
- Maven
- JUnit 5
- Mockito

## 2. How to Run the Project

### Prerequisites

Install the following:

- Java 17 or later
- Maven (or use the included Maven Wrapper)
- A GitHub App installed in the target GitHub organization

### Configure Environment Variables

The application does not store the GitHub App credentials or private key in the source code.

Configure these environment variables before starting the application:

```text
GITHUB_APP_ID
GITHUB_APP_INSTALLATION_ID
GITHUB_APP_PRIVATE_KEY_PATH
```

Example:

```text
GITHUB_APP_ID=your-github-app-id
GITHUB_APP_INSTALLATION_ID=your-installation-id
GITHUB_APP_PRIVATE_KEY_PATH=C:\path\to\your\github-app-private-key.pem
```

The corresponding Spring configuration is:

```properties
github.app.id=${GITHUB_APP_ID}
github.app.installation-id=${GITHUB_APP_INSTALLATION_ID}
github.app.private-key-path=${GITHUB_APP_PRIVATE_KEY_PATH}
```

The private key file must remain outside the Git repository and must never be committed to GitHub.

### Start the Application

Using Maven:

```bash
mvn spring-boot:run
```

Using the Maven Wrapper on Windows:

```bash
mvnw.cmd spring-boot:run
```

Using the Maven Wrapper on Linux/macOS:

```bash
./mvnw spring-boot:run
```

The application runs on:

```text
http://localhost:8080
```

## 3. Authentication Configuration

The application uses GitHub App authentication rather than a Personal Access Token.

The authentication flow is:

1. The configured GitHub App ID and private key are used to generate a short-lived JWT.
2. The JWT is sent to GitHub to request an Installation Access Token.
3. The Installation Access Token is cached by `GitHubTokenService`.
4. The token expiry returned by GitHub is used to determine when the cached token should be refreshed.
5. A five-minute safety buffer is applied before the actual token expiry time.
6. `GitHubClient` uses the cached Installation Access Token as a Bearer token for GitHub API requests.

No GitHub Personal Access Token is required by the application.

## 4. How to Call the API

### Access Report Endpoint

```http
GET /api/github/access-report
```

The endpoint requires the GitHub organization name as a query parameter.

### Example

```text
http://localhost:8080/api/github/access-report?organization=cloudeagle-test-org
```

### Example Response

```json
[
  {
    "username": "delshad-ahamad",
    "repositories": [
      {
        "repositoryName": "payment_service",
        "repositoryUrl": "https://github.com/cloudeagle-test-org/payment_service",
        "permission": "admin"
      }
    ]
  },
  {
    "username": "tafseeralam",
    "repositories": [
      {
        "repositoryName": "user_auth",
        "repositoryUrl": "https://github.com/cloudeagle-test-org/user_auth",
        "permission": "admin"
      }
    ]
  }
]
```

The exact users and repositories in the response depend on the organization and the permissions returned by GitHub at request time.

## 5. Design and Implementation Decisions

### User-wise Aggregation

The report is organized by GitHub username.

For each repository, the application retrieves its collaborators and their permissions. The results are then aggregated into:

```text
User
 └── Repositories
      ├── Repository name
      ├── Repository URL
      └── Permission
```

### Pagination

GitHub repository and collaborator APIs are requested using pagination with up to 100 records per page.

This prevents the application from assuming that all repositories or collaborators will fit into a single API response.

### Controlled Concurrency

The application uses reactive processing with bounded concurrency.

- Repository access processing uses a concurrency level of 5.
- Collaborator permission requests use a concurrency level of 10.

This is intended to avoid creating an unbounded number of simultaneous GitHub API requests when processing larger organizations.

### Rate-Limit Handling

GitHub HTTP 429 responses are converted into `GitHubApiException`.

The client retries HTTP 429 failures using exponential backoff with a limited number of retry attempts.

If the retries are exhausted, the GitHub API exception is propagated to the global exception handler.

### Error Handling

GitHub API failures are represented by `GitHubApiException`.

`GlobalExceptionHandler` provides a consistent JSON error response for GitHub API failures and unexpected application errors.

### Token Caching

Installation Access Tokens are cached instead of requesting a new token for every GitHub API call.

The cache uses the `expires_at` value returned by GitHub and refreshes the token before it expires.

## 6. Project Structure

```text
src/
├── main/
│   ├── java/
│   │   └── com/cloudeagle/githubaccess/
│   │       ├── auth/
│   │       │   ├── GitHubAppAuthenticationService.java
│   │       │   ├── GitHubInstallationTokenResponse.java
│   │       │   └── GitHubTokenService.java
│   │       │
│   │       ├── client/
│   │       │   └── GitHubClient.java
│   │       │
│   │       ├── config/
│   │       │   └── GitHubClientConfig.java
│   │       │
│   │       ├── controller/
│   │       │   └── GitHubAccessController.java
│   │       │
│   │       ├── exception/
│   │       │   ├── GitHubApiException.java
│   │       │   ├── GitHubErrorResponse.java
│   │       │   └── GlobalExceptionHandler.java
│   │       │
│   │       ├── model/
│   │       │   ├── GitHubCollaborator.java
│   │       │   ├── GitHubCollaboratorPermission.java
│   │       │   └── GitHubRepository.java
│   │       │
│   │       └── service/
│   │           └── GitHubAccessReportService.java
│   │
│   └── resources/
│       └── application.properties
│
└── test/
    └── java/
        └── com/cloudeagle/githubaccess/
            ├── auth/
            │   └── GitHubTokenServiceTest.java
            ├── client/
            │   └── GitHubClientTest.java
            ├── controller/
            │   └── GitHubAccessControllerTest.java
            ├── exception/
            │   └── GlobalExceptionHandlerTest.java
            └── service/
                └── GitHubAccessReportServiceTest.java
```

## 7. Testing

The project includes automated tests for:

- User-wise access report aggregation
- Installation token caching
- Token expiry and refresh
- GitHub repository retrieval
- GitHub collaborator retrieval
- GitHub API error conversion
- HTTP 429 retry behavior
- Controller behavior
- Global exception handling

Run the complete test suite with:

```bash
mvn test
```

The current test suite contains 11 test cases and passes successfully with zero failures and zero errors.

## 8. Security Considerations

- GitHub App credentials are supplied through environment variables.
- The GitHub App private key is stored outside the source repository.
- No Personal Access Token is hardcoded in the application.
- Sensitive credentials must not be committed to Git.
- The repository should contain only configuration placeholders, not real secrets.

## 9. Assumptions

- The configured GitHub App is installed in the target organization with the permissions required to read repositories, collaborators, and collaborator permissions.
- The GitHub App installation has access to the repositories that need to be included in the report.
- The organization name supplied to the API belongs to an organization accessible by the configured GitHub App.
- Repository and collaborator pagination is required because an organization may contain more than 100 repositories or collaborators.
- The report focuses on repository access permissions. It does not attempt to report individual Git push/pull activity or GitHub audit events.

## 10. Main API

```text
GET /api/github/access-report?organization={organization}
```

Example:

```text
http://localhost:8080/api/github/access-report?organization=cloudeagle-test-org
```