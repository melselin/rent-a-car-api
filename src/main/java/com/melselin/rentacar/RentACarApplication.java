package com.melselin.rentacar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Customers sign in with a token, so Spring's own default user is not needed.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class RentACarApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentACarApplication.class, args);
    }
}
