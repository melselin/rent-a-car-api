package com.melselin.rentacar.controllers;

import com.melselin.rentacar.core.security.CurrentUser;
import com.melselin.rentacar.dtos.HandoverRequest;
import com.melselin.rentacar.dtos.PageResponse;
import com.melselin.rentacar.dtos.RentalRequest;
import com.melselin.rentacar.dtos.RentalResponse;
import com.melselin.rentacar.services.RentalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rentals")
public class RentalsController {

    private final RentalService rentalService;

    @GetMapping
    public PageResponse<RentalResponse> getAll(
            @AuthenticationPrincipal CurrentUser user,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return rentalService.getAll(user, page, size);
    }

    @GetMapping("/{id}")
    public RentalResponse getById(@AuthenticationPrincipal CurrentUser user, @PathVariable int id) {
        return rentalService.getById(user, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse book(@AuthenticationPrincipal CurrentUser user, @RequestBody @Valid RentalRequest request) {
        return rentalService.book(user, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal CurrentUser user, @PathVariable int id) {
        rentalService.cancel(user, id);
    }

    @PutMapping("/{id}/employee")
    public RentalResponse setEmployee(
            @AuthenticationPrincipal CurrentUser user, @PathVariable int id,
            @RequestBody @Valid HandoverRequest request) {
        return rentalService.setEmployee(user, id, request.employeeId());
    }
}
