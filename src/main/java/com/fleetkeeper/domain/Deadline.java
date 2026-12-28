package com.fleetkeeper.domain;

import jakarta.persistence.Embeddable;
import java.time.LocalDate;

// Kept in the columns of the documents table; a missing limit is null.
@Embeddable
public record Deadline(LocalDate expiresOn, Integer expiresAtKm) {
}
