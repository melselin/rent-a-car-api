package com.melselin.rentacar.dtos;

import com.melselin.rentacar.entities.NamedEntity;

public record NameResponse(int id, String name) {

    public static NameResponse of(NamedEntity entity) {
        return new NameResponse(entity.getId(), entity.getName());
    }
}
