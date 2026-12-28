package com.melselin.rentacar.repositories;

import com.melselin.rentacar.entities.Customer;
import com.melselin.rentacar.entities.Role;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    Page<Customer> findByLastNameStartingWithIgnoreCase(String lastName, Pageable pageable);
}
