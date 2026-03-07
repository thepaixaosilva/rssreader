package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.FeedItemResponse;
import com.thepaixaosilva.rssreader.services.FeedItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FeedItemController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("FeedItemController Tests")
class FeedItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedItemService feedItemService;

    private FeedItemResponse itemResponse;

    @BeforeEach
    void setUp() {
        itemResponse = FeedItemResponse.builder()
                .id(1L)
                .title("New AI Breakthrough")
                .link("https://techcrunch.com/article1")
                .description("Amazing AI news")
                .author("John Doe")
                .publishedAt(LocalDateTime.now())
                .read(false)
                .favorite(false)
                .build();
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/feeds/{feedId}/items - Deve listar todos os itens de um feed")
    void shouldListAllFeedItems() throws Exception {
        // arrange
        FeedItemResponse item2 = FeedItemResponse.builder()
                .id(2L)
                .title("Another Article")
                .link("https://techcrunch.com/article2")
                .read(false)
                .favorite(false)
                .build();

        when(feedItemService.getFeedItems(anyLong(), anyLong()))
                .thenReturn(Arrays.asList(itemResponse, item2));

        // act & assert
        mockMvc.perform(get("/api/feeds/1/items")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("New AI Breakthrough"))
                .andExpect(jsonPath("$[1].title").value("Another Article"));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/feeds/{feedId}/items?page=0&size=10 - Deve listar itens com paginação")
    void shouldListFeedItemsWithPagination() throws Exception {
        // arrange
        Page<FeedItemResponse> page = new PageImpl<>(Arrays.asList(itemResponse));
        when(feedItemService.getFeedItemsPaginated(anyLong(), anyLong(), any(PageRequest.class)))
                .thenReturn(page);

        // act & assert
        mockMvc.perform(get("/api/feeds/1/items")
                        .param("page", "0")
                        .param("size", "10")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/feeds/{feedId}/items/unread - Deve listar apenas itens não lidos")
    void shouldListUnreadItems() throws Exception {
        // arrange
        when(feedItemService.getUnreadFeedItems(anyLong(), anyLong()))
                .thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/api/feeds/1/items/unread")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].read").value(false));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/feeds/{feedId}/items/favorites - Deve listar apenas itens favoritos")
    void shouldListFavoriteItems() throws Exception {
        // arrange
        itemResponse.setFavorite(true);
        when(feedItemService.getFavoriteFeedItems(anyLong(), anyLong()))
                .thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/api/feeds/1/items/favorites")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].favorite").value(true));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PATCH /api/items/{id}/read - Deve marcar item como lido")
    void shouldMarkItemAsRead() throws Exception {
        // arrange
        doNothing().when(feedItemService).markAsRead(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(patch("/api/items/1/read")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PATCH /api/items/{id}/unread - Deve marcar item como não lido")
    void shouldMarkItemAsUnread() throws Exception {
        // arrange
        doNothing().when(feedItemService).markAsUnread(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(patch("/api/items/1/unread")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PATCH /api/items/{id}/favorite - Deve alternar item como favorito")
    void shouldToggleItemFavorite() throws Exception {
        // arrange
        doNothing().when(feedItemService).toggleFavorite(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(patch("/api/items/1/favorite")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("POST /api/feeds/{feedId}/items/mark-all-read - Deve marcar todos os itens como lidos")
    void shouldMarkAllItemsAsRead() throws Exception {
        // arrange
        when(feedItemService.markAllFeedItemsAsRead(anyLong(), anyLong())).thenReturn(5);

        // act & assert
        mockMvc.perform(post("/api/feeds/1/items/mark-all-read")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markedCount").value(5));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("DELETE /api/items/{id} - Deve deletar item")
    void shouldDeleteItem() throws Exception {
        // arrange
        doNothing().when(feedItemService).deleteItem(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(delete("/api/items/1")
                        .requestAttr("userId", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/items/unread - Deve listar todos os itens não lidos do usuário")
    void shouldListAllUnreadItems() throws Exception {
        // arrange
        when(feedItemService.getAllUnreadItems(any()))
                .thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/api/items/unread")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("GET /api/items/favorites - Deve listar todos os itens favoritos do usuário")
    void shouldListAllFavoriteItems() throws Exception {
        // arrange
        itemResponse.setFavorite(true);
        when(feedItemService.getAllFavoriteItems(any()))
                .thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/api/items/favorites")
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].favorite").value(true));
    }

    @Test
    @DisplayName("PATCH /api/items/{id}/read - Deve retornar 401 quando não autenticado")
    void shouldReturn401WhenNotAuthenticated() throws Exception {
        // act & assert
        mockMvc.perform(patch("/api/items/1/read"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "joaosilva")
    @DisplayName("PATCH /api/items/{id}/read - Deve retornar 403 quando tentar marcar item de outro usuário")
    void shouldReturn403WhenMarkingOtherUserItem() throws Exception {
        // arrange
        when(feedItemService.markAsRead(anyLong(), anyLong()))
                .thenThrow(new IllegalArgumentException("Você não tem permissão"));

        // act & assert
        mockMvc.perform(patch("/api/items/1/read")
                        .requestAttr("userId", 1L))
                .andExpect(status().isForbidden());
    }
}
