package com.thepaixaosilva.rssreader.services;

import com.thepaixaosilva.rssreader.dto.FeedItemResponse;
import com.thepaixaosilva.rssreader.models.FeedItem;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.FeedItemRepository;
import com.thepaixaosilva.rssreader.repositories.RssFeedRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes para o serviço de itens de feed
 * Implementar o FeedItemService que deve passar nesses testes
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FeedItemService Tests")
class FeedItemServiceTest {

    @Mock
    private FeedItemRepository feedItemRepository;

    @Mock
    private RssFeedRepository rssFeedRepository;

    @InjectMocks
    private FeedItemService feedItemService;

    private User user;
    private RssFeed feed;
    private FeedItem item;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("joaosilva")
                .email("joao@example.com")
                .password("hashedPassword")
                .build();

        feed = RssFeed.builder()
                .id(1L)
                .title("TechCrunch")
                .url("https://techcrunch.com/feed/")
                .user(user)
                .active(true)
                .build();

        item = FeedItem.builder()
                .id(1L)
                .title("New AI Breakthrough")
                .link("https://techcrunch.com/article1")
                .description("Amazing AI news")
                .author("John Doe")
                .feed(feed)
                .publishedAt(LocalDateTime.now())
                .guid("article1-guid")
                .read(false)
                .favorite(false)
                .build();
    }

    @Test
    @DisplayName("Deve listar todos os itens de um feed")
    void shouldListAllFeedItems() {
        // arrange
        FeedItem item2 = FeedItem.builder()
                .id(2L)
                .title("Another Article")
                .link("https://techcrunch.com/article2")
                .feed(feed)
                .guid("article2-guid")
                .build();

        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.findByFeed(feed)).thenReturn(Arrays.asList(item, item2));

        // act
        List<FeedItemResponse> items = feedItemService.getFeedItems(1L, 1L);

        // assert
        assertThat(items).hasSize(2);
        assertThat(items).extracting(FeedItemResponse::getTitle)
                .containsExactlyInAnyOrder("New AI Breakthrough", "Another Article");
    }

    @Test
    @DisplayName("Deve listar itens de um feed com paginação")
    void shouldListFeedItemsWithPagination() {
        // arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<FeedItem> page = new PageImpl<>(Arrays.asList(item));

        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.findByFeed(feed, pageable)).thenReturn(page);

        // act
        Page<FeedItemResponse> result = feedItemService.getFeedItemsPaginated(1L, 1L, pageable);

        // assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve buscar apenas itens não lidos de um feed")
    void shouldFindOnlyUnreadItemsFromFeed() {
        // arrange
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.findByFeedAndReadFalse(feed)).thenReturn(Arrays.asList(item));

        // act
        List<FeedItemResponse> items = feedItemService.getUnreadFeedItems(1L, 1L);

        // assert
        assertThat(items).hasSize(1);
        assertThat(items.get(0).isRead()).isFalse();
    }

    @Test
    @DisplayName("Deve buscar apenas itens favoritos de um feed")
    void shouldFindOnlyFavoriteItemsFromFeed() {
        // arrange
        item.setFavorite(true);
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.findByFeedAndFavoriteTrue(feed)).thenReturn(Arrays.asList(item));

        // act
        List<FeedItemResponse> items = feedItemService.getFavoriteFeedItems(1L, 1L);

        // assert
        assertThat(items).hasSize(1);
        assertThat(items.get(0).isFavorite()).isTrue();
    }

    @Test
    @DisplayName("Deve buscar todos os itens não lidos do usuário")
    void shouldFindAllUnreadItemsForUser() {
        // arrange
        when(feedItemRepository.findByFeedUserAndReadFalse(user)).thenReturn(Arrays.asList(item));

        // act
        List<FeedItemResponse> items = feedItemService.getAllUnreadItems(user);

        // assert
        assertThat(items).hasSize(1);
        assertThat(items.get(0).isRead()).isFalse();
    }

    @Test
    @DisplayName("Deve buscar todos os itens favoritos do usuário")
    void shouldFindAllFavoriteItemsForUser() {
        // arrange
        item.setFavorite(true);
        when(feedItemRepository.findByFeedUserAndFavoriteTrue(user)).thenReturn(Arrays.asList(item));

        // act
        List<FeedItemResponse> items = feedItemService.getAllFavoriteItems(user);

        // assert
        assertThat(items).hasSize(1);
        assertThat(items.get(0).isFavorite()).isTrue();
    }

    @Test
    @DisplayName("Deve marcar item como lido")
    void shouldMarkItemAsRead() {
        // arrange
        when(feedItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(feedItemRepository.save(any(FeedItem.class))).thenReturn(item);

        // act
        feedItemService.markAsRead(1L, 1L);

        // assert
        verify(feedItemRepository).save(argThat(i -> i.isRead()));
    }

    @Test
    @DisplayName("Deve marcar item como não lido")
    void shouldMarkItemAsUnread() {
        // arrange
        item.setRead(true);
        when(feedItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(feedItemRepository.save(any(FeedItem.class))).thenReturn(item);

        // act
        feedItemService.markAsUnread(1L, 1L);

        // assert
        verify(feedItemRepository).save(argThat(i -> !i.isRead()));
    }

    @Test
    @DisplayName("Deve alternar item como favorito")
    void shouldToggleItemFavorite() {
        // arrange
        when(feedItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(feedItemRepository.save(any(FeedItem.class))).thenReturn(item);

        // act
        feedItemService.toggleFavorite(1L, 1L);

        // assert
        verify(feedItemRepository).save(any(FeedItem.class));
    }

    @Test
    @DisplayName("Deve marcar todos os itens do feed como lidos")
    void shouldMarkAllFeedItemsAsRead() {
        // arrange
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.markAllAsReadByFeed(1L)).thenReturn(5);

        // act
        int count = feedItemService.markAllFeedItemsAsRead(1L, 1L);

        // assert
        assertThat(count).isEqualTo(5);
        verify(feedItemRepository).markAllAsReadByFeed(1L);
    }

    @Test
    @DisplayName("Deve buscar item por ID")
    void shouldFindItemById() {
        // arrange
        when(feedItemRepository.findById(1L)).thenReturn(Optional.of(item));

        // act
        FeedItem foundItem = feedItemService.findById(1L);

        // assert
        assertThat(foundItem).isNotNull();
        assertThat(foundItem.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao marcar item de outro usuário como lido")
    void shouldThrowExceptionWhenmarkingOtherUserItemAsRead() {
        // arrange
        User otherUser = User.builder().id(2L).username("outro").build();
        feed.setUser(otherUser);

        when(feedItemRepository.findById(1L)).thenReturn(Optional.of(item));

        // act & assert
        assertThatThrownBy(() -> feedItemService.markAsRead(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Você não tem permissão");
        
        verify(feedItemRepository, never()).save(any(FeedItem.class));
    }

    @Test
    @DisplayName("Deve contar itens não lidos de um feed")
    void shouldCountUnreadItemsInFeed() {
        // arrange
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.countByFeedAndReadFalse(feed)).thenReturn(3L);

        // act
        long count = feedItemService.countUnreadItems(1L);

        // assert
        assertThat(count).isEqualTo(3);
    }

    @Test
    @DisplayName("Deve deletar item")
    void shouldDeleteItem() {
        // arrange
        when(feedItemRepository.findById(1L)).thenReturn(Optional.of(item));
        doNothing().when(feedItemRepository).delete(item);

        // act
        feedItemService.deleteItem(1L, 1L);

        // assert
        verify(feedItemRepository).delete(item);
    }

    @Test
    @DisplayName("Deve buscar itens publicados após uma data")
    void shouldFindItemsPublishedAfterDate() {
        // arrange
        LocalDateTime date = LocalDateTime.now().minusDays(7);
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(feedItemRepository.findByFeedAndPublishedAtAfter(feed, date))
                .thenReturn(Arrays.asList(item));

        // act
        List<FeedItemResponse> items = feedItemService.getRecentItems(1L, 1L, date);

        // assert
        assertThat(items).hasSize(1);
    }
}
