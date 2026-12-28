package com.melselin.rentacar.controllers;

import com.melselin.rentacar.services.ColorService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/colors")
public class ColorsController extends NamedController {

    public ColorsController(ColorService service) {
        super(service);
    }
}
