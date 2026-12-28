package com.fleetkeeper.service.deadline;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

// Reuses the other two rules, so the limits and warnings are defined only once.
@Component
public class EarliestOfDeadlineRule implements DeadlineRule {

    private final DateDeadlineRule dateRule;
    private final MileageDeadlineRule mileageRule;

    public EarliestOfDeadlineRule(DateDeadlineRule dateRule, MileageDeadlineRule mileageRule) {
        this.dateRule = dateRule;
        this.mileageRule = mileageRule;
    }

    @Override
    public DeadlineKind kind() {
        return DeadlineKind.DATE_OR_MILEAGE;
    }

    @Override
    public boolean accepts(Deadline deadline) {
        return deadline.expiresOn() != null && deadline.expiresAtKm() != null;
    }

    @Override
    public DeadlineStatus check(Deadline deadline, LocalDate today, int currentKm) {
        DeadlineStatus byDate = dateRule.check(deadline, today, currentKm);
        DeadlineStatus byMileage = mileageRule.check(deadline, today, currentKm);
        return byDate.compareTo(byMileage) >= 0 ? byDate : byMileage;
    }
}
