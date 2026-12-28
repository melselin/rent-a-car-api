package com.melselin.rentacar.services;

import com.melselin.rentacar.entities.Color;
import com.melselin.rentacar.repositories.ColorRepository;
import org.springframework.stereotype.Service;

@Service
public class ColorService extends NamedService<Color> {

    public ColorService(ColorRepository repository) {
        super(repository, Color::new, "colour");
    }
}
