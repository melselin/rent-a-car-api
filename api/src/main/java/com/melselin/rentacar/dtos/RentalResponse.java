package com.melselin.rentacar.dtos;

import com.melselin.rentacar.entities.Employee;
import com.melselin.rentacar.entities.Rental;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RentalResponse(
        int id,
        int carId,
        String car,
        int customerId,
        Integer employeeId,
        LocalDate startDate,
        LocalDate endDate,
        long days,
        BigDecimal dailyPrice,
        BigDecimal totalPrice,
        boolean cancelled) {

    public static RentalResponse of(Rental rental) {
        Employee employee = rental.getEmployee();
        return new RentalResponse(rental.getId(), rental.getCar().getId(), rental.getCar().getModel(),
                rental.getCustomer().getId(), employee == null ? null : employee.getId(),
                rental.getStartDate(), rental.getEndDate(), rental.days(),
                rental.getDailyPrice(), rental.getTotalPrice(), rental.isCancelled());
    }
}
