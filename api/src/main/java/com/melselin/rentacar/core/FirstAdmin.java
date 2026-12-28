package com.melselin.rentacar.core;

import com.melselin.rentacar.entities.Customer;
import com.melselin.rentacar.entities.Role;
import com.melselin.rentacar.repositories.CustomerRepository;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Registering only ever creates normal accounts, so the first admin comes from the environment. */
@Component
public class FirstAdmin implements ApplicationRunner {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public FirstAdmin(CustomerRepository customerRepository, PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String email, @Value("${app.admin.password}") String password) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank() || customerRepository.existsByRole(Role.ADMIN)
                || customerRepository.existsByEmail(email)) {
            return;
        }
        Customer admin = new Customer();
        admin.setFirstName("First");
        admin.setLastName("Admin");
        admin.setBirthDate(LocalDate.of(1990, 1, 1));
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        customerRepository.save(admin);
    }
}
