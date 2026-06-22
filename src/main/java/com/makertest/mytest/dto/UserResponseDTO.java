package com.makertest.mytest.dto;

import com.makertest.mytest.models.enums.Role;

public record UserResponseDTO(
        Long id,
        String email,
        Role role
) {}
