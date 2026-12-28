package com.fleetkeeper.service.deadline;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class DateDeadlineRule implements DeadlineRule {

    static final int WARNING_DAYS = 30;

    @Override
    public DeadlineKind kind() {
        return DeadlineKind.DATE;
    }

    @Override
    public boolean accepts(Deadline deadline) {
        return deadline.expiresOn() != null && deadline.expiresAtKm() == null;
    }

    // The document is still valid on the day it expires.
    @Override
    public DeadlineStatus check(Deadline deadline, LocalDate today, int currentKm) {
        if (today.isAfter(deadline.expiresOn())) {
            return DeadlineStatus.EXPIRED;
        }
        if (!today.plusDays(WARNING_DAYS).isBefore(deadline.expiresOn())) {
            return DeadlineStatus.EXPIRING;
        }
        return DeadlineStatus.VALID;
    }
}
