package com.melselin.rentacar.dtos;

import com.melselin.rentacar.entities.Car;
import java.math.BigDecimal;

public record CarResponse(
        int id,
        String model,
        String licencePlate,
        BigDecimal dailyPrice,
        String description,
        NameResponse brand,
        NameResponse color) {

    public static CarResponse of(Car car) {
        return new CarResponse(car.getId(), car.getModel(), car.getLicencePlate(), car.getDailyPrice(),
                car.getDescription(), NameResponse.of(car.getBrand()), NameResponse.of(car.getColor()));
    }
}
