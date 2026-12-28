package com.melselin.rentacar.entities;

import com.melselin.rentacar.core.errors.InvalidRequestException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** The days a car is away. The first and the last day both count. */
public record RentalPeriod(LocalDate start, LocalDate end) {

    public RentalPeriod {
        if (end.isBefore(start)) {
            throw new InvalidRequestException("The rental cannot end before it starts.");
        }
    }

    public long days() {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    public BigDecimal priceAt(BigDecimal dailyPrice) {
        return dailyPrice.multiply(BigDecimal.valueOf(days()));
    }
}
