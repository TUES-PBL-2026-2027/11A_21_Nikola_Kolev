package com.fleetkeeper.service;

import com.fleetkeeper.domain.Document;
import com.fleetkeeper.service.deadline.DateDeadlineRule;
import com.fleetkeeper.service.deadline.DeadlineStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class RequiredDocuments {

    // The same names are added by the V3 migration.
    static final List<String> TYPE_NAMES = List.of("ГТП", "Гражданска отговорност");

    // Both types expire by date, so the mileage does not matter.
    private static final int NO_MILEAGE = 0;

    private final LatestDocuments latestDocuments;
    private final DateDeadlineRule dateRule;

    public RequiredDocuments(LatestDocuments latestDocuments, DateDeadlineRule dateRule) {
        this.latestDocuments = latestDocuments;
        this.dateRule = dateRule;
    }

    public void requireValid(Long vehicleId, LocalDate date) {
        Map<String, Document> latest = latestDocuments.byTypeName(vehicleId);
        for (String typeName : TYPE_NAMES) {
            Document document = latest.get(typeName);
            if (document == null || isExpired(document, date)) {
                throw new ConflictException("The vehicle has no valid " + typeName + " on " + date);
            }
        }
    }

    private boolean isExpired(Document document, LocalDate date) {
        return dateRule.check(document.getDeadline(), date, NO_MILEAGE) == DeadlineStatus.EXPIRED;
    }
}
