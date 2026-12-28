package com.fleetkeeper.service;

import com.fleetkeeper.domain.Deadline;
import java.time.LocalDate;

public record NewDocument(
        Long documentTypeId, String number, String issuer, LocalDate issuedOn, Deadline deadline, String notes) {
}
