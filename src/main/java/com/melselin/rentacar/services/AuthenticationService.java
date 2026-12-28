package com.melselin.rentacar.services;

import com.melselin.rentacar.core.errors.ConflictException;
import com.melselin.rentacar.core.errors.InvalidRequestException;
import com.melselin.rentacar.core.security.JwtService;
import com.melselin.rentacar.dtos.LoginRequest;
import com.melselin.rentacar.dtos.RegisterRequest;
import com.melselin.rentacar.dtos.TokenResponse;
import com.melselin.rentacar.entities.Customer;
import com.melselin.rentacar.entities.Role;
import com.melselin.rentacar.repositories.CustomerRepository;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationService {

    private static final int MINIMUM_AGE = 18;

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public TokenResponse register(RegisterRequest request) {
        if (request.birthDate().plusYears(MINIMUM_AGE).isAfter(LocalDate.now())) {
            throw new InvalidRequestException("You must be at least " + MINIMUM_AGE + " to rent a car.");
        }
        String email = normalise(request.email());
        if (customerRepository.existsByEmail(email)) {
            throw new ConflictException("There is already an account with this e-mail address.");
        }
        Customer customer = new Customer();
        customer.setFirstName(request.firstName().strip());
        customer.setLastName(request.lastName().strip());
        customer.setBirthDate(request.birthDate());
        customer.setAddress(request.address());
        customer.setEmail(email);
        customer.setPasswordHash(passwordEncoder.encode(request.password()));
        customer.setRole(Role.USER);
        return tokenFor(customerRepository.saveAndFlush(customer));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        // The same answer for a wrong address and a wrong password, so nobody can fish for accounts here.
        return customerRepository.findByEmail(normalise(request.email()))
                .filter(customer -> passwordEncoder.matches(request.password(), customer.getPasswordHash()))
                .map(this::tokenFor)
                .orElseThrow(() -> new BadCredentialsException("Wrong e-mail address or password."));
    }

    private TokenResponse tokenFor(Customer customer) {
        return new TokenResponse(jwtService.createToken(customer.getId()));
    }

    private static String normalise(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
