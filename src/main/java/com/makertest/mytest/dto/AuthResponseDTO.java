package com.makertest.mytest.dto;

import com.makertest.mytest.models.enums.Role;

public record AuthResponseDTO(
        String token,
        String email,
        Role role
) {}
