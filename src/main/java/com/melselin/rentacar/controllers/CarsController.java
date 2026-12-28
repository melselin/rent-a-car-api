package com.melselin.rentacar.controllers;

import com.melselin.rentacar.dtos.BookedPeriodResponse;
import com.melselin.rentacar.dtos.CarRequest;
import com.melselin.rentacar.dtos.CarResponse;
import com.melselin.rentacar.dtos.PageResponse;
import com.melselin.rentacar.services.CarService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/cars")
public class CarsController {

    private final CarService carService;

    @GetMapping
    public PageResponse<CarResponse> search(
            @RequestParam(required = false) Integer brandId,
            @RequestParam(required = false) Integer colorId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return carService.search(brandId, colorId, from, to, page, size);
    }

    @GetMapping("/{id}")
    public CarResponse getById(@PathVariable int id) {
        return carService.getById(id);
    }

    @GetMapping("/{id}/booked")
    public List<BookedPeriodResponse> getBookedPeriods(@PathVariable int id) {
        return carService.getBookedPeriods(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarResponse add(@RequestBody @Valid CarRequest request) {
        return carService.add(request);
    }

    @PutMapping("/{id}")
    public CarResponse update(@PathVariable int id, @RequestBody @Valid CarRequest request) {
        return carService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        carService.delete(id);
    }
}
