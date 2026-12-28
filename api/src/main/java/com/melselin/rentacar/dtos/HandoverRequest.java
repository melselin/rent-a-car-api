package com.melselin.rentacar.dtos;

import jakarta.validation.constraints.NotNull;

public record HandoverRequest(@NotNull Integer employeeId) {
}
