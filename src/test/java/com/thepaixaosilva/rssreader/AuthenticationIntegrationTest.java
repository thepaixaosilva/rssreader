package com.thepaixaosilva.rssreader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepaixaosilva.rssreader.dto.LoginRequest;
import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.dto.AuthResponse;
import com.thepaixaosilva.rssreader.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Authentication Integration Tests")
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve completar fluxo de registro e login com sucesso")
    void shouldCompleteRegistrationAndLoginFlow() throws Exception {
        // arrange
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("senha123")
                .build();

        // act 1: Registrar usuário
        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("joaosilva"))
                .andReturn();

        AuthResponse registerResponse = objectMapper.readValue(
                registerResult.getResponse().getContentAsString(),
                AuthResponse.class);

        assertThat(registerResponse.getToken()).isNotEmpty();

        // act 2: Fazer login com as mesmas credenciais
        LoginRequest loginRequest = LoginRequest.builder()
                .username("joaosilva")
                .password("senha123")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("joaosilva"))
                .andReturn();

        AuthResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                AuthResponse.class);

        // assert
        assertThat(loginResponse.getToken()).isNotEmpty();
        assertThat(userRepository.findByUsername("joaosilva")).isPresent();
    }

    @Test
    @DisplayName("Não deve permitir registro com username duplicado")
    void shouldNotAllowDuplicateUsername() throws Exception {
        // arrange
        RegisterRequest firstRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("senha123")
                .build();

        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("outro@example.com")
                .password("senha456")
                .build();

        // act: Primeiro registro
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        // act: Segundo registro com mesmo username
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Não deve permitir registro com email duplicado")
    void shouldNotAllowDuplicateEmail() throws Exception {
        // arrange
        RegisterRequest firstRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("senha123")
                .build();

        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .username("maria")
                .email("joao@example.com")
                .password("senha456")
                .build();

        // act: Primeiro registro
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated());

        // act: Segundo registro com mesmo email
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Não deve permitir login com senha incorreta")
    void shouldNotAllowLoginWithIncorrectPassword() throws Exception {
        // arrange: Registrar usuário
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("senha123")
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // act: Tentar login com senha incorreta
        LoginRequest loginRequest = LoginRequest.builder()
                .username("joaosilva")
                .password("senhaerrada")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Deve validar campos obrigatórios no registro")
    void shouldValidateRequiredFieldsInRegistration() throws Exception {
        // arrange
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .username("ab") // muito curto
                .email("invalid-email")
                .password("123") // muito curta
                .build();

        // act & assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
