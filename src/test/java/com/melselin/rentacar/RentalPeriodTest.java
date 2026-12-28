package com.melselin.rentacar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.melselin.rentacar.core.errors.InvalidRequestException;
import com.melselin.rentacar.entities.RentalPeriod;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RentalPeriodTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 3, 1);

    @Test
    void theFirstAndTheLastDayBothCount() {
        assertThat(new RentalPeriod(MONDAY, MONDAY.plusDays(4)).days()).isEqualTo(5);
    }

    @Test
    void oneDayIsTheShortestRental() {
        assertThat(new RentalPeriod(MONDAY, MONDAY).days()).isEqualTo(1);
    }

    @Test
    void thePriceKeepsItsCents() {
        assertThat(new RentalPeriod(MONDAY, MONDAY.plusDays(2)).priceAt(new BigDecimal("35.50")))
                .isEqualByComparingTo("106.50");
    }

    @Test
    void theEndCannotComeFirst() {
        assertThatThrownBy(() -> new RentalPeriod(MONDAY, MONDAY.minusDays(1)))
                .isInstanceOf(InvalidRequestException.class);
    }
}
