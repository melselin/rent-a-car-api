package com.melselin.rentacar.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rentals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Car car;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Customer customer;

    /** Who hands over the car. Chosen later by an admin. */
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    private Employee employee;

    private LocalDate startDate;

    private LocalDate endDate;

    // Copied from the car, so a later price change does not touch old rentals.
    private BigDecimal dailyPrice;

    private BigDecimal totalPrice;

    private boolean cancelled;

    public Rental(Car car, Customer customer, RentalPeriod period) {
        this.car = car;
        this.customer = customer;
        this.startDate = period.start();
        this.endDate = period.end();
        this.dailyPrice = car.getDailyPrice();
        this.totalPrice = period.priceAt(car.getDailyPrice());
    }

    public void cancel() {
        this.cancelled = true;
    }

    public long days() {
        return new RentalPeriod(startDate, endDate).days();
    }
}
