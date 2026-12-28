package com.melselin.rentacar.dtos;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CarRequest(
        @NotBlank @Size(max = 80) String model,
        @NotBlank @Size(max = 16) String licencePlate,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal dailyPrice,
        @Size(max = 500) String description,
        @NotNull Integer brandId,
        @NotNull Integer colorId) {
}
