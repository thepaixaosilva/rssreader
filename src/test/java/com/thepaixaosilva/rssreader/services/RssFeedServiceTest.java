package com.thepaixaosilva.rssreader.services;

import com.thepaixaosilva.rssreader.dto.CreateFeedRequest;
import com.thepaixaosilva.rssreader.dto.UpdateFeedRequest;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.RssFeedRepository;
import com.thepaixaosilva.rssreader.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Testes para o serviço de feeds RSS
 * Implementar o RssFeedService que deve passar nesses testes
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RssFeedService Tests")
class RssFeedServiceTest {

    @Mock
    private RssFeedRepository rssFeedRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RssFeedFetcherService rssFeedFetcherService;

    @InjectMocks
    private RssFeedService rssFeedService;

    private User user;
    private RssFeed feed;
    private CreateFeedRequest createRequest;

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
                .description("Latest technology news")
                .user(user)
                .active(true)
                .build();

        createRequest = CreateFeedRequest.builder()
                .url("https://techcrunch.com/feed/")
                .title("TechCrunch")
                .description("Latest technology news")
                .build();
    }

    @Test
    @DisplayName("Deve criar um novo feed para o usuário")
    void shouldCreateNewFeedForUser() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.existsByUrlAndUser(anyString(), any(User.class))).thenReturn(false);
        when(rssFeedFetcherService.validateFeedUrl(anyString())).thenReturn(true);
        when(rssFeedRepository.save(any(RssFeed.class))).thenReturn(feed);

        // act
        RssFeedResponse response = rssFeedService.createFeed(1L, createRequest);

        // assert
        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("TechCrunch");
        assertThat(response.getUrl()).isEqualTo("https://techcrunch.com/feed/");
        verify(rssFeedRepository).save(any(RssFeed.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar feed com URL já existente para o usuário")
    void shouldThrowExceptionWhenCreatingDuplicateFeedForUser() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.existsByUrlAndUser(createRequest.getUrl(), user)).thenReturn(true);

        // act & assert
        assertThatThrownBy(() -> rssFeedService.createFeed(1L, createRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Você já possui este feed");

        verify(rssFeedRepository, never()).save(any(RssFeed.class));
    }

    @Test
    @DisplayName("Deve validar URL do  feed antes de criar")
    void shouldValidateFeedUrlBeforeCreating() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.existsByUrlAndUser(anyString(), any(User.class))).thenReturn(false);
        when(rssFeedFetcherService.validateFeedUrl(createRequest.getUrl())).thenReturn(false);

        // act & assert
        assertThatThrownBy(() -> rssFeedService.createFeed(1L, createRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("URL de feed inválida");

        verify(rssFeedRepository, never()).save(any(RssFeed.class));
    }

    @Test
    @DisplayName("Deve listar todos os feeds do usuário")
    void shouldListAllUserFeeds() {
        // arrange
        RssFeed feed2 = RssFeed.builder()
                .id(2L)
                .title("Wired")
                .url("https://wired.com/feed/")
                .user(user)
                .active(true)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.findByUser(user)).thenReturn(Arrays.asList(feed, feed2));

        // act
        List<RssFeedResponse> feeds = rssFeedService.getUserFeeds(1L);

        // assert
        assertThat(feeds).hasSize(2);
        assertThat(feeds).extracting(RssFeedResponse::getTitle)
                .containsExactlyInAnyOrder("TechCrunch", "Wired");
    }

    @Test
    @DisplayName("Deve listar apenas feeds ativos do usuário")
    void shouldListOnlyActiveUserFeeds() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.findByUserAndActiveTrue(user)).thenReturn(Arrays.asList(feed));

        // act
        List<RssFeedResponse> feeds = rssFeedService.getActiveUserFeeds(1L);

        // assert
        assertThat(feeds).hasSize(1);
        assertThat(feeds.get(0).isActive()).isTrue();
    }

    @Test
    @DisplayName("Deve buscar feed por ID")
    void shouldFindFeedById() {
        // arrange
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));

        // act
        RssFeed foundFeed = rssFeedService.findById(1L);

        // assert
        assertThat(foundFeed).isNotNull();
        assertThat(foundFeed.getId()).isEqualTo(1L);
        assertThat(foundFeed.getTitle()).isEqualTo("TechCrunch");
    }

    @Test
    @DisplayName("Deve atualizar informações do feed")
    void shouldUpdateFeedInformation() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UpdateFeedRequest updateRequest = UpdateFeedRequest.builder()
                .title("Updated Title")
                .description("Updated description")
                .active(false)
                .build();

        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(rssFeedRepository.save(any(RssFeed.class))).thenReturn(feed);

        // act
        RssFeedResponse response = rssFeedService.updateFeed(1L, 1L, updateRequest);

        // assert
        verify(rssFeedRepository).save(any(RssFeed.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar feed de outro usuário")
    void shouldThrowExceptionWhenUpdatingOtherUserFeed() {
        // arrange
        UpdateFeedRequest updateRequest = UpdateFeedRequest.builder()
                .title("Updated Title")
                .build();

        User otherUser = User.builder().id(2L).username("outro").build();
        feed.setUser(otherUser);

        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));

        // act & assert
        assertThatThrownBy(() -> rssFeedService.updateFeed(1L, 1L, updateRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Você não tem permissão");

        verify(rssFeedRepository, never()).save(any(RssFeed.class));
    }

    @Test
    @DisplayName("Deve deletar feed")
    void shouldDeleteFeed() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        doNothing().when(rssFeedRepository).delete(feed);

        // act
        rssFeedService.deleteFeed(1L, 1L);

        // assert
        verify(rssFeedRepository).delete(feed);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar feed de outro usuário")
    void shouldThrowExceptionWhenDeletingOtherUserFeed() {
        // arrange
        User otherUser = User.builder().id(2L).username("outro").build();
        feed.setUser(otherUser);

        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));

        // act & assert
        assertThatThrownBy(() -> rssFeedService.deleteFeed(1L, 1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Você não tem permissão");

        verify(rssFeedRepository, never()).delete(any(RssFeed.class));
    }

    @Test
    @DisplayName("Deve buscar novos itens do feed")
    void shouldFetchNewFeedItems() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        doNothing().when(rssFeedFetcherService).fetchAndSaveFeedItems(feed);

        // act
        rssFeedService.refreshFeed(1L, 1L);

        // assert
        verify(rssFeedFetcherService).fetchAndSaveFeedItems(feed);
        verify(rssFeedRepository).save(feed);
    }

    @Test
    @DisplayName("Deve atualizar timestamp de última busca ao refreshar feed")
    void shouldUpdateLastFetchedAtWhenRefreshing() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        doNothing().when(rssFeedFetcherService).fetchAndSaveFeedItems(feed);
        when(rssFeedRepository.save(any(RssFeed.class))).thenReturn(feed);

        // act
        rssFeedService.refreshFeed(1L, 1L);

        // assert
        verify(rssFeedRepository).save(argThat(f -> f.getLastFetchedAt() != null));
    }

    @Test
    @DisplayName("Deve ativar/desativar feed")
    void shouldToggleFeedActiveStatus() {
        // arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(rssFeedRepository.findById(1L)).thenReturn(Optional.of(feed));
        when(rssFeedRepository.save(any(RssFeed.class))).thenReturn(feed);

        // act
        rssFeedService.toggleFeedActive(1L, 1L);

        // assert
        verify(rssFeedRepository).save(any(RssFeed.class));
    }
}
