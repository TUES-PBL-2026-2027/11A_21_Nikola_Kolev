package com.fleetkeeper.service.deadline;

import static org.assertj.core.api.Assertions.assertThat;

import com.fleetkeeper.domain.Deadline;
import com.fleetkeeper.domain.DeadlineKind;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class DeadlineRuleTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);
    private static final int LIMIT_KM = 15_000;

    private final DateDeadlineRule dateRule = new DateDeadlineRule();
    private final MileageDeadlineRule mileageRule = new MileageDeadlineRule();
    private final EarliestOfDeadlineRule earliestRule = new EarliestOfDeadlineRule(dateRule, mileageRule);

    @ParameterizedTest
    @CsvSource({"-1, EXPIRED", "0, EXPIRING", "30, EXPIRING", "31, VALID"})
    void dateRuleDependsOnRemainingDays(int daysLeft, DeadlineStatus expected) {
        Deadline deadline = new Deadline(TODAY.plusDays(daysLeft), null);

        assertThat(dateRule.check(deadline, TODAY, 0)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"15001, EXPIRED", "15000, EXPIRED", "14999, EXPIRING", "14000, EXPIRING", "13999, VALID"})
    void mileageRuleDependsOnRemainingKilometers(int currentKm, DeadlineStatus expected) {
        Deadline deadline = new Deadline(null, LIMIT_KM);

        assertThat(mileageRule.check(deadline, TODAY, currentKm)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"-1, 0, EXPIRED", "100, 15000, EXPIRED", "10, 0, EXPIRING", "100, 0, VALID"})
    void combinedRuleTakesTheWorseOfTheTwo(int daysLeft, int currentKm, DeadlineStatus expected) {
        Deadline deadline = new Deadline(TODAY.plusDays(daysLeft), LIMIT_KM);

        assertThat(earliestRule.check(deadline, TODAY, currentKm)).isEqualTo(expected);
    }

    @Test
    void eachRuleAcceptsOnlyItsOwnLimits() {
        Deadline onlyDate = new Deadline(TODAY, null);
        Deadline onlyMileage = new Deadline(null, LIMIT_KM);
        Deadline both = new Deadline(TODAY, LIMIT_KM);

        assertThat(List.of(onlyDate, onlyMileage, both)).filteredOn(dateRule::accepts).containsExactly(onlyDate);
        assertThat(List.of(onlyDate, onlyMileage, both)).filteredOn(mileageRule::accepts).containsExactly(onlyMileage);
        assertThat(List.of(onlyDate, onlyMileage, both)).filteredOn(earliestRule::accepts).containsExactly(both);
    }

    @ParameterizedTest
    @EnumSource(DeadlineKind.class)
    void everyKindHasRule(DeadlineKind kind) {
        DeadlineRules rules = new DeadlineRules(List.of(dateRule, mileageRule, earliestRule));

        assertThat(rules.forKind(kind).kind()).isEqualTo(kind);
    }
}
