package com.retailedge.service;

import com.retailedge.dto.request.LoginRequestDTO;
import com.retailedge.dto.request.RegisterRequestDTO;
import com.retailedge.dto.response.JwtResponseDTO;

public interface AuthService {
    JwtResponseDTO registerUser(RegisterRequestDTO registerRequest);

    JwtResponseDTO login(LoginRequestDTO loginRequest);
}
