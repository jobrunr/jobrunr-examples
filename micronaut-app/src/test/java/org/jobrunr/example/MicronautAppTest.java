package org.jobrunr.example;

import io.micronaut.context.annotation.Property;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.jobrunr.example.services.EmailService;
import org.jobrunr.jobs.Job;
import org.jobrunr.jobs.JobId;
import org.jobrunr.jobs.RecurringJob;
import org.jobrunr.storage.StorageProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jobrunr.jobs.JobAssert.assertThat;
import static org.jobrunr.jobs.RecurringJobAssert.assertThat;

@MicronautTest
@Property(name = "jobrunr.background-job-server.enabled", value = "false")
@Property(name = "jobrunr.dashboard.enabled", value = "false")
@Property(name = "demo.circuit-breaker.enabled", value = "false")
class MicronautAppTest {

    @Inject
    StorageProvider storageProvider;

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void recurringJobIsCreatedAfterStartup() {
        RecurringJob recurringJob = storageProvider.getRecurringJobById("weekly-digest");

        assertThat(recurringJob)
                .hasId("weekly-digest")
                .hasScheduleExpression("0 9 * * MON")
                .hasJobDetails(EmailService.class, "sendWeeklyDigest");
    }

    @Test
    void subscribeEndpointEnqueuesConfirmationEmail() {
        String email = "alice@example.com";

        HttpResponse<String> response = post("/subscribe?email=" + email);

        assertThat(response.getStatus().getCode()).isEqualTo(202);
        Job job = storageProvider.getJobById(jobIdFrom(response));
        assertThat(job)
                .hasJobDetails(EmailService.class, "sendConfirmation", email);
    }

    @Test
    void confirmEndpointSchedulesWelcomeEmail() {
        String email = "bob@example.com";

        HttpResponse<String> response = post("/confirm?email=" + email);

        assertThat(response.getStatus().getCode()).isEqualTo(202);
        Job job = storageProvider.getJobById(jobIdFrom(response));
        assertThat(job)
                .hasJobDetails(EmailService.class, "sendWelcome", email);
    }

    private HttpResponse<String> post(String path) {
        return client.toBlocking().exchange(HttpRequest.POST(path, null), String.class);
    }

    private static JobId jobIdFrom(HttpResponse<String> response) {
        String body = response.body();
        int index = body.lastIndexOf("job id ");
        if (index < 0) {
            throw new AssertionError("No job id in response: " + body);
        }
        return JobId.parse(body.substring(index + "job id ".length()).trim());
    }
}
