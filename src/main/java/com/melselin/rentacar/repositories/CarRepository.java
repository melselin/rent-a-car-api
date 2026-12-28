package com.melselin.rentacar.repositories;

import com.melselin.rentacar.entities.Car;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CarRepository extends JpaRepository<Car, Integer>, JpaSpecificationExecutor<Car> {

    // Brings the brand and the colour in the same query instead of one more query per car.
    @Override
    @EntityGraph(attributePaths = {"brand", "color"})
    Page<Car> findAll(Specification<Car> filter, Pageable pageable);

    /** Keeps the car's row locked until the booking is saved, so two people wait for each other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Car c where c.id = :id")
    Optional<Car> findByIdForBooking(int id);

    boolean existsByLicencePlate(String licencePlate);

    boolean existsByLicencePlateAndIdNot(String licencePlate, int id);
}
