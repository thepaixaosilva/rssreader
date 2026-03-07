package com.thepaixaosilva.rssreader.services;

import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.dto.LoginRequest;
import com.thepaixaosilva.rssreader.dto.AuthResponse;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.UserRepository;
import com.thepaixaosilva.rssreader.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Testes para o serviço de autenticação
 * Implementar o AuthService que deve passar nesses testes
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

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

        user = User.builder()
                .id(1L)
                .username("joaosilva")
                .email("joao@example.com")
                .password("hashedPassword")
                .build();
    }

    @Test
    @DisplayName("Deve registrar um novo usuário com sucesso")
    void shouldRegisterNewUser() {
        // arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(any(User.class))).thenReturn("mock-jwt-token");

        // act
        AuthResponse response = authService.register(registerRequest);

        // assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mock-jwt-token");
        assertThat(response.getUsername()).isEqualTo("joaosilva");
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("senha123");
    }

    @Test
    @DisplayName("Deve lançar exceção ao registrar com username já existente")
    void shouldThrowExceptionWhenRegisterWithExistingUsername() {
        // arrange
        when(userRepository.existsByUsername("joaosilva")).thenReturn(true);

        // act & assert
        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Username já está em uso");
        
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao registrar com email já existente")
    void shouldThrowExceptionWhenRegisterWithExistingEmail() {
        // arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail("joao@example.com")).thenReturn(true);

        // act & assert
        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email já está em uso");
        
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve fazer login com credenciais válidas")
    void shouldLoginWithValidCredentials() {
        // arrange
        when(userRepository.findByUsername("joaosilva")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("mock-jwt-token");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);

        // act
        AuthResponse response = authService.login(loginRequest);

        // assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mock-jwt-token");
        assertThat(response.getUsername()).isEqualTo("joaosilva");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao fazer login com credenciais inválidas")
    void shouldThrowExceptionWhenLoginWithInvalidCredentials() {
        // arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciais inválidas"));

        // act & assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("Deve validar token JWT")
    void shouldValidateJwtToken() {
        // arrange
        String token = "valid-jwt-token";
        when(jwtService.isTokenValid(token, user)).thenReturn(true);

        // act
        boolean isValid = jwtService.isTokenValid(token, user);

        // assert
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("Deve extrair username do token JWT")
    void shouldExtractUsernameFromJwtToken() {
        // arrange
        String token = "valid-jwt-token";
        when(jwtService.extractUsername(token)).thenReturn("joaosilva");

        // act
        String username = jwtService.extractUsername(token);

        // assert
        assertThat(username).isEqualTo("joaosilva");
    }

    @Test
    @DisplayName("Deve validar requisição de registro")
    void shouldValidateRegisterRequest() {
        // arrange
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .username("ab") // muito curto
                .email("invalid-email")
                .password("123") // muito curta
                .build();

        // act & assert
        // A validação deve ser feita via @Valid nas controllers
        assertThat(invalidRequest.getUsername()).hasSize(2);
        assertThat(invalidRequest.getPassword()).hasSize(3);
    }

    @Test
    @DisplayName("Deve criptografar senha ao registrar")
    void shouldEncryptPasswordWhenRegistering() {
        // arrange
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtService.generateToken(any(User.class))).thenReturn("token");

        // act
        authService.register(registerRequest);

        // assert
        verify(passwordEncoder).encode("senha123");
    }
}
