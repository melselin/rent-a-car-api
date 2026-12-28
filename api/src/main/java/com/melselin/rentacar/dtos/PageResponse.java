package com.melselin.rentacar.dtos;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public record PageResponse<T>(List<T> items, int page, int totalPages, long totalItems) {

    public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> toResponse) {
        return new PageResponse<>(page.map(toResponse).getContent(), page.getNumber(),
                page.getTotalPages(), page.getTotalElements());
    }
}
