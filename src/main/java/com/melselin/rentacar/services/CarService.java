package com.melselin.rentacar.services;

import com.melselin.rentacar.core.errors.ConflictException;
import com.melselin.rentacar.core.errors.InvalidRequestException;
import com.melselin.rentacar.core.errors.NotFoundException;
import com.melselin.rentacar.dtos.BookedPeriodResponse;
import com.melselin.rentacar.dtos.CarRequest;
import com.melselin.rentacar.dtos.CarResponse;
import com.melselin.rentacar.dtos.PageResponse;
import com.melselin.rentacar.entities.Car;
import com.melselin.rentacar.entities.RentalPeriod;
import com.melselin.rentacar.repositories.CarFilters;
import com.melselin.rentacar.repositories.CarRepository;
import com.melselin.rentacar.repositories.RentalRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CarService {

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;
    private final BrandService brandService;
    private final ColorService colorService;

    /** Every filter is optional. With two dates, only the cars that are free on all those days are listed. */
    @Transactional(readOnly = true)
    public PageResponse<CarResponse> search(
            Integer brandId, Integer colorId, LocalDate from, LocalDate to, int page, int size) {
        if ((from == null) != (to == null)) {
            throw new InvalidRequestException("Give both dates, or none.");
        }
        Specification<Car> filter = (car, query, cb) -> cb.conjunction();
        if (brandId != null) {
            filter = filter.and(CarFilters.hasBrand(brandId));
        }
        if (colorId != null) {
            filter = filter.and(CarFilters.hasColor(colorId));
        }
        if (from != null) {
            filter = filter.and(CarFilters.isFreeDuring(new RentalPeriod(from, to)));
        }
        Sort cheapestFirst = Sort.by("dailyPrice", "id");
        return PageResponse.of(carRepository.findAll(filter, PageRequest.of(page, size, cheapestFirst)),
                CarResponse::of);
    }

    @Transactional(readOnly = true)
    public CarResponse getById(int id) {
        return CarResponse.of(find(id));
    }

    @Transactional(readOnly = true)
    public List<BookedPeriodResponse> getBookedPeriods(int id) {
        find(id);
        return rentalRepository
                .findByCarIdAndCancelledFalseAndEndDateGreaterThanEqualOrderByStartDate(id, LocalDate.now())
                .stream().map(BookedPeriodResponse::of).toList();
    }

    public CarResponse add(CarRequest request) {
        if (carRepository.existsByLicencePlate(plate(request))) {
            throw plateTaken(request);
        }
        return CarResponse.of(carRepository.saveAndFlush(fill(new Car(), request)));
    }

    public CarResponse update(int id, CarRequest request) {
        Car car = find(id);
        // The car may keep its own plate. Only another car with the same plate is a problem.
        if (carRepository.existsByLicencePlateAndIdNot(plate(request), id)) {
            throw plateTaken(request);
        }
        return CarResponse.of(carRepository.saveAndFlush(fill(car, request)));
    }

    public void delete(int id) {
        carRepository.delete(find(id));
        carRepository.flush();
    }

    private Car fill(Car car, CarRequest request) {
        car.setBrand(brandService.find(request.brandId()));
        car.setColor(colorService.find(request.colorId()));
        car.setModel(request.model().strip());
        car.setLicencePlate(plate(request));
        car.setDailyPrice(request.dailyPrice());
        car.setDescription(request.description());
        return car;
    }

    private Car find(int id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("There is no car with the number " + id + "."));
    }

    private static String plate(CarRequest request) {
        return request.licencePlate().strip().toUpperCase(Locale.ROOT);
    }

    private static ConflictException plateTaken(CarRequest request) {
        return new ConflictException("Another car already has the plate " + plate(request) + ".");
    }
}
