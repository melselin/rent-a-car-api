package com.melselin.rentacar.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NameRequest(@NotBlank @Size(min = 2, max = 60) String name) {
}
