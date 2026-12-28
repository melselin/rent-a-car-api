package com.melselin.rentacar.services;

import com.melselin.rentacar.core.errors.NotFoundException;
import com.melselin.rentacar.dtos.EmployeeRequest;
import com.melselin.rentacar.dtos.EmployeeResponse;
import com.melselin.rentacar.entities.Employee;
import com.melselin.rentacar.repositories.EmployeeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAllByOrderByLastNameAscFirstNameAsc().stream().map(EmployeeResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getById(int id) {
        return EmployeeResponse.of(find(id));
    }

    public EmployeeResponse add(EmployeeRequest request) {
        return EmployeeResponse.of(employeeRepository.saveAndFlush(fill(new Employee(), request)));
    }

    public EmployeeResponse update(int id, EmployeeRequest request) {
        return EmployeeResponse.of(fill(find(id), request));
    }

    public void delete(int id) {
        employeeRepository.delete(find(id));
        employeeRepository.flush();
    }

    Employee find(int id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("There is no employee with the number " + id + "."));
    }

    private Employee fill(Employee employee, EmployeeRequest request) {
        employee.setDepartment(departmentService.find(request.departmentId()));
        employee.setFirstName(request.firstName().strip());
        employee.setLastName(request.lastName().strip());
        employee.setAddress(request.address());
        return employee;
    }
}
