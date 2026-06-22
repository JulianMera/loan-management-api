package com.makertest.mytest.services;

import com.makertest.mytest.dto.AuthResponseDTO;
import com.makertest.mytest.dto.LoginRequestDTO;
import com.makertest.mytest.dto.RegisterRequestDTO;

public interface AuthService {
    AuthResponseDTO register(RegisterRequestDTO request);
    AuthResponseDTO login(LoginRequestDTO request);
}
