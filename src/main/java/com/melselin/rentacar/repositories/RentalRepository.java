package com.melselin.rentacar.repositories;

import com.melselin.rentacar.entities.Rental;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RentalRepository extends JpaRepository<Rental, Integer> {

    @Query("""
            select count(r) > 0 from Rental r
            where r.car.id = :carId and not r.cancelled
              and r.startDate <= :end and r.endDate >= :start
            """)
    boolean isTaken(int carId, LocalDate start, LocalDate end);

    List<Rental> findByCarIdAndCancelledFalseAndEndDateGreaterThanEqualOrderByStartDate(int carId, LocalDate from);

    @Override
    @EntityGraph(attributePaths = {"car", "customer", "employee"})
    Page<Rental> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"car", "customer", "employee"})
    Page<Rental> findByCustomerId(int customerId, Pageable pageable);
}
