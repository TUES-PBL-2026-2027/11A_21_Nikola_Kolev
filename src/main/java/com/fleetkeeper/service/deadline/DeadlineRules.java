package com.fleetkeeper.service.deadline;

import com.fleetkeeper.domain.DeadlineKind;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

// Spring passes in every DeadlineRule, so a new rule needs no change here.
@Component
public class DeadlineRules {

    private final Map<DeadlineKind, DeadlineRule> rulesByKind;

    public DeadlineRules(List<DeadlineRule> rules) {
        this.rulesByKind = rules.stream()
                .collect(Collectors.toUnmodifiableMap(DeadlineRule::kind, Function.identity()));
    }

    public DeadlineRule forKind(DeadlineKind kind) {
        DeadlineRule rule = rulesByKind.get(kind);
        if (rule == null) {
            throw new IllegalStateException("No deadline rule for " + kind);
        }
        return rule;
    }
}
