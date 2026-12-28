package com.melselin.rentacar.repositories;

import com.melselin.rentacar.entities.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @EntityGraph(attributePaths = "department")
    List<Employee> findAllByOrderByLastNameAscFirstNameAsc();
}
