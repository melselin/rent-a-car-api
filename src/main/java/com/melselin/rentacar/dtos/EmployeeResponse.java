package com.melselin.rentacar.dtos;

import com.melselin.rentacar.entities.Employee;

public record EmployeeResponse(int id, String firstName, String lastName, String address, NameResponse department) {

    public static EmployeeResponse of(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getFirstName(), employee.getLastName(),
                employee.getAddress(), NameResponse.of(employee.getDepartment()));
    }
}
