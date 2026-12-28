package com.melselin.rentacar.repositories;

import com.melselin.rentacar.entities.Car;
import com.melselin.rentacar.entities.Rental;
import com.melselin.rentacar.entities.RentalPeriod;
import org.springframework.data.jpa.domain.Specification;

public final class CarFilters {

    private CarFilters() {
    }

    public static Specification<Car> hasBrand(int brandId) {
        return (car, query, cb) -> cb.equal(car.get("brand").get("id"), brandId);
    }

    public static Specification<Car> hasColor(int colorId) {
        return (car, query, cb) -> cb.equal(car.get("color").get("id"), colorId);
    }

    /** Two periods overlap when each one starts before the other one ends. */
    public static Specification<Car> isFreeDuring(RentalPeriod period) {
        return (car, query, cb) -> {
            var overlapping = query.subquery(Integer.class);
            var rental = overlapping.from(Rental.class);
            overlapping.select(rental.get("id")).where(
                    cb.equal(rental.get("car"), car),
                    cb.isFalse(rental.get("cancelled")),
                    cb.lessThanOrEqualTo(rental.get("startDate"), period.end()),
                    cb.greaterThanOrEqualTo(rental.get("endDate"), period.start()));
            return cb.not(cb.exists(overlapping));
        };
    }
}
