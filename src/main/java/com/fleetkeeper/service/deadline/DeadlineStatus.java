package com.fleetkeeper.service.deadline;

// Ordered from best to worst, so the statuses of two rules can be compared.
public enum DeadlineStatus {
    VALID,
    EXPIRING,
    EXPIRED
}
