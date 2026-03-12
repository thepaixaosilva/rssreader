package com.thepaixaosilva.rssreader.repositories;

import com.thepaixaosilva.rssreader.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(com.thepaixaosilva.rssreader.config.SQLiteDatasource.class)
@ActiveProfiles("test")
@DisplayName("UserRepository Tests")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("hashedPassword123")
                .build();
    }

    @Test
    @DisplayName("Deve salvar um usuário")
    void shouldSaveUser() {
        // act
        User savedUser = userRepository.save(testUser);

        // assert
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("joaosilva");
        assertThat(savedUser.getEmail()).isEqualTo("joao@example.com");
    }

    @Test
    @DisplayName("Deve buscar usuário por ID")
    void shouldFindUserById() {
        // arrange
        User savedUser = entityManager.persistAndFlush(testUser);

        // act
        Optional<User> foundUser = userRepository.findById(savedUser.getId());

        // assert
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("joaosilva");
    }

    @Test
    @DisplayName("Deve buscar usuário por username")
    void shouldFindUserByUsername() {
        // arrange
        entityManager.persistAndFlush(testUser);

        // act
        Optional<User> foundUser = userRepository.findByUsername("joaosilva");

        // assert
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("joao@example.com");
    }

    @Test
    @DisplayName("Deve buscar usuário por email")
    void shouldFindUserByEmail() {
        // arrange
        entityManager.persistAndFlush(testUser);

        // act
        Optional<User> foundUser = userRepository.findByEmail("joao@example.com");

        // assert
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getUsername()).isEqualTo("joaosilva");
    }

    @Test
    @DisplayName("Deve verificar se username existe")
    void shouldCheckIfUsernameExists() {
        // arrange
        entityManager.persistAndFlush(testUser);

        // act
        boolean exists = userRepository.existsByUsername("joaosilva");
        boolean notExists = userRepository.existsByUsername("mariasantos");

        // assert
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Deve verificar se email existe")
    void shouldCheckIfEmailExists() {
        // arrange
        entityManager.persistAndFlush(testUser);

        // act
        boolean exists = userRepository.existsByEmail("joao@example.com");
        boolean notExists = userRepository.existsByEmail("maria@example.com");

        // assert
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Deve deletar usuário por ID")
    void shouldDeleteUserById() {
        // arrange
        User savedUser = entityManager.persistAndFlush(testUser);
        Long userId = savedUser.getId();

        // act
        userRepository.deleteById(userId);
        entityManager.flush();

        // assert
        Optional<User> foundUser = userRepository.findById(userId);
        assertThat(foundUser).isEmpty();
    }

    @Test
    @DisplayName("Deve atualizar usuário")
    void shouldUpdateUser() {
        // arrange
        User savedUser = entityManager.persistAndFlush(testUser);

        // act
        savedUser.setEmail("novoemail@example.com");
        User updatedUser = userRepository.save(savedUser);
        entityManager.flush();

        // assert
        assertThat(updatedUser.getEmail()).isEqualTo("novoemail@example.com");
    }

    @Test
    @DisplayName("Deve listar todos os usuários")
    void shouldListAllUsers() {
        // arrange
        User user2 = User.builder()
                .username("mariasantos")
                .email("maria@example.com")
                .password("hashedPassword456")
                .build();

        entityManager.persistAndFlush(testUser);
        entityManager.persistAndFlush(user2);

        // act
        var users = userRepository.findAll();

        // assert
        assertThat(users).hasSize(2);
    }

    @Test
    @DisplayName("Username deve ser único - deve lançar exceção ao salvar username duplicado")
    void shouldThrowExceptionWhenSavingDuplicateUsername() {
        // arrange
        entityManager.persistAndFlush(testUser);

        User duplicateUser = User.builder()
                .username("joaosilva")
                .email("outro@example.com")
                .password("hashedPassword789")
                .build();

        // act & assert
        try {
            userRepository.saveAndFlush(duplicateUser);
            assertThat(false).isTrue(); // Não deveria chegar aqui
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("Email deve ser único - deve lançar exceção ao salvar email duplicado")
    void shouldThrowExceptionWhenSavingDuplicateEmail() {
        // arrange
        entityManager.persistAndFlush(testUser);

        User duplicateUser = User.builder()
                .username("outrousuario")
                .email("joao@example.com")
                .password("hashedPassword789")
                .build();

        // act & assert
        try {
            userRepository.saveAndFlush(duplicateUser);
            assertThat(false).isTrue(); // Não deveria chegar aqui
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }
}
