package com.thepaixaosilva.rssreader.services;

import com.thepaixaosilva.rssreader.dto.UserResponse;
import com.thepaixaosilva.rssreader.dto.UpdateUserRequest;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Testes para o serviço de usuário
 * Implementar o UserService que deve passar nesses testes
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("joaosilva")
                .email("joao@example.com")
                .password("hashedPassword")
                .build();
    }

    @Test
    @DisplayName("Deve buscar usuário por ID")
    void shouldFindUserById() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // act
        User foundUser = userService.findById(1L);

        // assert
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getId()).isEqualTo(1L);
        assertThat(foundUser.getUsername()).isEqualTo("joaosilva");
    }

    @Test
    @DisplayName("Deve lançar exceção quando usuário não for encontrado")
    void shouldThrowExceptionWhenUserNotFound() {
        // arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // act & assert
        assertThatThrownBy(() -> userService.findById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Usuário não encontrado");
    }

    @Test
    @DisplayName("Deve buscar usuário por username")
    void shouldFindUserByUsername() {
        // arrange
        when(userRepository.findByUsername("joaosilva")).thenReturn(Optional.of(user));

        // act
        User foundUser = userService.findByUsername("joaosilva");

        // assert
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getUsername()).isEqualTo("joaosilva");
    }

    @Test
    @DisplayName("Deve obter perfil do usuário")
    void shouldGetUserProfile() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // act
        UserResponse response = userService.getUserProfile(1L);

        // assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("joaosilva");
        assertThat(response.getEmail()).isEqualTo("joao@example.com");
    }

    @Test
    @DisplayName("Deve atualizar email do usuário")
    void shouldUpdateUserEmail() {
        // arrange
        UpdateUserRequest request = UpdateUserRequest.builder()
                .email("novoemail@example.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("novoemail@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        // act
        UserResponse response = userService.updateUser(1L, request);

        // assert
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar para email já existente")
    void shouldThrowExceptionWhenUpdatingToExistingEmail() {
        // arrange
        UpdateUserRequest request = UpdateUserRequest.builder()
                .email("existente@example.com")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("existente@example.com")).thenReturn(true);
        
        User existingUser = User.builder().id(2L).email("existente@example.com").build();
        when(userRepository.findByEmail("existente@example.com")).thenReturn(Optional.of(existingUser));

        // act & assert
        assertThatThrownBy(() -> userService.updateUser(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email já está em uso");
    }

    @Test
    @DisplayName("Deve atualizar senha do usuário")
    void shouldUpdateUserPassword() {
        // arrange
        UpdateUserRequest request = UpdateUserRequest.builder()
                .currentPassword("senha123")
                .newPassword("novasenha123")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha123", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("novasenha123")).thenReturn("newHashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // act
        userService.updatePassword(1L, request);

        // assert
        verify(passwordEncoder).encode("novasenha123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar senha com senha atual incorreta")
    void shouldThrowExceptionWhenCurrentPasswordIsIncorrect() {
        // arrange
        UpdateUserRequest request = UpdateUserRequest.builder()
                .currentPassword("senhaerrada")
                .newPassword("novasenha123")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senhaerrada", "hashedPassword")).thenReturn(false);

        // act & assert
        assertThatThrownBy(() -> userService.updatePassword(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Senha atual incorreta");
        
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve deletar usuário")
    void shouldDeleteUser() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        // act
        userService.deleteUser(1L);

        // assert
        verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("Deve verificar se username existe")
    void shouldCheckIfUsernameExists() {
        // arrange
        when(userRepository.existsByUsername("joaosilva")).thenReturn(true);

        // act
        boolean exists = userService.usernameExists("joaosilva");

        // assert
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Deve verificar se email existe")
    void shouldCheckIfEmailExists() {
        // arrange
        when(userRepository.existsByEmail("joao@example.com")).thenReturn(true);

        // act
        boolean exists = userService.emailExists("joao@example.com");

        // assert
        assertThat(exists).isTrue();
    }
}
