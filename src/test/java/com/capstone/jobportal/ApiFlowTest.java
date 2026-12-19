package com.capstone.jobportal;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/** Starts the whole application on a random port with an in-memory database. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:flow;DB_CLOSE_DELAY=-1",
        "app.seed=true"})
class ApiFlowTest {

    @Autowired
    private Environment env;
    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void candidateAppliesAndEmployerShortlists() throws Exception {
        String candidate = login("candidate@demo.com");
        String employer = login("employer@demo.com");

        HttpResponse<String> jobs = send("GET", "/api/jobs?q=java", null, null);
        assertThat(jobs.statusCode()).isEqualTo(200);
        String jobId = first(jobs.body(), "\"id\":(\\d+)");

        String body = "{\"coverLetter\":\"Hello\",\"resumeUrl\":\"https://example.com/cv\"}";
        String path = "/api/jobs/" + jobId + "/applications";
        assertThat(send("POST", path, null, body).statusCode()).isEqualTo(401);
        assertThat(send("POST", path, employer, body).statusCode()).isEqualTo(403);
        HttpResponse<String> applied = send("POST", path, candidate, body);
        assertThat(applied.statusCode()).isEqualTo(201);
        assertThat(send("POST", path, candidate, body).statusCode()).isEqualTo(409);

        assertThat(send("GET", path + "/received", candidate, null).statusCode()).isEqualTo(403);
        assertThat(send("GET", path + "/received", employer, null).body()).contains("candidate@demo.com");

        String applicationId = first(applied.body(), "\"id\":(\\d+)");
        HttpResponse<String> updated = send("PATCH", "/api/applications/" + applicationId + "/status",
                employer, "{\"status\":\"SHORTLISTED\"}");
        assertThat(updated.statusCode()).isEqualTo(200);
        assertThat(updated.body()).contains("SHORTLISTED");

        HttpResponse<String> stats = send("GET", "/api/employer/stats", employer, null);
        assertThat(stats.statusCode()).isEqualTo(200);
        assertThat(stats.body()).contains("\"SHORTLISTED\":1");
        assertThat(send("GET", "/api/employer/stats", candidate, null).statusCode()).isEqualTo(403);

        String statusPath = "/api/applications/" + applicationId + "/status";
        assertThat(send("PATCH", statusPath, employer, "{\"status\":\"HIRED\"}").statusCode()).isEqualTo(200);
        assertThat(send("PATCH", statusPath, employer, "{\"status\":\"REJECTED\"}").statusCode()).isEqualTo(409);
        assertThat(send("DELETE", "/api/applications/" + applicationId, candidate, null).statusCode()).isEqualTo(409);
        assertThat(send("DELETE", "/api/applications/" + applicationId, employer, null).statusCode()).isEqualTo(403);
    }

    private String login(String email) throws Exception {
        HttpResponse<String> response = send("POST", "/api/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"Demo@1234\"}");
        assertThat(response.statusCode()).isEqualTo(200);
        return first(response.body(), "\"token\":\"([^\"]+)\"");
    }

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        String url = "http://localhost:" + env.getProperty("local.server.port") + path;
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (body != null) request.header("Content-Type", "application/json");
        if (token != null) request.header("Authorization", "Bearer " + token);
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String first(String text, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(text);
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }
}
