package com.melselin.rentacar.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "cars")
@Getter
@Setter
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String model;

    private String licencePlate;

    private BigDecimal dailyPrice;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Color color;
}
