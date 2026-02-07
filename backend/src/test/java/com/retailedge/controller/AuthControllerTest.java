package com.retailedge.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailedge.dto.request.LoginRequestDTO;
import com.retailedge.dto.request.RegisterRequestDTO;
import com.retailedge.dto.response.JwtResponseDTO;
import com.retailedge.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    public void testRegister_Success() throws Exception {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setName("Test User");
        request.setRole(Set.of("USER"));

        JwtResponseDTO response = new JwtResponseDTO("token", UUID.randomUUID(), "test@example.com", "Test User",
                List.of("ROLE_USER"));

        when(authService.registerUser(any(RegisterRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.token").value("token"));
    }

    @Test
    @WithMockUser
    public void testLogin_Success() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        JwtResponseDTO response = new JwtResponseDTO("token", UUID.randomUUID(), "test@example.com", "Test User",
                List.of("ROLE_USER"));

        when(authService.login(any(LoginRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.token").value("token"));
    }
}
