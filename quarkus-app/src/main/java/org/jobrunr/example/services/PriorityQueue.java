package org.jobrunr.example.services;

/**
 * The JobRunr Pro priority queues used in this example, ordered from highest to lowest priority.
 * The queue names must match the {@code quarkus.jobrunr.queues.names} configuration.
 */
public enum PriorityQueue {
    HighPrioQueue,
    Default,
    LowPrioQueue
}
