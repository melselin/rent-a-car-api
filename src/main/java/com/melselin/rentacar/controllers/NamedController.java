package com.melselin.rentacar.controllers;

import com.melselin.rentacar.dtos.NameRequest;
import com.melselin.rentacar.dtos.NameResponse;
import com.melselin.rentacar.services.NamedService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

/** The five addresses brands, colours and departments have in common. */
@RequiredArgsConstructor
public abstract class NamedController {

    private final NamedService<?> service;

    @GetMapping
    public List<NameResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public NameResponse getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NameResponse add(@RequestBody @Valid NameRequest request) {
        return service.add(request);
    }

    @PutMapping("/{id}")
    public NameResponse update(@PathVariable int id, @RequestBody @Valid NameRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        service.delete(id);
    }
}
