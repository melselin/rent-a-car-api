package com.melselin.rentacar.services;

import com.melselin.rentacar.entities.Brand;
import com.melselin.rentacar.repositories.BrandRepository;
import org.springframework.stereotype.Service;

@Service
public class BrandService extends NamedService<Brand> {

    public BrandService(BrandRepository repository) {
        super(repository, Brand::new, "brand");
    }
}
