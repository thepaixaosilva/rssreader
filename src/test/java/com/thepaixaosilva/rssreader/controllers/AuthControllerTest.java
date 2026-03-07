package com.thepaixaosilva.rssreader.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepaixaosilva.rssreader.dto.AuthResponse;
import com.thepaixaosilva.rssreader.dto.LoginRequest;
import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.services.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private AuthResponse authResponse;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("senha123")
                .build();

        loginRequest = LoginRequest.builder()
                .username("joaosilva")
                .password("senha123")
                .build();

        authResponse = AuthResponse.builder()
                .token("mock-jwt-token")
                .username("joaosilva")
                .email("joao@example.com")
                .build();
    }

    @Test
    @DisplayName("POST /api/auth/register - Deve registrar novo usuário com sucesso")
    void shouldRegisterNewUser() throws Exception {
        // arrange
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        // act & assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.username").value("joaosilva"))
                .andExpect(jsonPath("$.email").value("joao@example.com"));
    }

    @Test
    @DisplayName("POST /api/auth/register - Deve retornar 400 quando username é inválido")
    void shouldReturn400WhenUsernameIsInvalid() throws Exception {
        // arrange
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .username("ab") // muito curto
                .email("joao@example.com")
                .password("senha123")
                .build();

        // act & assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/register - Deve retornar 400 quando email é inválido")
    void shouldReturn400WhenEmailIsInvalid() throws Exception {
        // arrange
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("email-invalido")
                .password("senha123")
                .build();

        // act & assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/register - Deve retornar 400 quando senha é muito curta")
    void shouldReturn400WhenPasswordIsTooShort() throws Exception {
        // arrange
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("123")
                .build();

        // act & assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/register - Deve retornar 409 quando username já existe")
    void shouldReturn409WhenUsernameAlreadyExists() throws Exception {
        // arrange
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new IllegalArgumentException("Username já está em uso"));

        // act & assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /api/auth/login - Deve fazer login com sucesso")
    void shouldLoginSuccessfully() throws Exception {
        // arrange
        when(authService.login(any(LoginRequest.class))).thenReturn(authResponse);

        // act & assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.username").value("joaosilva"));
    }

    @Test
    @DisplayName("POST /api/auth/login - Deve retornar 401 quando credenciais são inválidas")
    void shouldReturn401WhenCredentialsAreInvalid() throws Exception {
        // arrange
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Credenciais inválidas"));

        // act & assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/auth/login - Deve retornar 400 quando username está vazio")
    void shouldReturn400WhenUsernameIsEmpty() throws Exception {
        // arrange
        LoginRequest invalidRequest = LoginRequest.builder()
                .username("")
                .password("senha123")
                .build();

        // act & assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/auth/login - Deve retornar 400 quando password está vazio")
    void shouldReturn400WhenPasswordIsEmpty() throws Exception {
        // arrange
        LoginRequest invalidRequest = LoginRequest.builder()
                .username("joaosilva")
                .password("")
                .build();

        // act & assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
