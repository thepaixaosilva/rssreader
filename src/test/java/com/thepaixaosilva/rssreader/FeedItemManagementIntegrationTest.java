package com.thepaixaosilva.rssreader;

import tools.jackson.databind.ObjectMapper;
import com.thepaixaosilva.rssreader.dto.AuthResponse;
import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.models.FeedItem;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.FeedItemRepository;
import com.thepaixaosilva.rssreader.repositories.RssFeedRepository;
import com.thepaixaosilva.rssreader.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Feed Items Management Integration Tests")
class FeedItemManagementIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private RssFeedRepository rssFeedRepository;

        @Autowired
        private FeedItemRepository feedItemRepository;

        private String authToken;
        private User user;
        private RssFeed feed;
        private FeedItem item1;
        private FeedItem item2;

        @BeforeEach
        void setUp() throws Exception {
                feedItemRepository.deleteAll();
                rssFeedRepository.deleteAll();
                userRepository.deleteAll();

                // Criar e autenticar usuário
                RegisterRequest registerRequest = RegisterRequest.builder()
                                .username("testuser")
                                .email("test@example.com")
                                .password("senha123")
                                .build();

                MvcResult result = mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                AuthResponse authResponse = objectMapper.readValue(
                                result.getResponse().getContentAsString(),
                                AuthResponse.class);

                authToken = authResponse.getToken();
                user = userRepository.findByUsername("testuser").orElseThrow();

                // Criar feed
                feed = RssFeed.builder()
                                .url("https://techcrunch.com/feed/")
                                .title("TechCrunch")
                                .user(user)
                                .active(true)
                                .build();
                feed = rssFeedRepository.save(feed);

                // Criar itens de feed
                item1 = FeedItem.builder()
                                .title("Article 1")
                                .link("https://techcrunch.com/article1")
                                .description("Description 1")
                                .feed(feed)
                                .guid("guid1")
                                .publishedAt(LocalDateTime.now())
                                .read(false)
                                .favorite(false)
                                .build();
                item1 = feedItemRepository.save(item1);

                item2 = FeedItem.builder()
                                .title("Article 2")
                                .link("https://techcrunch.com/article2")
                                .description("Description 2")
                                .feed(feed)
                                .guid("guid2")
                                .publishedAt(LocalDateTime.now())
                                .read(false)
                                .favorite(false)
                                .build();
                item2 = feedItemRepository.save(item2);
        }

        @Test
        @DisplayName("Deve listar todos os itens de um feed")
        void shouldListAllFeedItems() throws Exception {
                mockMvc.perform(get("/api/feeds/" + feed.getId() + "/items")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2))
                                .andExpect(jsonPath("$[0].title").exists())
                                .andExpect(jsonPath("$[1].title").exists());
        }

        @Test
        @DisplayName("Deve listar apenas itens não lidos")
        void shouldListOnlyUnreadItems() throws Exception {
                // Marcar um item como lido
                item1.setRead(true);
                feedItemRepository.save(item1);

                mockMvc.perform(get("/api/feeds/" + feed.getId() + "/items/unread")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].title").value("Article 2"));
        }

        @Test
        @DisplayName("Deve marcar item como lido")
        void shouldMarkItemAsRead() throws Exception {
                mockMvc.perform(patch("/api/items/" + item1.getId() + "/read")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk());

                FeedItem updatedItem = feedItemRepository.findById(item1.getId()).orElseThrow();
                assertThat(updatedItem.isRead()).isTrue();
        }

        @Test
        @DisplayName("Deve marcar item como não lido")
        void shouldMarkItemAsUnread() throws Exception {
                // Primeiro marcar como lido
                item1.setRead(true);
                feedItemRepository.save(item1);

                // Depois marcar como não lido
                mockMvc.perform(patch("/api/items/" + item1.getId() + "/unread")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk());

                FeedItem updatedItem = feedItemRepository.findById(item1.getId()).orElseThrow();
                assertThat(updatedItem.isRead()).isFalse();
        }

        @Test
        @DisplayName("Deve alternar item como favorito")
        void shouldToggleItemAsFavorite() throws Exception {
                // Marcar como favorito
                mockMvc.perform(patch("/api/items/" + item1.getId() + "/favorite")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk());

                FeedItem updatedItem = feedItemRepository.findById(item1.getId()).orElseThrow();
                assertThat(updatedItem.isFavorite()).isTrue();

                // Desmarcar como favorito
                mockMvc.perform(patch("/api/items/" + item1.getId() + "/favorite")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk());

                updatedItem = feedItemRepository.findById(item1.getId()).orElseThrow();
                assertThat(updatedItem.isFavorite()).isFalse();
        }

        @Test
        @DisplayName("Deve marcar todos os itens do feed como lidos")
        void shouldMarkAllFeedItemsAsRead() throws Exception {
                mockMvc.perform(post("/api/feeds/" + feed.getId() + "/items/mark-all-read")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.markedCount").value(2));

                var allItems = feedItemRepository.findByFeed(feed);
                assertThat(allItems).allMatch(FeedItem::isRead);
        }

        @Test
        @DisplayName("Deve listar apenas itens favoritos")
        void shouldListOnlyFavoriteItems() throws Exception {
                // Marcar um item como favorito
                item1.setFavorite(true);
                feedItemRepository.save(item1);

                mockMvc.perform(get("/api/feeds/" + feed.getId() + "/items/favorites")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].title").value("Article 1"))
                                .andExpect(jsonPath("$[0].favorite").value(true));
        }

        @Test
        @DisplayName("Deve listar todos os itens não lidos do usuário")
        void shouldListAllUnreadItemsForUser() throws Exception {
                mockMvc.perform(get("/api/items/unread")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @DisplayName("Deve listar todos os itens favoritos do usuário")
        void shouldListAllFavoriteItemsForUser() throws Exception {
                // Marcar ambos como favoritos
                item1.setFavorite(true);
                item2.setFavorite(true);
                feedItemRepository.save(item1);
                feedItemRepository.save(item2);

                mockMvc.perform(get("/api/items/favorites")
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @DisplayName("Não deve permitir marcar item de outro usuário como lido")
        void shouldNotAllowMarkingOtherUserItemAsRead() throws Exception {
                // Criar outro usuário
                RegisterRequest user2Request = RegisterRequest.builder()
                                .username("otheruser")
                                .email("other@example.com")
                                .password("senha123")
                                .build();

                MvcResult user2Result = mockMvc.perform(post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(user2Request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                AuthResponse user2Auth = objectMapper.readValue(
                                user2Result.getResponse().getContentAsString(),
                                AuthResponse.class);
                String user2Token = user2Auth.getToken();

                // Tentar marcar item do primeiro usuário como lido
                mockMvc.perform(patch("/api/items/" + item1.getId() + "/read")
                                .header("Authorization", "Bearer " + user2Token))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Deve deletar item")
        void shouldDeleteItem() throws Exception {
                mockMvc.perform(delete("/api/items/" + item1.getId())
                                .header("Authorization", "Bearer " + authToken))
                                .andExpect(status().isNoContent());

                assertThat(feedItemRepository.findById(item1.getId())).isEmpty();
        }

        @Test
        @DisplayName("Deve requerer autenticação para operações de item")
        void shouldRequireAuthenticationForItemOperations() throws Exception {
                mockMvc.perform(get("/api/feeds/1/items"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(patch("/api/items/1/read"))
                                .andExpect(status().isUnauthorized());

                mockMvc.perform(patch("/api/items/1/favorite"))
                                .andExpect(status().isUnauthorized());
        }
}
