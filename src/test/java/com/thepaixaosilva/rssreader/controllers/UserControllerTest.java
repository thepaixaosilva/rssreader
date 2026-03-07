package com.thepaixaosilva.rssreader.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepaixaosilva.rssreader.dto.UpdateUserRequest;
import com.thepaixaosilva.rssreader.dto.UserResponse;
import com.thepaixaosilva.rssreader.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("UserController Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponse userResponse;
    private UpdateUserRequest updateRequest;

    @BeforeEach
    void setUp() {
        userResponse = UserResponse.builder()
                .id(1L)
                .username("joaosilva")
                .email("joao@example.com")
                .createdAt(LocalDateTime.now())
                .build();

        updateRequest = UpdateUserRequest.builder()
                .email("novoemail@example.com")
                .build();
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/users/me - Deve retornar perfil do usuário autenticado")
    void shouldGetAuthenticatedUserProfile() throws Exception {
        // arrange
        when(userService.getUserProfile(anyLong()))
                .thenReturn(userResponse);

        // act & assert
        mockMvc.perform(get("/api/users/me")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("joaosilva"))
                .andExpect(jsonPath("$.email").value("joao@example.com"));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PUT /api/users/me - Deve atualizar perfil do usuário")
    void shouldUpdateUserProfile() throws Exception {
        // arrange
        UserResponse updatedResponse = UserResponse.builder()
                .id(1L)
                .username("joaosilva")
                .email("novoemail@example.com")
                .createdAt(LocalDateTime.now())
                .build();

        when(userService.updateUser(anyLong(), any(UpdateUserRequest.class)))
                .thenReturn(updatedResponse);

        // act & assert
        mockMvc.perform(put("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest))
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("novoemail@example.com"));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PUT /api/users/me - Deve retornar 400 quando email é inválido")
    void shouldReturn400WhenEmailIsInvalid() throws Exception {
        // arrange
        UpdateUserRequest invalidRequest = UpdateUserRequest.builder()
                .email("email-invalido")
                .build();

        // act & assert
        mockMvc.perform(put("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PUT /api/users/me - Deve retornar 409 quando email já está em uso")
    void shouldReturn409WhenEmailInUse() throws Exception {
        // arrange
        when(userService.updateUser(anyLong(), any(UpdateUserRequest.class)))
                .thenThrow(new IllegalArgumentException("Email já está em uso"));

        // act & assert
        mockMvc.perform(put("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest))
                        .requestAttr("userId", 1L))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PUT /api/users/me/password - Deve atualizar senha do usuário")
    void shouldUpdateUserPassword() throws Exception {
        // arrange
        UpdateUserRequest passwordRequest = UpdateUserRequest.builder()
                .currentPassword("senha123")
                .newPassword("novasenha123")
                .build();

        doNothing().when(userService).updatePassword(anyLong(), any(UpdateUserRequest.class));

        // act & assert
        mockMvc.perform(put("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordRequest))
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PUT /api/users/me/password - Deve retornar 400 quando senha atual está incorreta")
    void shouldReturn400WhenCurrentPasswordIncorrect() throws Exception {
        // arrange
        UpdateUserRequest passwordRequest = UpdateUserRequest.builder()
                .currentPassword("senhaerrada")
                .newPassword("novasenha123")
                .build();

        when(userService.updatePassword(anyLong(), any(UpdateUserRequest.class)))
                .thenThrow(new IllegalArgumentException("Senha atual incorreta"));

        // act & assert
        mockMvc.perform(put("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordRequest))
                        .requestAttr("userId", 1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PUT /api/users/me/password - Deve retornar 400 quando nova senha é muito curta")
    void shouldReturn400WhenNewPasswordTooShort() throws Exception {
        // arrange
        UpdateUserRequest passwordRequest = UpdateUserRequest.builder()
                .currentPassword("senha123")
                .newPassword("123")
                .build();

        // act & assert
        mockMvc.perform(put("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passwordRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("DELETE /api/users/me - Deve deletar conta do usuário")
    void shouldDeleteUserAccount() throws Exception {
        // arrange
        doNothing().when(userService).deleteUser(anyLong());

        // act & assert
        mockMvc.perform(delete("/api/users/me")
                        .requestAttr("userId", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/users/me - Deve retornar 401 quando não autenticado")
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        // act & assert
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/users/check-username/{username} - Deve verificar disponibilidade de username")
    void shouldCheckUsernameAvailability() throws Exception {
        // arrange
        when(userService.usernameExists(anyString())).thenReturn(false);

        // act & assert
        mockMvc.perform(get("/api/users/check-username/novousuario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/users/check-email/{email} - Deve verificar disponibilidade de email")
    void shouldCheckEmailAvailability() throws Exception {
        // arrange
        when(userService.emailExists(anyString())).thenReturn(false);

        // act & assert
        mockMvc.perform(get("/api/users/check-email/novo@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }
}
