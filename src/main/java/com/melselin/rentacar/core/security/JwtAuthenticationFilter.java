package com.melselin.rentacar.core.security;

import com.melselin.rentacar.entities.Customer;
import com.melselin.rentacar.repositories.CustomerRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Reads "Authorization: Bearer ..." and tells Spring who is calling. */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final CustomerRepository customerRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            // The customer is read again every time, so a deleted account stops working at once.
            jwtService.readCustomerId(header.substring(PREFIX.length()))
                    .flatMap(customerRepository::findById)
                    .ifPresent(this::signIn);
        }
        // Always pass the request on. Whether it may continue is decided in SecurityConfig.
        chain.doFilter(request, response);
    }

    private void signIn(Customer customer) {
        var user = new CurrentUser(customer.getId(), customer.getRole());
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + customer.getRole()));
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, authorities));
    }
}
