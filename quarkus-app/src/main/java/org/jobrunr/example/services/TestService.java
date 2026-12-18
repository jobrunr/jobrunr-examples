package org.jobrunr.example.services;

import io.quarkus.arc.Unremovable;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import org.jobrunr.jobs.annotations.Job;

import java.io.IOException;
import java.time.Instant;

/**
 * Service used to demo the JobRunr Pro circuit breaker feature. The first jobs fail on purpose so that the
 * configured circuit breakers open, after which the remaining jobs are put in the AWAITING_CIRCUIT_BREAKER state.
 */
@ApplicationScoped
@Unremovable
@RegisterForReflection
public class TestService {

    /**
     * All jobs fail until this instant (set when the JVM starts). Jobs using {@code DEMO_FAIL_UNTIL.plusSeconds(45)}
     * keep failing a bit longer so that the different failure policies can be observed.
     */
    public static final Instant DEMO_FAIL_UNTIL = Instant.now().plusSeconds(60);

    @Job(circuitBreaker = "my-circuit-breaker")
    public void circuitBrokenJob() throws InterruptedException {
        Thread.sleep(5000);
        if (Instant.now().isBefore(DEMO_FAIL_UNTIL)) {
            throw new RuntimeException("Simulated downstream outage");
        }
    }

    @Job(circuitBreaker = "io-breaker")
    public void circuitBrokenIOExceptionJob() throws InterruptedException, IOException {
        Thread.sleep(5000);
        if (Instant.now().isBefore(DEMO_FAIL_UNTIL.plusSeconds(45))) {
            throw new IOException("Simulated downstream outage");
        }
    }

    @Job
    public void circuitBrokenIllegalAccessJob() throws InterruptedException, IllegalAccessException {
        Thread.sleep(5000);
        if (Instant.now().isBefore(DEMO_FAIL_UNTIL.plusSeconds(45))) {
            throw new IllegalAccessException("Simulated downstream outage");
        }
    }

    @Job(circuitBreaker = "breaker-%0")
    public void circuitBrokenJobWithParameterSubstitution(int number) throws InterruptedException {
        Thread.sleep(5000);
        if (Instant.now().isBefore(DEMO_FAIL_UNTIL.plusSeconds(45))) {
            throw new RuntimeException("Simulated downstream outage");
        }
    }

    public void doWorkThatTakesLong(int seconds) throws InterruptedException {
        Thread.sleep(seconds * 1000L);
    }
}
