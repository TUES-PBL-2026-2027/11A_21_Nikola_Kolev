package com.fleetkeeper.controller;

import com.fleetkeeper.domain.MileageReading;
import java.time.LocalDate;

public record MileageReadingResponse(Long id, int km, LocalDate recordedOn, String recordedBy) {

    static MileageReadingResponse from(MileageReading reading) {
        return new MileageReadingResponse(
                reading.getId(), reading.getKm(), reading.getRecordedOn(), reading.getRecordedBy().getFullName());
    }
}
