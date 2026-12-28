package com.melselin.rentacar.services;

import com.melselin.rentacar.entities.Department;
import com.melselin.rentacar.repositories.DepartmentRepository;
import org.springframework.stereotype.Service;

@Service
public class DepartmentService extends NamedService<Department> {

    public DepartmentService(DepartmentRepository repository) {
        super(repository, Department::new, "department");
    }
}
