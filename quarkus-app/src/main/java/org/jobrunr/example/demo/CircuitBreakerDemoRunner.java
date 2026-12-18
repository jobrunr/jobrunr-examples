package org.jobrunr.example.demo;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jobrunr.example.services.TestService;
import org.jobrunr.scheduling.BackgroundJob;
import org.jobrunr.scheduling.JobScheduler;

import java.util.stream.IntStream;

import static org.jobrunr.example.services.PriorityQueue.LowPrioQueue;
import static org.jobrunr.scheduling.JobBuilder.aJob;

/**
 * Enqueues the jobs that demo the different circuit breakers configured in {@code application.properties}.
 * Disabled in tests via {@code demo.circuit-breaker.enabled=false}.
 */
@ApplicationScoped
public class CircuitBreakerDemoRunner {

    @Inject
    JobScheduler jobScheduler;

    @ConfigProperty(name = "demo.circuit-breaker.enabled", defaultValue = "false")
    boolean demoEnabled;

    void onStart(@Observes StartupEvent event) {
        if (!demoEnabled) {
            return;
        }

        for (int i = 0; i < 100; i++) {
            jobScheduler.enqueue(TestService::circuitBrokenJob);
        }

        for (int i = 0; i < 100; i++) {
            jobScheduler.enqueue(TestService::circuitBrokenIOExceptionJob);
        }

        for (int i = 0; i < 50; i++) {
            jobScheduler.<TestService>enqueue(x -> x.circuitBrokenJobWithParameterSubstitution(10));
        }

        for (int i = 0; i < 50; i++) {
            jobScheduler.<TestService>enqueue(x -> x.circuitBrokenJobWithParameterSubstitution(5));
        }

        for (int i = 0; i < 100; i++) {
            jobScheduler.enqueue(TestService::circuitBrokenIllegalAccessJob);
        }

        BackgroundJob.create(IntStream.range(0, 100)
                .mapToObj(i -> aJob().<TestService>withJobLambda(x -> x.doWorkThatTakesLong(5)).withPriorityQueue(LowPrioQueue)));
    }
}
