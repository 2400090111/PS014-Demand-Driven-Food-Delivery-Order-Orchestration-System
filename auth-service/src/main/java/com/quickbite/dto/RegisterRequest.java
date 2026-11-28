package com.quickbite.dto;

import com.quickbite.entity.Role;

public record RegisterRequest(
        String name,
        String email,
        String password,
        String phone,
        Role role
) {}
