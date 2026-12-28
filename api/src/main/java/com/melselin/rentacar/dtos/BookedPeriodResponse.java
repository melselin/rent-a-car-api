package com.melselin.rentacar.dtos;

import com.melselin.rentacar.entities.Rental;
import java.time.LocalDate;

/** When a car is taken. Says nothing about who took it. */
public record BookedPeriodResponse(LocalDate startDate, LocalDate endDate) {

    public static BookedPeriodResponse of(Rental rental) {
        return new BookedPeriodResponse(rental.getStartDate(), rental.getEndDate());
    }
}
