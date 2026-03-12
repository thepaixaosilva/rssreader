package com.thepaixaosilva.rssreader.repositories;

import com.thepaixaosilva.rssreader.models.FeedItem;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes para o repositório FeedItemRepository
 * Implementar o repositório que deve passar nesses testes
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(com.thepaixaosilva.rssreader.config.SQLiteDatasource.class)
@ActiveProfiles("test")
@DisplayName("FeedItemRepository Tests")
class FeedItemRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FeedItemRepository feedItemRepository;

    private User testUser;
    private RssFeed testFeed;
    private FeedItem testItem;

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
                .user(testUser)
                .active(true)
                .build();
        entityManager.persistAndFlush(testFeed);

        testItem = FeedItem.builder()
                .title("New AI Breakthrough")
                .link("https://techcrunch.com/article1")
                .description("Amazing AI news")
                .author("John Doe")
                .feed(testFeed)
                .publishedAt(LocalDateTime.now().minusDays(1))
                .guid("article1-guid")
                .read(false)
                .favorite(false)
                .build();
    }

    @Test
    @DisplayName("Deve salvar um item de feed")
    void shouldSaveFeedItem() {
        // act
        FeedItem savedItem = feedItemRepository.save(testItem);

        // assert
        assertThat(savedItem.getId()).isNotNull();
        assertThat(savedItem.getTitle()).isEqualTo("New AI Breakthrough");
        assertThat(savedItem.getLink()).isEqualTo("https://techcrunch.com/article1");
    }

    @Test
    @DisplayName("Deve buscar item por ID")
    void shouldFindItemById() {
        // arrange
        FeedItem savedItem = entityManager.persistAndFlush(testItem);

        // act
        Optional<FeedItem> foundItem = feedItemRepository.findById(savedItem.getId());

        // assert
        assertThat(foundItem).isPresent();
        assertThat(foundItem.get().getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve buscar todos os itens de um feed")
    void shouldFindAllItemsByFeed() {
        // arrange
        FeedItem item2 = FeedItem.builder()
                .title("Another Article")
                .link("https://techcrunch.com/article2")
                .feed(testFeed)
                .guid("article2-guid")
                .build();

        entityManager.persistAndFlush(testItem);
        entityManager.persistAndFlush(item2);

        // act
        List<FeedItem> items = feedItemRepository.findByFeed(testFeed);

        // assert
        assertThat(items).hasSize(2);
    }

    @Test
    @DisplayName("Deve buscar itens por feed ID")
    void shouldFindItemsByFeedId() {
        // arrange
        entityManager.persistAndFlush(testItem);

        // act
        List<FeedItem> items = feedItemRepository.findByFeedId(testFeed.getId());

        // assert
        assertThat(items).hasSize(1);
        assertThat(items.get(0).getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve buscar itens não lidos de um feed")
    void shouldFindUnreadItemsByFeed() {
        // arrange
        FeedItem readItem = FeedItem.builder()
                .title("Read Article")
                .link("https://techcrunch.com/article2")
                .feed(testFeed)
                .read(true)
                .guid("article2-guid")
                .build();

        entityManager.persistAndFlush(testItem);
        entityManager.persistAndFlush(readItem);

        // act
        List<FeedItem> unreadItems = feedItemRepository.findByFeedAndReadFalse(testFeed);

        // assert
        assertThat(unreadItems).hasSize(1);
        assertThat(unreadItems.get(0).getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve buscar itens favoritos de um feed")
    void shouldFindFavoriteItemsByFeed() {
        // arrange
        testItem.setFavorite(true);
        entityManager.persistAndFlush(testItem);

        FeedItem nonFavorite = FeedItem.builder()
                .title("Non-favorite Article")
                .link("https://techcrunch.com/article2")
                .feed(testFeed)
                .favorite(false)
                .guid("article2-guid")
                .build();
        entityManager.persistAndFlush(nonFavorite);

        // act
        List<FeedItem> favoriteItems = feedItemRepository.findByFeedAndFavoriteTrue(testFeed);

        // assert
        assertThat(favoriteItems).hasSize(1);
        assertThat(favoriteItems.get(0).getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve buscar itens por GUID e Feed")
    void shouldFindItemByGuidAndFeed() {
        // arrange
        entityManager.persistAndFlush(testItem);

        // act
        Optional<FeedItem> foundItem = feedItemRepository.findByGuidAndFeed(
                "article1-guid", testFeed);

        // assert
        assertThat(foundItem).isPresent();
        assertThat(foundItem.get().getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve verificar se item com GUID já existe no feed")
    void shouldCheckIfItemExistsByGuidAndFeed() {
        // arrange
        entityManager.persistAndFlush(testItem);

        // act
        boolean exists = feedItemRepository.existsByGuidAndFeed("article1-guid", testFeed);
        boolean notExists = feedItemRepository.existsByGuidAndFeed("nonexistent-guid", testFeed);

        // assert
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Deve buscar itens publicados após uma data específica")
    void shouldFindItemsPublishedAfterDate() {
        // arrange
        LocalDateTime threshold = LocalDateTime.now().minusDays(2);

        FeedItem oldItem = FeedItem.builder()
                .title("Old Article")
                .link("https://techcrunch.com/old-article")
                .feed(testFeed)
                .publishedAt(LocalDateTime.now().minusDays(3))
                .guid("old-article-guid")
                .build();

        entityManager.persistAndFlush(testItem);
        entityManager.persistAndFlush(oldItem);

        // act
        List<FeedItem> recentItems = feedItemRepository
                .findByFeedAndPublishedAtAfter(testFeed, threshold);

        // assert
        assertThat(recentItems).hasSize(1);
        assertThat(recentItems.get(0).getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve buscar itens com paginação")
    void shouldFindItemsWithPagination() {
        // arrange
        for (int i = 0; i < 10; i++) {
            FeedItem item = FeedItem.builder()
                    .title("Article " + i)
                    .link("https://techcrunch.com/article" + i)
                    .feed(testFeed)
                    .guid("article" + i + "-guid")
                    .build();
            entityManager.persist(item);
        }
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 5);

        // act
        Page<FeedItem> page = feedItemRepository.findByFeed(testFeed, pageable);

        // assert
        assertThat(page.getContent()).hasSize(5);
        assertThat(page.getTotalElements()).isEqualTo(10);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("Deve buscar todos os itens não lidos de um usuário")
    void shouldFindAllUnreadItemsByUser() {
        // arrange
        entityManager.persistAndFlush(testItem);

        // act
        List<FeedItem> unreadItems = feedItemRepository
                .findByFeedUserAndReadFalse(testUser);

        // assert
        assertThat(unreadItems).hasSize(1);
        assertThat(unreadItems.get(0).getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve buscar todos os itens favoritos de um usuário")
    void shouldFindAllFavoriteItemsByUser() {
        // arrange
        testItem.setFavorite(true);
        entityManager.persistAndFlush(testItem);

        // act
        List<FeedItem> favoriteItems = feedItemRepository
                .findByFeedUserAndFavoriteTrue(testUser);

        // assert
        assertThat(favoriteItems).hasSize(1);
        assertThat(favoriteItems.get(0).getTitle()).isEqualTo("New AI Breakthrough");
    }

    @Test
    @DisplayName("Deve deletar item por ID")
    void shouldDeleteItemById() {
        // arrange
        FeedItem savedItem = entityManager.persistAndFlush(testItem);
        Long itemId = savedItem.getId();

        // act
        feedItemRepository.deleteById(itemId);
        entityManager.flush();

        // assert
        Optional<FeedItem> foundItem = feedItemRepository.findById(itemId);
        assertThat(foundItem).isEmpty();
    }

    @Test
    @DisplayName("Deve deletar todos os itens de um feed")
    void shouldDeleteAllItemsByFeed() {
        // arrange
        FeedItem item2 = FeedItem.builder()
                .title("Article 2")
                .link("https://techcrunch.com/article2")
                .feed(testFeed)
                .guid("article2-guid")
                .build();

        entityManager.persistAndFlush(testItem);
        entityManager.persistAndFlush(item2);

        // act
        feedItemRepository.deleteByFeed(testFeed);
        entityManager.flush();

        // assert
        List<FeedItem> remainingItems = feedItemRepository.findByFeed(testFeed);
        assertThat(remainingItems).isEmpty();
    }

    @Test
    @DisplayName("Deve contar itens não lidos de um feed")
    void shouldCountUnreadItemsByFeed() {
        // arrange
        FeedItem readItem = FeedItem.builder()
                .title("Read Article")
                .link("https://techcrunch.com/article2")
                .feed(testFeed)
                .read(true)
                .guid("article2-guid")
                .build();

        entityManager.persistAndFlush(testItem);
        entityManager.persistAndFlush(readItem);

        // act
        long count = feedItemRepository.countByFeedAndReadFalse(testFeed);

        // assert
        assertThat(count).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve marcar todos os itens do feed como lidos")
    void shouldMarkAllItemsAsRead() {
        // arrange
        FeedItem item2 = FeedItem.builder()
                .title("Article 2")
                .link("https://techcrunch.com/article2")
                .feed(testFeed)
                .read(false)
                .guid("article2-guid")
                .build();

        entityManager.persistAndFlush(testItem);
        entityManager.persistAndFlush(item2);

        // act
        int updatedCount = feedItemRepository.markAllAsReadByFeed(testFeed.getId());
        entityManager.flush();
        entityManager.clear();

        // assert
        List<FeedItem> allItems = feedItemRepository.findByFeed(testFeed);
        assertThat(updatedCount).isEqualTo(2);
        assertThat(allItems).allMatch(FeedItem::isRead);
    }
}
