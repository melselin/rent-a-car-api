package com.melselin.rentacar.services;

import com.melselin.rentacar.core.errors.ConflictException;
import com.melselin.rentacar.core.errors.NotFoundException;
import com.melselin.rentacar.core.security.CurrentUser;
import com.melselin.rentacar.dtos.PageResponse;
import com.melselin.rentacar.dtos.RentalRequest;
import com.melselin.rentacar.dtos.RentalResponse;
import com.melselin.rentacar.entities.Car;
import com.melselin.rentacar.entities.Rental;
import com.melselin.rentacar.entities.RentalPeriod;
import com.melselin.rentacar.repositories.CarRepository;
import com.melselin.rentacar.repositories.CustomerRepository;
import com.melselin.rentacar.repositories.RentalRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeService employeeService;

    /**
     * Books a car. The car's row is locked first, so when two people want the same days,
     * the second one waits, looks again, and gets a clear "already taken".
     */
    public RentalResponse book(CurrentUser user, RentalRequest request) {
        RentalPeriod period = new RentalPeriod(request.startDate(), request.endDate());
        Car car = carRepository.findByIdForBooking(request.carId())
                .orElseThrow(() -> new NotFoundException("There is no car with the number " + request.carId() + "."));
        if (rentalRepository.isTaken(car.getId(), period.start(), period.end())) {
            throw new ConflictException("This car is already taken on some of these days.");
        }
        Rental rental = new Rental(car, customerRepository.getReferenceById(user.id()), period);
        return RentalResponse.of(rentalRepository.saveAndFlush(rental));
    }

    /** An admin sees every rental, a customer only their own. */
    @Transactional(readOnly = true)
    public PageResponse<RentalResponse> getAll(CurrentUser user, int page, int size) {
        var newestFirst = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startDate", "id"));
        var rentals = user.isAdmin()
                ? rentalRepository.findAll(newestFirst)
                : rentalRepository.findByCustomerId(user.id(), newestFirst);
        return PageResponse.of(rentals, RentalResponse::of);
    }

    @Transactional(readOnly = true)
    public RentalResponse getById(CurrentUser user, int id) {
        return RentalResponse.of(find(user, id));
    }

    /** The rental stays in the history, but its days are free again. */
    public void cancel(CurrentUser user, int id) {
        Rental rental = find(user, id);
        if (!rental.getStartDate().isAfter(LocalDate.now())) {
            throw new ConflictException("A rental can only be cancelled before its first day.");
        }
        rental.cancel();
    }

    public RentalResponse setEmployee(CurrentUser user, int id, int employeeId) {
        Rental rental = find(user, id);
        rental.setEmployee(employeeService.find(employeeId));
        return RentalResponse.of(rental);
    }

    /** Someone else's rental answers "not found", so its existence stays private too. */
    private Rental find(CurrentUser user, int id) {
        return rentalRepository.findById(id)
                .filter(rental -> user.isAdmin() || rental.getCustomer().getId() == user.id())
                .orElseThrow(() -> new NotFoundException("There is no rental with the number " + id + "."));
    }
}
