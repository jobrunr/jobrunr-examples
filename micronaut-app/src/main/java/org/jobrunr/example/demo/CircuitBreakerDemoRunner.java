package org.jobrunr.example.demo;

import io.micronaut.context.annotation.Requires;
import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.context.event.StartupEvent;
import jakarta.inject.Singleton;
import org.jobrunr.example.services.TestService;
import org.jobrunr.scheduling.BackgroundJob;

import java.util.stream.IntStream;

import static org.jobrunr.example.services.PriorityQueue.LowPrioQueue;
import static org.jobrunr.scheduling.JobBuilder.aJob;

/**
 * Enqueues the jobs that demo the different circuit breakers configured in {@code application.yaml}.
 * Disabled in tests via {@code demo.circuit-breaker.enabled=false}.
 */
@Singleton
@Requires(property = "demo.circuit-breaker.enabled", value = "true")
public class CircuitBreakerDemoRunner implements ApplicationEventListener<StartupEvent> {

    @Override
    public void onApplicationEvent(StartupEvent event) {
        for (int i = 0; i < 100; i++) {
            BackgroundJob.enqueue(TestService::circuitBrokenJob);
        }

        for (int i = 0; i < 100; i++) {
            BackgroundJob.enqueue(TestService::circuitBrokenIOExceptionJob);
        }

        for (int i = 0; i < 50; i++) {
            BackgroundJob.<TestService>enqueue(x -> x.circuitBrokenJobWithParameterSubstitution(10));
        }

        for (int i = 0; i < 50; i++) {
            BackgroundJob.<TestService>enqueue(x -> x.circuitBrokenJobWithParameterSubstitution(5));
        }

        for (int i = 0; i < 100; i++) {
            BackgroundJob.enqueue(TestService::circuitBrokenIllegalAccessJob);
        }

        BackgroundJob.create(IntStream.range(0, 100)
                .mapToObj(i -> aJob().<TestService>withJobLambda(x -> x.doWorkThatTakesLong(5)).withPriorityQueue(LowPrioQueue)));
    }
}
