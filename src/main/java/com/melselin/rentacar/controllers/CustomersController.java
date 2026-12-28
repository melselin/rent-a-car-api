package com.melselin.rentacar.controllers;

import com.melselin.rentacar.core.security.CurrentUser;
import com.melselin.rentacar.dtos.CustomerRequest;
import com.melselin.rentacar.dtos.CustomerResponse;
import com.melselin.rentacar.dtos.PageResponse;
import com.melselin.rentacar.services.CustomerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customers")
public class CustomersController {

    private final CustomerService customerService;

    @GetMapping("/me")
    public CustomerResponse getMe(@AuthenticationPrincipal CurrentUser user) {
        return customerService.getById(user.id());
    }

    @PutMapping("/me")
    public CustomerResponse updateMe(
            @AuthenticationPrincipal CurrentUser user, @RequestBody @Valid CustomerRequest request) {
        return customerService.update(user.id(), request);
    }

    @GetMapping
    public PageResponse<CustomerResponse> search(
            @RequestParam(defaultValue = "") String lastName,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return customerService.search(lastName, page, size);
    }

    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable int id) {
        return customerService.getById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        customerService.delete(id);
    }
}
