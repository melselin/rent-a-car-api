package com.melselin.rentacar.services;

import com.melselin.rentacar.core.errors.NotFoundException;
import com.melselin.rentacar.dtos.CustomerRequest;
import com.melselin.rentacar.dtos.CustomerResponse;
import com.melselin.rentacar.dtos.PageResponse;
import com.melselin.rentacar.entities.Customer;
import com.melselin.rentacar.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> search(String lastName, int page, int size) {
        var byName = PageRequest.of(page, size, Sort.by("lastName", "firstName", "id"));
        return PageResponse.of(customerRepository.findByLastNameStartingWithIgnoreCase(lastName, byName),
                CustomerResponse::of);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(int id) {
        return CustomerResponse.of(find(id));
    }

    public CustomerResponse update(int id, CustomerRequest request) {
        Customer customer = find(id);
        customer.setFirstName(request.firstName().strip());
        customer.setLastName(request.lastName().strip());
        customer.setAddress(request.address());
        return CustomerResponse.of(customer);
    }

    public void delete(int id) {
        customerRepository.delete(find(id));
        customerRepository.flush();
    }

    private Customer find(int id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("There is no customer with the number " + id + "."));
    }
}
