package com.fleetkeeper.service.deadline;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class MileageDeadlineRule implements DeadlineRule {

    static final int WARNING_KM = 1_000;

    @Override
    public DeadlineKind kind() {
        return DeadlineKind.MILEAGE;
    }

    @Override
    public boolean accepts(Deadline deadline) {
        return deadline.expiresAtKm() != null && deadline.expiresOn() == null;
    }

    @Override
    public DeadlineStatus check(Deadline deadline, LocalDate today, int currentKm) {
        int remainingKm = deadline.expiresAtKm() - currentKm;
        if (remainingKm <= 0) {
            return DeadlineStatus.EXPIRED;
        }
        return remainingKm <= WARNING_KM ? DeadlineStatus.EXPIRING : DeadlineStatus.VALID;
    }
}
