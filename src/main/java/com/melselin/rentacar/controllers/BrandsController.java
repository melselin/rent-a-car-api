package com.melselin.rentacar.controllers;

import com.melselin.rentacar.services.BrandService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/brands")
public class BrandsController extends NamedController {

    public BrandsController(BrandService service) {
        super(service);
    }
}
