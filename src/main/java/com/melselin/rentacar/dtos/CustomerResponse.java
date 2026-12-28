package com.melselin.rentacar.dtos;

import com.melselin.rentacar.entities.Customer;
import java.time.LocalDate;

/** Everything about a customer except the password hash. */
public record CustomerResponse(
        int id, String firstName, String lastName, LocalDate birthDate, String address, String email) {

    public static CustomerResponse of(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getBirthDate(), customer.getAddress(), customer.getEmail());
    }
}
