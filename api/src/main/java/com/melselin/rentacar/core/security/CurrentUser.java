package com.melselin.rentacar.core.security;

import com.melselin.rentacar.entities.Role;

/** The signed-in customer, as the controllers see it. */
public record CurrentUser(int id, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
