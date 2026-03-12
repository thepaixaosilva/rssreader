package com.thepaixaosilva.rssreader.repositories;

import com.thepaixaosilva.rssreader.models.RssFeed;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes para o repositório RssFeedRepository
 * Implementar o repositório que deve passar nesses testes
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(com.thepaixaosilva.rssreader.config.SQLiteDatasource.class)
@ActiveProfiles("test")
@DisplayName("RssFeedRepository Tests")
class RssFeedRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RssFeedRepository rssFeedRepository;

    private User testUser;
    private RssFeed testFeed;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("joaosilva")
                .email("joao@example.com")
                .password("hashedPassword123")
                .build();
        entityManager.persistAndFlush(testUser);

        testFeed = RssFeed.builder()
                .title("TechCrunch")
                .url("https://techcrunch.com/feed/")
                .description("Latest technology news")
                .user(testUser)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Deve salvar um feed RSS")
    void shouldSaveRssFeed() {
        // act
        RssFeed savedFeed = rssFeedRepository.save(testFeed);

        // assert
        assertThat(savedFeed.getId()).isNotNull();
        assertThat(savedFeed.getTitle()).isEqualTo("TechCrunch");
        assertThat(savedFeed.getUrl()).isEqualTo("https://techcrunch.com/feed/");
    }

    @Test
    @DisplayName("Deve buscar feed por ID")
    void shouldFindFeedById() {
        // arrange
        RssFeed savedFeed = entityManager.persistAndFlush(testFeed);

        // act
        Optional<RssFeed> foundFeed = rssFeedRepository.findById(savedFeed.getId());

        // assert
        assertThat(foundFeed).isPresent();
        assertThat(foundFeed.get().getTitle()).isEqualTo("TechCrunch");
    }

    @Test
    @DisplayName("Deve buscar todos os feeds de um usuário")
    void shouldFindAllFeedsByUser() {
        // arrange
        RssFeed feed2 = RssFeed.builder()
                .title("Wired")
                .url("https://wired.com/feed/")
                .user(testUser)
                .active(true)
                .build();

        entityManager.persistAndFlush(testFeed);
        entityManager.persistAndFlush(feed2);

        // act
        List<RssFeed> feeds = rssFeedRepository.findByUser(testUser);

        // assert
        assertThat(feeds).hasSize(2);
        assertThat(feeds).extracting(RssFeed::getTitle)
                .containsExactlyInAnyOrder("TechCrunch", "Wired");
    }

    @Test
    @DisplayName("Deve buscar feeds por user ID")
    void shouldFindFeedsByUserId() {
        // arrange
        entityManager.persistAndFlush(testFeed);

        // act
        List<RssFeed> feeds = rssFeedRepository.findByUserId(testUser.getId());

        // assert
        assertThat(feeds).hasSize(1);
        assertThat(feeds.get(0).getTitle()).isEqualTo("TechCrunch");
    }

    @Test
    @DisplayName("Deve buscar apenas feeds ativos de um usuário")
    void shouldFindActiveFeedsByUser() {
        // arrange
        RssFeed inactiveFeed = RssFeed.builder()
                .title("Inactive Feed")
                .url("https://inactive.com/feed/")
                .user(testUser)
                .active(false)
                .build();

        entityManager.persistAndFlush(testFeed);
        entityManager.persistAndFlush(inactiveFeed);

        // act
        List<RssFeed> activeFeeds = rssFeedRepository.findByUserAndActiveTrue(testUser);

        // assert
        assertThat(activeFeeds).hasSize(1);
        assertThat(activeFeeds.get(0).getTitle()).isEqualTo("TechCrunch");
    }

    @Test
    @DisplayName("Deve buscar feed por URL e usuário")
    void shouldFindFeedByUrlAndUser() {
        // arrange
        entityManager.persistAndFlush(testFeed);

        // act
        Optional<RssFeed> foundFeed = rssFeedRepository.findByUrlAndUser(
                "https://techcrunch.com/feed/", testUser);

        // assert
        assertThat(foundFeed).isPresent();
        assertThat(foundFeed.get().getTitle()).isEqualTo("TechCrunch");
    }

    @Test
    @DisplayName("Deve verificar se usuário já possui um feed com URL específica")
    void shouldCheckIfUserHasFeedWithUrl() {
        // arrange
        entityManager.persistAndFlush(testFeed);

        // act
        boolean exists = rssFeedRepository.existsByUrlAndUser(
                "https://techcrunch.com/feed/", testUser);
        boolean notExists = rssFeedRepository.existsByUrlAndUser(
                "https://nonexistent.com/feed/", testUser);

        // assert
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Deve deletar feed por ID")
    void shouldDeleteFeedById() {
        // arrange
        RssFeed savedFeed = entityManager.persistAndFlush(testFeed);
        Long feedId = savedFeed.getId();

        // act
        rssFeedRepository.deleteById(feedId);
        entityManager.flush();

        // assert
        Optional<RssFeed> foundFeed = rssFeedRepository.findById(feedId);
        assertThat(foundFeed).isEmpty();
    }

    @Test
    @DisplayName("Deve atualizar feed")
    void shouldUpdateFeed() {
        // arrange
        RssFeed savedFeed = entityManager.persistAndFlush(testFeed);

        // act
        savedFeed.setTitle("Updated Title");
        savedFeed.setActive(false);
        RssFeed updatedFeed = rssFeedRepository.save(savedFeed);
        entityManager.flush();

        // assert
        assertThat(updatedFeed.getTitle()).isEqualTo("Updated Title");
        assertThat(updatedFeed.isActive()).isFalse();
    }

    @Test
    @DisplayName("Deve deletar todos os feeds de um usuário")
    void shouldDeleteAllFeedsByUser() {
        // arrange
        RssFeed feed2 = RssFeed.builder()
                .title("Wired")
                .url("https://wired.com/feed/")
                .user(testUser)
                .active(true)
                .build();

        entityManager.persistAndFlush(testFeed);
        entityManager.persistAndFlush(feed2);

        // act
        rssFeedRepository.deleteByUser(testUser);
        entityManager.flush();

        // assert
        List<RssFeed> remainingFeeds = rssFeedRepository.findByUser(testUser);
        assertThat(remainingFeeds).isEmpty();
    }

    @Test
    @DisplayName("Deve contar feeds de um usuário")
    void shouldCountFeedsByUser() {
        // arrange
        RssFeed feed2 = RssFeed.builder()
                .title("Wired")
                .url("https://wired.com/feed/")
                .user(testUser)
                .active(true)
                .build();

        entityManager.persistAndFlush(testFeed);
        entityManager.persistAndFlush(feed2);

        // act
        long count = rssFeedRepository.countByUser(testUser);

        // assert
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("Combinação de URL e User deve ser única")
    void shouldEnforceUniqueUrlPerUser() {
        // arrange
        entityManager.persistAndFlush(testFeed);

        RssFeed duplicateFeed = RssFeed.builder()
                .title("Duplicate")
                .url("https://techcrunch.com/feed/")
                .user(testUser)
                .active(true)
                .build();

        // act & assert
        try {
            rssFeedRepository.saveAndFlush(duplicateFeed);
            assertThat(false).isTrue(); // Não deveria chegar aqui
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("Usuários diferentes podem ter o mesmo feed URL")
    void differentUsersCanHaveSameFeedUrl() {
        // arrange
        User user2 = User.builder()
                .username("mariasantos")
                .email("maria@example.com")
                .password("hashedPassword456")
                .build();
        entityManager.persistAndFlush(user2);

        entityManager.persistAndFlush(testFeed);

        RssFeed sameFeedDifferentUser = RssFeed.builder()
                .title("TechCrunch")
                .url("https://techcrunch.com/feed/")
                .user(user2)
                .active(true)
                .build();

        // act
        RssFeed savedFeed = rssFeedRepository.save(sameFeedDifferentUser);

        // assert
        assertThat(savedFeed.getId()).isNotNull();
        assertThat(savedFeed.getUser()).isEqualTo(user2);
    }
}
