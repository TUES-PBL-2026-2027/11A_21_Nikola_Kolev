package com.fleetkeeper.service.deadline;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import java.time.LocalDate;

public interface DeadlineRule {

    DeadlineKind kind();

    /** Tells whether exactly the limits that this kind needs are filled in. */
    boolean accepts(Deadline deadline);

    DeadlineStatus check(Deadline deadline, LocalDate today, int currentKm);
}
