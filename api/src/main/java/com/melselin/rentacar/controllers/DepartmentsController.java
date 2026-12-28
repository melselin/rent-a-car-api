package com.melselin.rentacar.controllers;

import com.melselin.rentacar.services.DepartmentService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/departments")
public class DepartmentsController extends NamedController {

    public DepartmentsController(DepartmentService service) {
        super(service);
    }
}
