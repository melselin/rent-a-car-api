package com.melselin.rentacar.dtos;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** The price is not here on purpose: the server works it out. */
public record RentalRequest(
        @NotNull Integer carId,
        @NotNull @FutureOrPresent LocalDate startDate,
        @NotNull LocalDate endDate) {
}
